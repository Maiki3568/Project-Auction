package vn.daugia.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PhienDauGia")
public class PhienDauGia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaPhien")
    private Integer maPhien;

    @Column(name = "MaVP", nullable = false)
    private Integer maVP;

    @Column(name = "GiaKD", nullable = false, precision = 18, scale = 0)
    private BigDecimal giaKD;

    @Column(name = "GiaHT", nullable = false, precision = 18, scale = 0)
    private BigDecimal giaHT;

    @Column(name = "BatDau", nullable = false)
    private LocalDateTime batDau;

    @Column(name = "KetThuc", nullable = false)
    private LocalDateTime ketThuc;

    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;

    public Integer getMaPhien() { return maPhien; }
    public void setMaPhien(Integer maPhien) { this.maPhien = maPhien; }
    public Integer getMaVP() { return maVP; }
    public void setMaVP(Integer maVP) { this.maVP = maVP; }
    public BigDecimal getGiaKD() { return giaKD; }
    public void setGiaKD(BigDecimal giaKD) { this.giaKD = giaKD; }
    public BigDecimal getGiaHT() { return giaHT; }
    public void setGiaHT(BigDecimal giaHT) { this.giaHT = giaHT; }
    public LocalDateTime getBatDau() { return batDau; }
    public void setBatDau(LocalDateTime batDau) { this.batDau = batDau; }
    public LocalDateTime getKetThuc() { return ketThuc; }
    public void setKetThuc(LocalDateTime ketThuc) { this.ketThuc = ketThuc; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}
