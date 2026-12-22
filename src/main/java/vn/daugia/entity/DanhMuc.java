package vn.daugia.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "DanhMuc")
public class DanhMuc {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaDM")
    private Integer maDM;

    @Column(name = "TenDM", nullable = false, unique = true, length = 100)
    private String tenDM;

    @Column(name = "MoTa", length = 500)
    private String moTa;

    @Column(name = "MaCha")
    private Integer maCha;

    public Integer getMaDM() { return maDM; }
    public void setMaDM(Integer maDM) { this.maDM = maDM; }
    public String getTenDM() { return tenDM; }
    public void setTenDM(String tenDM) { this.tenDM = tenDM; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public Integer getMaCha() { return maCha; }
    public void setMaCha(Integer maCha) { this.maCha = maCha; }
}
