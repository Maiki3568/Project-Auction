package vn.daugia.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "DanhGia")
public class DanhGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDG")
    private Integer maDG;

    @Column(name = "MaDH", nullable = false, unique = true)
    private Integer maDH;

    @Column(name = "MaNguoiDG", nullable = false)
    private Integer maNguoiDG;

    @Column(name = "SoSao", nullable = false, columnDefinition = "TINYINT")
    private Integer soSao;

    @Column(name = "NoiDung", length = 1000)
    private String noiDung;

    public Integer getMaDG() { return maDG; }
    public void setMaDG(Integer maDG) { this.maDG = maDG; }
    public Integer getMaDH() { return maDH; }
    public void setMaDH(Integer maDH) { this.maDH = maDH; }
    public Integer getMaNguoiDG() { return maNguoiDG; }
    public void setMaNguoiDG(Integer maNguoiDG) { this.maNguoiDG = maNguoiDG; }
    public Integer getSoSao() { return soSao; }
    public void setSoSao(Integer soSao) { this.soSao = soSao; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
}
