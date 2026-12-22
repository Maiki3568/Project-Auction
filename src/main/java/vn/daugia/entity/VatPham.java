package vn.daugia.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "VatPham")
public class VatPham {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaVP")
    private Integer maVP;

    @Column(name = "TenVP", nullable = false, length = 150)
    private String tenVP;

    @Column(name = "MoTa", length = 1000)
    private String moTa;

    @Column(name = "NienDai", length = 100)
    private String nienDai;

    @Column(name = "TinhTrang", length = 255)
    private String tinhTrang;

    @Column(name = "MaDM", nullable = false)
    private Integer maDM;

    @Column(name = "MaNVDuyet")
    private Integer maNVDuyet;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;

    public Integer getMaVP() { return maVP; }
    public void setMaVP(Integer maVP) { this.maVP = maVP; }
    public String getTenVP() { return tenVP; }
    public void setTenVP(String tenVP) { this.tenVP = tenVP; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public String getNienDai() { return nienDai; }
    public void setNienDai(String nienDai) { this.nienDai = nienDai; }
    public String getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(String tinhTrang) { this.tinhTrang = tinhTrang; }
    public Integer getMaDM() { return maDM; }
    public void setMaDM(Integer maDM) { this.maDM = maDM; }
    public Integer getMaNVDuyet() { return maNVDuyet; }
    public void setMaNVDuyet(Integer maNVDuyet) { this.maNVDuyet = maNVDuyet; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}
