package vn.daugia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PasswordForm {
    @NotBlank(message = "Vui lòng nhập mật khẩu hiện tại")
    private String matKhauCu;

    @NotBlank(message = "Vui lòng nhập mật khẩu mới")
    @Size(min = 6, max = 100, message = "Mật khẩu mới từ 6 đến 100 ký tự")
    private String matKhauMoi;

    @NotBlank(message = "Vui lòng xác nhận mật khẩu mới")
    private String xacNhan;

    public String getMatKhauCu() { return matKhauCu; }
    public void setMatKhauCu(String matKhauCu) { this.matKhauCu = matKhauCu; }
    public String getMatKhauMoi() { return matKhauMoi; }
    public void setMatKhauMoi(String matKhauMoi) { this.matKhauMoi = matKhauMoi; }
    public String getXacNhan() { return xacNhan; }
    public void setXacNhan(String xacNhan) { this.xacNhan = xacNhan; }
}
