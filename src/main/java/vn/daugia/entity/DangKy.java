package vn.daugia.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "DangKy")
public class DangKy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDK")
    private Integer maDK;

    @Column(name = "MaND", nullable = false)
    private Integer maND;

    @Column(name = "MaPhien", nullable = false)
    private Integer maPhien;

    @Column(name = "ThoiDiem", nullable = false)
    private LocalDateTime thoiDiem;

    @Column(name = "TienCoc", nullable = false, precision = 18, scale = 0)
    private BigDecimal tienCoc;

    public Integer getMaDK() { return maDK; }
    public void setMaDK(Integer maDK) { this.maDK = maDK; }
    public Integer getMaND() { return maND; }
    public void setMaND(Integer maND) { this.maND = maND; }
    public Integer getMaPhien() { return maPhien; }
    public void setMaPhien(Integer maPhien) { this.maPhien = maPhien; }
    public LocalDateTime getThoiDiem() { return thoiDiem; }
    public void setThoiDiem(LocalDateTime thoiDiem) { this.thoiDiem = thoiDiem; }
    public BigDecimal getTienCoc() { return tienCoc; }
    public void setTienCoc(BigDecimal tienCoc) { this.tienCoc = tienCoc; }
}
