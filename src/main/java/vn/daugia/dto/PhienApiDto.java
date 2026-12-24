package vn.daugia.dto;

import java.math.BigDecimal;
import java.util.List;

public record PhienApiDto(
    int maPhien,
    String trangThai,
    String tenTrangThai,
    String badgeClass,
    BigDecimal giaKD,
    BigDecimal giaHT,
    String giaHTText,
    String batDauIso,
    String ketThucIso,
    String serverNowIso,
    boolean coKetQua,
    String tenNguoiThang,
    boolean toiThang,
    BigDecimal giaChot,
    String giaChotText,
    boolean daDangKy,
    boolean daCoc,
    String trangThaiCoc,
    List<BidItem> lichSu
) {
    public record BidItem(String nguoi, BigDecimal soTien, String soTienText, String thoiDiem, boolean cuaToi) {}
}
