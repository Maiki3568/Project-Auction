package vn.daugia.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "LuotDatGia")
public class LuotDatGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaLuot")
    private Integer maLuot;

    @Column(name = "MaDK", nullable = false)
    private Integer maDK;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 0)
    private BigDecimal soTien;

    @Column(name = "ThoiDiem", nullable = false)
    private LocalDateTime thoiDiem;

    public Integer getMaLuot() { return maLuot; }
    public void setMaLuot(Integer maLuot) { this.maLuot = maLuot; }
    public Integer getMaDK() { return maDK; }
    public void setMaDK(Integer maDK) { this.maDK = maDK; }
    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien; }
    public LocalDateTime getThoiDiem() { return thoiDiem; }
    public void setThoiDiem(LocalDateTime thoiDiem) { this.thoiDiem = thoiDiem; }
}
