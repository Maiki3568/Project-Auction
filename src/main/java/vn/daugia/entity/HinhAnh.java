package vn.daugia.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "HinhAnh")
public class HinhAnh {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaHA")
    private Integer maHA;

    @Column(name = "MaVP", nullable = false)
    private Integer maVP;

    @Column(name = "DuongDan", nullable = false, length = 500)
    private String duongDan;

    public Integer getMaHA() { return maHA; }
    public void setMaHA(Integer maHA) { this.maHA = maHA; }
    public Integer getMaVP() { return maVP; }
    public void setMaVP(Integer maVP) { this.maVP = maVP; }
    public String getDuongDan() { return duongDan; }
    public void setDuongDan(String duongDan) { this.duongDan = duongDan; }
}
