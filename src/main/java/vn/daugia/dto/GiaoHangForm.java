package vn.daugia.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class GiaoHangForm {
    @NotBlank(message = "Vui lòng nhập đơn vị vận chuyển")
    @Size(max = 100, message = "Đơn vị vận chuyển tối đa 100 ký tự")
    private String donViVC;

    @NotBlank(message = "Vui lòng nhập mã vận đơn")
    @Size(max = 50, message = "Mã vận đơn tối đa 50 ký tự")
    private String maVanDon;

    public String getDonViVC() { return donViVC; }
    public void setDonViVC(String donViVC) { this.donViVC = donViVC; }
    public String getMaVanDon() { return maVanDon; }
    public void setMaVanDon(String maVanDon) { this.maVanDon = maVanDon; }
}
