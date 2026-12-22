package vn.daugia.dto;

import jakarta.validation.constraints.Size;

public class GiamDinhForm {
    @Size(max = 100, message = "Niên đại tối đa 100 ký tự")
    private String nienDai;

    @Size(max = 255, message = "Tình trạng tối đa 255 ký tự")
    private String tinhTrang;

    public String getNienDai() { return nienDai; }
    public void setNienDai(String nienDai) { this.nienDai = nienDai; }
    public String getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(String tinhTrang) { this.tinhTrang = tinhTrang; }
}
