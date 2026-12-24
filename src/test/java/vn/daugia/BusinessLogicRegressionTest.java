package vn.daugia;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import vn.daugia.config.AuthService;
import vn.daugia.config.AuthUser;
import vn.daugia.dto.NhanVienForm;
import vn.daugia.service.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "app.media-dir=target/test-media"
})
class BusinessLogicRegressionTest {

    @Autowired WebApplicationContext wac;
    @Autowired JdbcTemplate jdbc;
    @Autowired SpDao spDao;
    @Autowired AuthService authService;
    @Autowired EntityManagerFactory emf;
    @Autowired PhienService phienService;
    @Autowired DonHangService dhService;
    @Autowired AuthBizService authBiz;
    @Autowired NhanVienService nvService;

    private MockMvc mvc;

    @BeforeAll
    static void resetTestDb() throws Exception {
        String scriptProp = System.getProperty("db.script", "database.sql");
        String dbUrl = System.getProperty("spring.datasource.url", "");
        if (dbUrl.isBlank()) {
            dbUrl = System.getenv().getOrDefault("SPRING_DATASOURCE_URL", "");
        }
        String scriptName = Path.of(scriptProp).getFileName().toString();
        boolean scriptTargetsTest = scriptName.toLowerCase().contains("test");
        boolean urlTargetsTest = dbUrl.toLowerCase().contains("daugiadoco_test");
        if (dbUrl.isBlank() || !urlTargetsTest || !scriptTargetsTest) {
            throw new IllegalStateException("Refusing to run regression tests outside isolated DauGiaDoCo_Test DB!");
        }
        runSqlScript(Path.of(scriptProp).toAbsolutePath().toString());
    }

    @BeforeEach
    void setupMvc() throws Exception {
        mvc = MockMvcBuilders.webAppContextSetup(wac)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
        String scriptProp = System.getProperty("db.script", "database.sql");
        runSqlScript(Path.of(scriptProp).toAbsolutePath().toString());
    }

    private static void runSqlScript(String absPath) throws Exception {
        String sqlContent = Files.readString(Path.of(absPath), StandardCharsets.UTF_8);
        if (java.util.regex.Pattern.compile("DauGiaDoCo(?!_Test)").matcher(sqlContent).find()) {
            throw new IllegalStateException("db.script contains bare DauGiaDoCo reference!");
        }
        ProcessBuilder pb = new ProcessBuilder("sqlcmd", "-S", "localhost,1433", "-E", "-b", "-f", "65001", "-i", absPath);
        pb.redirectErrorStream(true);
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        assertEquals(0, p.waitFor(), "Reset test DB failed:\n" + out);
    }

    private AuthUser userOf(String username) {
        return (AuthUser) authService.loadUserByUsername(username);
    }

