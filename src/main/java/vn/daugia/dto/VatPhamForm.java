package vn.daugia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class VatPhamForm {
    private Integer maVP;

    @NotBlank(message = "Vui lòng nhập tên vật phẩm")
    @Size(max = 150, message = "Tên vật phẩm tối đa 150 ký tự")
    private String tenVP;

    @Size(max = 1000, message = "Mô tả tối đa 1000 ký tự")
    private String moTa;

    @Size(max = 100, message = "Niên đại tối đa 100 ký tự")
    private String nienDai;

    @Size(max = 255, message = "Tình trạng tối đa 255 ký tự")
    private String tinhTrang;

    @NotNull(message = "Vui lòng chọn danh mục")
    private Integer maDM;

    private String dsAnh;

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
    public String getDsAnh() { return dsAnh; }
    public void setDsAnh(String dsAnh) { this.dsAnh = dsAnh; }
}
