package vn.daugia.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "NguoiDung")
public class NguoiDung {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaND")
    private Integer maND;

    @Column(name = "TenDN", nullable = false, unique = true, length = 50)
    private String tenDN;

    @Column(name = "MatKhau", nullable = false, length = 100)
    private String matKhau;

    @Column(name = "Email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "HoTen", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "SDT", nullable = false, length = 15)
    private String sdt;

    @Column(name = "DiaChi", nullable = false, length = 255)
    private String diaChi;

    public Integer getMaND() { return maND; }
    public void setMaND(Integer maND) { this.maND = maND; }
    public String getTenDN() { return tenDN; }
    public void setTenDN(String tenDN) { this.tenDN = tenDN; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
}
