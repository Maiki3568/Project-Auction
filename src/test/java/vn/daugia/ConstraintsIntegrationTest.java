package vn.daugia;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.daugia.service.BizException;
import vn.daugia.service.SpDao;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ConstraintsIntegrationTest {

    @Autowired SpDao spDao;
    @Autowired JdbcTemplate jdbc;
    @Autowired DataSource dataSource;
    @Autowired PasswordEncoder encoder;

    @BeforeAll
    static void resetDatabase() throws Exception {
        String scriptProp = System.getProperty("db.script", "database.sql");
        String dbUrl = System.getProperty("spring.datasource.url", "");
        if (dbUrl.isBlank()) {
            dbUrl = System.getenv().getOrDefault("SPRING_DATASOURCE_URL", "");
        }
        String scriptName = Path.of(scriptProp).getFileName().toString();
        boolean scriptTargetsTest = scriptName.toLowerCase().contains("test");
        boolean urlTargetsTest = dbUrl.toLowerCase().contains("daugiadoco_test");
        if (dbUrl.isBlank() || (urlTargetsTest && !scriptTargetsTest) || (!urlTargetsTest && scriptTargetsTest)) {
            throw new IllegalStateException(
                    "Refusing to run destructive resetDatabase(): ensure both spring.datasource.url and -Ddb.script point to the same target DB (url="
                            + dbUrl + ", db.script=" + scriptProp + ")");
        }
        String dbFile = Path.of(scriptProp).toAbsolutePath().toString();
        String sqlContent = java.nio.file.Files.readString(Path.of(dbFile), java.nio.charset.StandardCharsets.UTF_8);
        if (urlTargetsTest && java.util.regex.Pattern.compile("DauGiaDoCo(?!_Test)").matcher(sqlContent).find()) {
            throw new IllegalStateException("Refusing to run: db.script still contains bare DauGiaDoCo reference.");
        }
        ProcessBuilder pb = new ProcessBuilder(
                "sqlcmd", "-S", "localhost,1433", "-E", "-b", "-f", "65001", "-i", dbFile);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes());
        int code = p.waitFor();
        assertEquals(0, code, "Reset " + scriptName + " thất bại:\n" + out);
    }

    @Test
    @Order(0)
    void demoPasswordMatchesBCrypt() {
        String hash = jdbc.queryForObject(
                "SELECT MatKhau FROM NhanVien WHERE TaiKhoan = 'admin'", String.class);
        assertTrue(encoder.matches("123456", hash));
    }

    @Test
    @Order(1)
    void t1_bidNotHigherThanCurrent_rejected() {
        BizException ex = assertThrows(BizException.class,
                () -> spDao.datGia(2, 1, new BigDecimal("22000000")));
        assertTrue(ex.getMessage().contains("cao hơn"), ex.getMessage());
    }

    @Test
    @Order(2)
    void t2_bidOnEndedSession_rejected() {
        BizException ex = assertThrows(BizException.class,
                () -> spDao.datGia(1, 2, new BigDecimal("99000000")));
        assertTrue(ex.getMessage().contains("đang diễn ra"), ex.getMessage());
    }

    @Test
    @Order(3)
    void t3_duplicateRegistration_rejected() {
        BizException ex = assertThrows(BizException.class,
                () -> spDao.dangKy(2, 1, "THE"));
        assertTrue(ex.getMessage().contains("đã đăng ký"), ex.getMessage());
    }

    @Test
    @Order(4)
    void t4_newRegistration_succeeds() {
        assertDoesNotThrow(() -> spDao.dangKy(1, 1, "THE"));
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM DangKy WHERE MaND = 1 AND MaPhien = 1", Integer.class);
        assertEquals(1, cnt);
    }

    @Test
    @Order(5)
    void t5_createSessionForPendingItem_rejected() {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        BizException ex = assertThrows(BizException.class,
                () -> spDao.taoPhien(1, new BigDecimal("1000000"), now, now.plusHours(1)));
        assertTrue(ex.getMessage().contains("sẵn sàng"), ex.getMessage());
    }

    @Test
    @Order(6)
    void t6_createSessionForSoldItem_rejected() {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        BizException ex = assertThrows(BizException.class,
                () -> spDao.taoPhien(3, new BigDecimal("1000000"), now, now.plusHours(1)));
        assertTrue(ex.getMessage().contains("sẵn sàng"), ex.getMessage());
    }

    @Test
    @Order(7)
    void t7_createSessionForActiveItem_rejected() {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        BizException ex = assertThrows(BizException.class,
                () -> spDao.taoPhien(2, new BigDecimal("1000000"), now, now.plusHours(1)));
        assertTrue(ex.getMessage().contains("sẵn sàng"), ex.getMessage());
    }

    @Test
    @Order(9)
    void t9_sessionWithoutBids_nullWinnerNoOrder() {
        Integer winner = jdbc.queryForObject(
                "SELECT MaNguoiThang FROM KetQua WHERE MaPhien = 4", Integer.class);
        assertNull(winner);
        Integer orders = jdbc.queryForObject(
                "SELECT COUNT(*) FROM DonHang WHERE MaKQ = 3", Integer.class);
        assertEquals(0, orders);
    }

    @Test
    @Order(10)
    void t10_fkProtectsBuyerAndReviewer() {
        assertThrows(DataAccessException.class,
                () -> jdbc.update("UPDATE DonHang SET MaNguoiMua = 3 WHERE MaDH = 1"));
        assertThrows(DataAccessException.class,
                () -> jdbc.update("INSERT INTO DanhGia (MaDH, MaNguoiDG, SoSao) VALUES (1, 2, 5)"));
    }

    @Test
    @Order(11)
    void t11_reviewConstraints() {
        // Not completed order -> trigger throws 50070
        DataAccessException e1 = assertThrows(DataAccessException.class,
                () -> jdbc.update("INSERT INTO DanhGia (MaDH, MaNguoiDG, SoSao) VALUES (2, 2, 5)"));
        assertTrue(e1.getMessage().contains("hoàn tất"), e1.getMessage());

        // Completed order, buyer -> succeeds
        assertEquals(1, jdbc.update("INSERT INTO DanhGia (MaDH, MaNguoiDG, SoSao) VALUES (1, 1, 5)"));

        // Duplicate review -> unique error
        assertThrows(DataAccessException.class,
                () -> jdbc.update("INSERT INTO DanhGia (MaDH, MaNguoiDG, SoSao) VALUES (1, 1, 4)"));
    }

    @Test
    @Order(12)
    void t12_concurrentSamePriceBids_secondRejectedAfterCommit() throws Exception {
        CountDownLatch t1Locked = new CountDownLatch(1);
        ExecutorService ex = Executors.newFixedThreadPool(2);
        try {
            Future<?> f1 = ex.submit(() -> {
                try (Connection c1 = dataSource.getConnection()) {
                    c1.setAutoCommit(false);
                    try (CallableStatement cs = c1.prepareCall("{call usp_DatGia(?, ?, ?)}")) {
                        cs.setInt(1, 2);
                        cs.setInt(2, 1);
                        cs.setBigDecimal(3, new BigDecimal("23000000"));
                        cs.execute();
                    }
                    t1Locked.countDown();
                    Thread.sleep(1500);
                    c1.commit();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            Future<String> f2 = ex.submit(() -> {
                assertTrue(t1Locked.await(5, TimeUnit.SECONDS));
                try (Connection c2 = dataSource.getConnection();
                     CallableStatement cs = c2.prepareCall("{call usp_DatGia(?, ?, ?)}")) {
                    cs.setInt(1, 3);
                    cs.setInt(2, 1);
                    cs.setBigDecimal(3, new BigDecimal("23000000"));
                    cs.execute();
                    return "OK";
                } catch (Exception e) {
                    return e.getMessage();
                }
            });

            f1.get(15, TimeUnit.SECONDS);
            String res2 = f2.get(15, TimeUnit.SECONDS);
            assertTrue(res2.contains("cao hơn"), "Kỳ vọng người thứ 2 bị từ chối nhưng nhận: " + res2);
        } finally {
            ex.shutdownNow();
        }
    }

    @Test
    @Order(13)
    void t8_cancelSession_refundsDepositsAndRestoresItem() {
        assertDoesNotThrow(() -> spDao.huyPhien(1));
        String vpState = jdbc.queryForObject("SELECT TrangThai FROM VatPham WHERE MaVP = 2", String.class);
        assertEquals("SAN_SANG", vpState);
        Integer kqCnt = jdbc.queryForObject("SELECT COUNT(*) FROM KetQua WHERE MaPhien = 1", Integer.class);
        assertEquals(0, kqCnt);
        List<String> ttList = jdbc.queryForList(
                "SELECT t.TrangThai FROM ThanhToan t JOIN DangKy d ON d.MaDK = t.MaDK WHERE d.MaPhien = 1",
                String.class);
        assertFalse(ttList.isEmpty());
        assertTrue(ttList.stream().allMatch("DA_HOAN"::equals), "Tất cả cọc phải DA_HOAN: " + ttList);
    }
}
