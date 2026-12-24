package vn.daugia.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PhienForm {
    @NotNull(message = "Vui lòng chọn vật phẩm")
    private Integer maVP;

    @NotNull(message = "Vui lòng nhập giá khởi điểm")
    @DecimalMin(value = "1", message = "Giá khởi điểm phải lớn hơn 0")
    @Digits(integer = 18, fraction = 0, message = "Giá khởi điểm phải là số nguyên dương (tối đa 18 chữ số)")
    private BigDecimal giaKD;

    @NotNull(message = "Vui lòng chọn thời gian bắt đầu")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime batDau;

    @NotNull(message = "Vui lòng chọn thời gian kết thúc")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime ketThuc;

    public Integer getMaVP() { return maVP; }
    public void setMaVP(Integer maVP) { this.maVP = maVP; }
    public BigDecimal getGiaKD() { return giaKD; }
    public void setGiaKD(BigDecimal giaKD) { this.giaKD = giaKD; }
    public LocalDateTime getBatDau() { return batDau; }
    public void setBatDau(LocalDateTime batDau) { this.batDau = batDau; }
    public LocalDateTime getKetThuc() { return ketThuc; }
    public void setKetThuc(LocalDateTime ketThuc) { this.ketThuc = ketThuc; }
}