    @Test
    void b1_bidValidationRejectsDecimalAndMixedSeparators() throws Exception {
        AuthUser minh = userOf("minh");
        for (String bad : List.of("23000000.00", "23.000,000", "1.5e7", "-500", "23,00000")) {
            mvc.perform(post("/phien/1/dat-gia").with(user(minh)).with(csrf()).param("soTien", bad))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(flash().attributeExists("err"));
            BigDecimal cur = jdbc.queryForObject("SELECT GiaHT FROM PhienDauGia WHERE MaPhien = 1", BigDecimal.class);
            assertEquals(0, new BigDecimal("22000000").compareTo(cur), "Failed for bad input: " + bad);
        }
        mvc.perform(post("/phien/1/dat-gia").with(user(minh)).with(csrf()).param("soTien", "23.500.000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("ok"));
        BigDecimal cur = jdbc.queryForObject("SELECT GiaHT FROM PhienDauGia WHERE MaPhien = 1", BigDecimal.class);
        assertEquals(0, new BigDecimal("23500000").compareTo(cur));
    }

    @Test
    void b2_conLaiZeroForPaidAndPositiveForUnpaid() throws Exception {
        AuthUser an = userOf("an");
        mvc.perform(get("/toi/don-hang").with(user(an)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("14.300.000"))));

        AuthUser minh = userOf("minh");
        jdbc.update("UPDATE DonHang SET TrangThai = 'CHO_THANH_TOAN' WHERE MaDH = 2");
        mvc.perform(get("/toi/don-hang").with(user(minh)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("5.500.000")));
    }

    @Test
    void b3_and_item7_apiHttpStatusCodesAndJsonErrors() throws Exception {
        mvc.perform(get("/api/phien/99999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.error").exists());

        mvc.perform(get("/api/phien/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.error").exists());

        mvc.perform(get("/vat-pham/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void b4_savedRequestRespectsRoleAndClearsCache() throws Exception {
        MvcResult unauth = mvc.perform(get("/admin/phien")).andExpect(status().is3xxRedirection()).andReturn();
        MockHttpSession sessUser = (MockHttpSession) unauth.getRequest().getSession(false);
        mvc.perform(post("/login").session(sessUser).with(csrf())
                        .param("username", "an").param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        MvcResult unauth2 = mvc.perform(get("/admin/phien")).andExpect(status().is3xxRedirection()).andReturn();
        MockHttpSession sessAdm = (MockHttpSession) unauth2.getRequest().getSession(false);
        mvc.perform(post("/login").session(sessAdm).with(csrf())
                        .param("username", "admin").param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/admin/phien*"));
    }

    @Test
    void b5_lastAdminCannotBeDemotedEvenConcurrently() throws Exception {
        NhanVienForm f = new NhanVienForm();
        f.setMaNV(1);
        f.setHoTen("Trần Quản Trị");
        f.setTaiKhoan("admin");
        f.setChucVu("CSKH");
        assertThrows(BizException.class, () -> nvService.save(f));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM NhanVien WHERE ChucVu='QUAN_TRI'", Integer.class));

        NhanVienForm add = new NhanVienForm();
        add.setHoTen("Admin Hai");
        add.setTaiKhoan("admin2");
        add.setMatKhau("123456");
        add.setChucVu("QUAN_TRI");
        nvService.save(add);
        Integer admin2Id = jdbc.queryForObject("SELECT MaNV FROM NhanVien WHERE TaiKhoan='admin2'", Integer.class);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch go = new CountDownLatch(1);
        try {
            Future<Boolean> f1 = pool.submit(() -> {
                go.await();
                NhanVienForm d = new NhanVienForm();
                d.setMaNV(admin2Id); d.setHoTen("Admin Hai"); d.setTaiKhoan("admin2"); d.setChucVu("CSKH");
                try { nvService.save(d); return true; } catch (BizException ex) { return false; }
            });
            Future<Boolean> f2 = pool.submit(() -> {
                go.await();
                NhanVienForm d = new NhanVienForm();
                d.setMaNV(1); d.setHoTen("Trần Quản Trị"); d.setTaiKhoan("admin"); d.setChucVu("CSKH");
                try { nvService.save(d); return true; } catch (BizException ex) { return false; }
            });
            go.countDown();
            f1.get(15, TimeUnit.SECONDS);
            f2.get(15, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }
        int remaining = jdbc.queryForObject("SELECT COUNT(*) FROM NhanVien WHERE ChucVu='QUAN_TRI'", Integer.class);
        assertTrue(remaining >= 1, "At least one QUAN_TRI must remain, got " + remaining);
    }

    @Test
    void b6_immediateSessionAndSchedulerGap() {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        spDao.taoPhien(5, new BigDecimal("3000000"), now, now.plusHours(1));
        Integer p5 = jdbc.queryForObject("SELECT TOP 1 MaPhien FROM PhienDauGia WHERE MaVP=5 ORDER BY MaPhien DESC", Integer.class);
        assertEquals("DANG_DIEN_RA", jdbc.queryForObject("SELECT TrangThai FROM PhienDauGia WHERE MaPhien=?", String.class, p5));

        jdbc.update("UPDATE PhienDauGia SET TrangThai='CHUA_DIEN_RA' WHERE MaPhien=?", p5);
        spDao.dangKy(1, p5, "THE");
        assertDoesNotThrow(() -> spDao.datGia(1, p5, new BigDecimal("3500000")));
        assertEquals("DANG_DIEN_RA", jdbc.queryForObject("SELECT TrangThai FROM PhienDauGia WHERE MaPhien=?", String.class, p5));
    }

    @Test
    void b7_and_item8_multiplePaymentsAndFilteredUniqueIndex() throws Exception {
        jdbc.update("INSERT INTO ThanhToan (SoTien, PhuongThuc, TrangThai, MaDK, MaDH) VALUES (2000000,'THE','THAT_BAI',1,NULL)");
        AuthUser minh = userOf("minh");
        mvc.perform(get("/api/phien/1").with(user(minh)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.daDangKy").value(true))
                .andExpect(jsonPath("$.daCoc").value(true));

        assertThrows(DataAccessException.class, () ->
                jdbc.update("INSERT INTO ThanhToan (SoTien, PhuongThuc, TrangThai, MaDK, MaDH) VALUES (2000000,'THE','THANH_CONG',1,NULL)"));
        assertThrows(DataAccessException.class, () ->
                jdbc.update("INSERT INTO ThanhToan (SoTien, PhuongThuc, TrangThai, MaDK, MaDH) VALUES (100000,'THE','THANH_CONG',NULL,1)"));
    }

    @Test
    void b8_fractionalStartingPriceRejected() throws Exception {
        AuthUser admin = userOf("admin");
        LocalDateTime now = LocalDateTime.now().withNano(0);
        mvc.perform(post("/admin/phien/tao").with(user(admin)).with(csrf())
                        .param("maVP", "5")
                        .param("giaKD", "1000000.99")
                        .param("batDau", now.plusMinutes(10).toString())
                        .param("ketThuc", now.plusMinutes(30).toString()))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "giaKD"));
    }

    @Test
    void cn3_and_cn4_publicAndRevenueRestrictions() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Bình gốm hoa lam"))));
        mvc.perform(get("/vat-pham?tt=CHO_DUYET")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Bình gốm hoa lam"))));
        mvc.perform(get("/vat-pham/2")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Lê Văn Duyệt"))));

        AuthUser cskh = userOf("cskh");
        mvc.perform(get("/admin").with(user(cskh))).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Doanh thu đã thanh toán"))))
                .andExpect(content().string(not(containsString("21.500.000"))));

        AuthUser admin = userOf("admin");
        mvc.perform(get("/admin").with(user(admin))).andExpect(status().isOk())
                .andExpect(content().string(containsString("Doanh thu đã thanh toán")));
    }

    @Test
    void item1_uploadRejectsFakeImageAndLeavesNoOrphans() throws Exception {
        AuthUser admin = userOf("admin");
        Path dir = Path.of("target/test-media/vat-pham");
        if (Files.exists(dir)) {
            try (Stream<Path> s = Files.list(dir)) {
                s.forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception ignored) {} });
            }
        }
        MockMultipartFile fakePng = new MockMultipartFile("files", "evil.png", "image/png",
                "NOT_A_REAL_PNG_FILE".getBytes(StandardCharsets.UTF_8));
        mvc.perform(multipart("/admin/vat-pham/luu").file(fakePng).with(user(admin)).with(csrf())
                        .param("tenVP", "Test Fake").param("maDM", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("err"));

        byte[] realPng = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        MockMultipartFile okPng = new MockMultipartFile("files", "ok.png", "image/png", realPng);
        mvc.perform(multipart("/admin/vat-pham/luu").file(okPng).with(user(admin)).with(csrf())
                        .param("tenVP", "Test Bad Cat").param("maDM", "99999"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("err"));

        long filesCount = Files.exists(dir) ? Files.list(dir).count() : 0;
        assertEquals(0, filesCount, "No orphan uploaded files should remain on validation/DB failure");
    }

    @Test
    void item2_trimNonPasswordFieldsButPreservePasswordWhitespace() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("tenDN", "  a  ")
                        .param("matKhau", " 12345 ")
                        .param("hoTen", "Test")
                        .param("email", "trim@demo.vn")
                        .param("sdt", "0909000111")
                        .param("diaChi", "HN"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("form", "tenDN"));

        // Password with spaces counts its real length (6) and is NOT trimmed
        mvc.perform(post("/register").with(csrf())
                        .param("tenDN", "  trimuser  ")
                        .param("matKhau", " 1234 ")
                        .param("hoTen", "  Nguyen Trim  ")
                        .param("email", "trim@demo.vn")
                        .param("sdt", "0909000111")
                        .param("diaChi", "  Ha Noi  "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        String savedUser = jdbc.queryForObject("SELECT TenDN FROM NguoiDung WHERE Email='trim@demo.vn'", String.class);
        assertEquals("trimuser", savedUser);
        // Login with untrimmed password MUST succeed
        mvc.perform(post("/login").with(csrf()).param("username", "trimuser").param("password", " 1234 "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void item3_profileUpdateRefreshesNavbarImmediately() throws Exception {
        AuthUser an = userOf("an");
        MvcResult res = mvc.perform(post("/toi/ho-so").with(user(an)).with(csrf())
                        .param("hoTen", "Nguyễn An Đã Đổi")
                        .param("email", "an@demo.vn")
                        .param("sdt", "0900000001")
                        .param("diaChi", "Hà Nội"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/toi/ho-so"))
                .andReturn();
        SecurityContext ctx = (SecurityContext) res.getRequest().getSession(false)
                .getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        Authentication auth = ctx.getAuthentication();
        assertEquals("Nguyễn An Đã Đổi", ((AuthUser) auth.getPrincipal()).getHoTen());
    }

    @Test
    void item4_invalidCategoryFilterClearsSelectionAndNotifies() throws Exception {
        mvc.perform(get("/").param("dm", "99999"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedDm", (Object) null))
                .andExpect(model().attributeExists("err"));
        mvc.perform(get("/phien").param("dm", "99999"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedDm", (Object) null))
                .andExpect(model().attributeExists("err"));
        mvc.perform(get("/vat-pham").param("dm", "99999"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedDm", (Object) null))
                .andExpect(model().attributeExists("err"));
    }

    @Test
    void item5_uspChotPhienTieBreakerByTimeAndMaLuot() {
        jdbc.update("UPDATE PhienDauGia SET TrangThai='DANG_DIEN_RA', BatDau=DATEADD(HOUR,-2,SYSDATETIME()), KetThuc=DATEADD(SECOND,-5,SYSDATETIME()) WHERE MaPhien=1");
        jdbc.update("DELETE FROM LuotDatGia WHERE MaDK IN (SELECT MaDK FROM DangKy WHERE MaPhien=1)");
        jdbc.update("INSERT INTO LuotDatGia (MaDK, SoTien, ThoiDiem) VALUES (2, 25000000, '2026-12-24 10:00:00.000')");
        jdbc.update("INSERT INTO LuotDatGia (MaDK, SoTien, ThoiDiem) VALUES (1, 25000000, '2026-12-24 10:00:00.000')");
        spDao.chotPhien(1);
        Integer winner = jdbc.queryForObject("SELECT MaNguoiThang FROM KetQua WHERE MaPhien=1", Integer.class);
        assertEquals(3, winner, "Earlier MaLuot (MaDK=2, user hoa=3) must win tie");
    }

    @Test
    void item6_nPlusOneQueriesBounded() {
        Statistics stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.setStatisticsEnabled(true);

        stats.clear();
        phienService.list(null);
        assertTrue(stats.getPrepareStatementCount() <= 6, "PhienService.list queries=" + stats.getPrepareStatementCount());

        stats.clear();
        dhService.listAllAdmin();
        assertTrue(stats.getPrepareStatementCount() <= 7, "DonHangService.listAllAdmin queries=" + stats.getPrepareStatementCount());

        stats.clear();
        authBiz.listCustomers();
        assertTrue(stats.getPrepareStatementCount() <= 4, "AuthBizService.listCustomers queries=" + stats.getPrepareStatementCount());
    }

    @Test
    void item10_unpaidOrderCancelledAfterTimeoutWithoutRefund() {
        BigDecimal beforeRev = dhService.sumDoanhThu();
        jdbc.update("UPDATE DonHang SET TrangThai='CHO_THANH_TOAN', TaoLuc=DATEADD(HOUR,-49,SYSDATETIME()) WHERE MaDH=2");
        spDao.huyDonQuaHan(48);

        assertEquals("DA_HUY", jdbc.queryForObject("SELECT TrangThai FROM DonHang WHERE MaDH=2", String.class));
        assertEquals("SAN_SANG", jdbc.queryForObject("SELECT TrangThai FROM VatPham WHERE MaVP=4", String.class));
        assertEquals("THANH_CONG", jdbc.queryForObject("SELECT TrangThai FROM ThanhToan WHERE MaDK=5", String.class));
        assertTrue(dhService.sumDoanhThu().compareTo(beforeRev) < 0);
    }

    @Test
    void item14_csrfAndIdorProtection() throws Exception {
        AuthUser minh = userOf("minh");
        // Missing CSRF -> 403
        mvc.perform(post("/phien/1/dat-gia").with(user(minh)).param("soTien", "25000000"))
                .andExpect(status().isForbidden());

        // IDOR minh -> an's order #1
        jdbc.update("UPDATE DonHang SET TrangThai='CHO_THANH_TOAN' WHERE MaDH=1");
        mvc.perform(post("/toi/don-hang/1/thanh-toan").with(user(minh)).with(csrf()).param("pt", "THE"))
                .andExpect(flash().attributeExists("err"));
        jdbc.update("UPDATE DonHang SET TrangThai='DANG_GIAO', DonViVC=N'GHN', MaVanDon='GHN1' WHERE MaDH=1");
        mvc.perform(post("/toi/don-hang/1/nhan-hang").with(user(minh)).with(csrf()))
                .andExpect(flash().attributeExists("err"));
        jdbc.update("UPDATE DonHang SET TrangThai='HOAN_TAT' WHERE MaDH=1");
        mvc.perform(post("/toi/don-hang/1/danh-gia").with(user(minh)).with(csrf())
                        .param("soSao", "1").param("noiDung", "spam"))
                .andExpect(flash().attributeExists("err"));
    }
}
