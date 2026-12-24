package vn.daugia.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "DonHang")
public class DonHang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDH")
    private Integer maDH;

    @Column(name = "MaKQ", nullable = false, unique = true)
    private Integer maKQ;

    @Column(name = "MaNguoiMua", nullable = false)
    private Integer maNguoiMua;

    @Column(name = "TongTien", nullable = false, precision = 18, scale = 0)
    private BigDecimal tongTien;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;

    @Column(name = "DonViVC", length = 100)
    private String donViVC;

    @Column(name = "MaVanDon", length = 50)
    private String maVanDon;

    @Column(name = "TaoLuc", insertable = false, updatable = false)
    private LocalDateTime taoLuc;

    public Integer getMaDH() { return maDH; }
    public void setMaDH(Integer maDH) { this.maDH = maDH; }
    public Integer getMaKQ() { return maKQ; }
    public void setMaKQ(Integer maKQ) { this.maKQ = maKQ; }
    public Integer getMaNguoiMua() { return maNguoiMua; }
    public void setMaNguoiMua(Integer maNguoiMua) { this.maNguoiMua = maNguoiMua; }
    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getDonViVC() { return donViVC; }
    public void setDonViVC(String donViVC) { this.donViVC = donViVC; }
    public String getMaVanDon() { return maVanDon; }
    public void setMaVanDon(String maVanDon) { this.maVanDon = maVanDon; }
    public LocalDateTime getTaoLuc() { return taoLuc; }
    public void setTaoLuc(LocalDateTime taoLuc) { this.taoLuc = taoLuc; }
}
