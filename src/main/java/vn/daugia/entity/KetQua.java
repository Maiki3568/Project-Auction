package vn.daugia.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "KetQua")
public class KetQua {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaKQ")
    private Integer maKQ;

    @Column(name = "MaPhien", nullable = false, unique = true)
    private Integer maPhien;

    @Column(name = "MaNguoiThang")
    private Integer maNguoiThang;

    @Column(name = "GiaChot", precision = 18, scale = 0)
    private BigDecimal giaChot;

    public Integer getMaKQ() { return maKQ; }
    public void setMaKQ(Integer maKQ) { this.maKQ = maKQ; }
    public Integer getMaPhien() { return maPhien; }
    public void setMaPhien(Integer maPhien) { this.maPhien = maPhien; }
    public Integer getMaNguoiThang() { return maNguoiThang; }
    public void setMaNguoiThang(Integer maNguoiThang) { this.maNguoiThang = maNguoiThang; }
    public BigDecimal getGiaChot() { return giaChot; }
    public void setGiaChot(BigDecimal giaChot) { this.giaChot = giaChot; }
}
