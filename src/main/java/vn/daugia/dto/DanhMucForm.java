package vn.daugia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DanhMucForm {
    private Integer maDM;

    @NotBlank(message = "Vui lòng nhập tên danh mục")
    @Size(max = 100, message = "Tên danh mục tối đa 100 ký tự")
    private String tenDM;

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
    private String moTa;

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
