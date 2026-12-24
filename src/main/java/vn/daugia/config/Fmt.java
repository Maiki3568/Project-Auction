package vn.daugia.config;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public class Fmt {
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter DTM = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter INPUT_DT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public String vnd(BigDecimal v) {
        if (v == null) return "0 ₫";
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
        return nf.format(v) + " ₫";
    }

    public String dt(LocalDateTime t) {
        return t == null ? "" : t.format(DT);
    }

    public String dtm(LocalDateTime t) {
        return t == null ? "" : t.format(DTM);
    }

    public String inputDt(LocalDateTime t) {
        return t == null ? "" : t.format(INPUT_DT);
    }

    public String ttPhien(String s) {
        if (s == null) return "";
        return switch (s) {
            case "CHUA_DIEN_RA" -> "Chưa diễn ra";
            case "DANG_DIEN_RA" -> "Đang diễn ra";
            case "DA_KET_THUC" -> "Đã kết thúc";
            case "DA_HUY" -> "Đã huỷ";
            default -> s;
        };
    }

    public String badgePhien(String s) {
        if (s == null) return "bg-secondary";
        return switch (s) {
            case "CHUA_DIEN_RA" -> "bg-info text-dark";
            case "DANG_DIEN_RA" -> "bg-success";
            case "DA_KET_THUC" -> "bg-secondary";
            case "DA_HUY" -> "bg-danger";
            default -> "bg-secondary";
        };
    }

    public String ttVp(String s) {
        if (s == null) return "";
        return switch (s) {
            case "CHO_DUYET" -> "Chờ duyệt";
            case "SAN_SANG" -> "Sẵn sàng đấu giá";
            case "DANG_DAU_GIA" -> "Đang đấu giá";
            case "DA_BAN" -> "Đã bán";
            default -> s;
        };
    }

    public String badgeVp(String s) {
        if (s == null) return "bg-secondary";
        return switch (s) {
            case "CHO_DUYET" -> "bg-warning text-dark";
            case "SAN_SANG" -> "bg-primary";
            case "DANG_DAU_GIA" -> "bg-success";
            case "DA_BAN" -> "bg-secondary";
            default -> "bg-secondary";
        };
    }

    public String ttDh(String s) {
        if (s == null) return "";
        return switch (s) {
            case "CHO_THANH_TOAN" -> "Chờ thanh toán";
            case "DA_THANH_TOAN" -> "Đã thanh toán";
            case "DA_DONG_GOI" -> "Đã đóng gói";
            case "DANG_GIAO" -> "Đang giao";
            case "HOAN_TAT" -> "Hoàn tất";
            case "DA_HUY" -> "Đã huỷ";
            default -> s;
        };
    }

    public String badgeDh(String s) {
        if (s == null) return "bg-secondary";
        return switch (s) {
            case "CHO_THANH_TOAN" -> "bg-warning text-dark";
            case "DA_THANH_TOAN" -> "bg-info text-dark";
            case "DA_DONG_GOI" -> "bg-primary";
            case "DANG_GIAO" -> "bg-secondary";
            case "HOAN_TAT" -> "bg-success";
            case "DA_HUY" -> "bg-danger";
            default -> "bg-secondary";
        };
    }

    public String ttTt(String s) {
        if (s == null) return "";
        return switch (s) {
            case "CHO_XU_LY" -> "Chờ xử lý";
            case "THANH_CONG" -> "Đã thanh toán";
            case "THAT_BAI" -> "Thất bại";
            case "DA_HOAN" -> "Đã hoàn cọc";
            default -> s;
        };
    }

    public String badgeTt(String s) {
        if (s == null) return "bg-secondary";
        return switch (s) {
            case "THANH_CONG" -> "bg-success";
            case "DA_HOAN" -> "bg-info text-dark";
            case "THAT_BAI" -> "bg-danger";
            default -> "bg-warning text-dark";
        };
    }

    public String cv(String s) {
        if (s == null) return "";
        return switch (s) {
            case "QUAN_TRI" -> "Quản trị viên";
            case "DUYET" -> "Người duyệt vật phẩm";
            case "GIAM_DINH" -> "Người giám định";
            case "DONG_GOI" -> "Nhân viên đóng gói";
            case "VAN_CHUYEN" -> "Nhân viên vận chuyển";
            case "CSKH" -> "Chăm sóc khách hàng";
            case "USER" -> "Người dùng";
            default -> s;
        };
    }

    public String tagPhien(String s) {
        if (s == null) return "tag-ended";
        return switch (s) {
            case "CHUA_DIEN_RA" -> "tag-upcoming";
            case "DANG_DIEN_RA" -> "tag-live";
            case "DA_KET_THUC" -> "tag-ended";
            case "DA_HUY" -> "tag-cancelled";
            default -> "tag-ended";
        };
    }

    public String tagVp(String s) {
        if (s == null) return "tag-pending";
        return switch (s) {
            case "CHO_DUYET" -> "tag-pending";
            case "SAN_SANG" -> "tag-ready";
            case "DANG_DAU_GIA" -> "tag-live";
            case "DA_BAN" -> "tag-sold";
            default -> "tag-ended";
        };
    }

    public String pt(String s) {
        if (s == null) return "";
        return switch (s) {
            case "CHUYEN_KHOAN" -> "Chuyển khoản";
            case "THE" -> "Thẻ ngân hàng";
            case "VI_DIEN_TU" -> "Ví điện tử";
            default -> s;
        };
    }
}
