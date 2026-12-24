package vn.daugia.service;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Timestamp;
import java.time.LocalDateTime;

@Repository
public class SpDao {
    private final JdbcTemplate jdbc;

    public SpDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void duyetVatPham(int vp, int nv) {
        call("{call usp_DuyetVatPham(?, ?)}", cs -> {
            cs.setInt(1, vp);
            cs.setInt(2, nv);
        });
    }

    public void taoPhien(int vp, BigDecimal gia, LocalDateTime bd, LocalDateTime kt) {
        call("{call usp_TaoPhien(?, ?, ?, ?)}", cs -> {
            cs.setInt(1, vp);
            cs.setBigDecimal(2, gia);
            cs.setTimestamp(3, Timestamp.valueOf(bd.withNano(0)));
            cs.setTimestamp(4, Timestamp.valueOf(kt.withNano(0)));
        });
    }

    public void huyPhien(int phien) {
        call("{call usp_HuyPhien(?)}", cs -> cs.setInt(1, phien));
    }

    public void dangKy(int nd, int phien, String pt) {
        call("{call usp_DangKy(?, ?, ?)}", cs -> {
            cs.setInt(1, nd);
            cs.setInt(2, phien);
            cs.setString(3, pt);
        });
    }

    public void datGia(int nd, int phien, BigDecimal tien) {
        call("{call usp_DatGia(?, ?, ?)}", cs -> {
            cs.setInt(1, nd);
            cs.setInt(2, phien);
            cs.setBigDecimal(3, tien);
        });
    }

    public void capNhatPhien() {
        call("{call usp_CapNhatPhien}", cs -> {});
    }

    public void chotPhien(int phien) {
        call("{call usp_ChotPhien(?)}", cs -> cs.setInt(1, phien));
    }

    public void thanhToanDon(int nd, int dh, String pt) {
        call("{call usp_ThanhToanDon(?, ?, ?)}", cs -> {
            cs.setInt(1, nd);
            cs.setInt(2, dh);
            cs.setString(3, pt);
        });
    }

    public void dongGoi(int nv, int dh) {
        call("{call usp_DongGoi(?, ?)}", cs -> {
            cs.setInt(1, nv);
            cs.setInt(2, dh);
        });
    }

    public void giaoHang(int nv, int dh, String dv, String mvd) {
        call("{call usp_GiaoHang(?, ?, ?, ?)}", cs -> {
            cs.setInt(1, nv);
            cs.setInt(2, dh);
            cs.setNString(3, dv);
            cs.setString(4, mvd);
        });
    }

    public void nhanHang(int nd, int dh) {
        call("{call usp_NhanHang(?, ?)}", cs -> {
            cs.setInt(1, nd);
            cs.setInt(2, dh);
        });
    }

    public void huyDonQuaHan(int gio) {
        call("{call usp_HuyDonQuaHan(?)}", cs -> cs.setInt(1, gio));
    }

    @FunctionalInterface
    private interface Binder {
        void bind(CallableStatement cs) throws java.sql.SQLException;
    }

    private void call(String sql, Binder binder) {
        try {
            jdbc.execute((Connection con) -> {
                try (CallableStatement cs = con.prepareCall(sql)) {
                    binder.bind(cs);
                    cs.execute();
                    return null;
                }
            });
        } catch (DataAccessException ex) {
            throw new BizException(SqlErrorMapper.toMessage(ex));
        }
    }
}
