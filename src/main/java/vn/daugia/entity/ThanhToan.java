package vn.daugia.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ThanhToan")
public class ThanhToan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaTT")
    private Integer maTT;

    @Column(name = "SoTien", nullable = false, precision = 18, scale = 0)
    private BigDecimal soTien;

    @Column(name = "PhuongThuc", nullable = false, length = 20)
    private String phuongThuc;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;

    @Column(name = "MaDK")
    private Integer maDK;

    @Column(name = "MaDH")
    private Integer maDH;

    @Column(name = "ThoiDiem", nullable = false)
    private LocalDateTime thoiDiem;

    public Integer getMaTT() { return maTT; }
    public void setMaTT(Integer maTT) { this.maTT = maTT; }
    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien; }
    public String getPhuongThuc() { return phuongThuc; }
    public void setPhuongThuc(String phuongThuc) { this.phuongThuc = phuongThuc; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public Integer getMaDK() { return maDK; }
    public void setMaDK(Integer maDK) { this.maDK = maDK; }
    public Integer getMaDH() { return maDH; }
    public void setMaDH(Integer maDH) { this.maDH = maDH; }
    public LocalDateTime getThoiDiem() { return thoiDiem; }
    public void setThoiDiem(LocalDateTime thoiDiem) { this.thoiDiem = thoiDiem; }
}
