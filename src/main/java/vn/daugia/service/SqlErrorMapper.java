package vn.daugia.service;

import java.sql.SQLException;

public final class SqlErrorMapper {
    private SqlErrorMapper() {}

    public static String toMessage(Throwable ex) {
        SQLException sql = findSql(ex);
        if (sql != null) {
            int code = sql.getErrorCode();
            String msg = sql.getMessage() == null ? "" : sql.getMessage();
            if (code >= 50000) {
                return msg;
            }
            if (code == 2627 || code == 2601) {
                String low = msg.toLowerCase();
                if (low.contains("uq_dk")) return "Bạn đã đăng ký phiên này rồi.";
                if (low.contains("ux_phien_mo")) return "Vật phẩm đang có phiên đấu giá chưa kết thúc.";
                if (low.contains("ux_tt_dk_thanhcong")) return "Đăng ký này đã có khoản đặt cọc thành công.";
                if (low.contains("ux_tt_dh_thanhcong")) return "Đơn hàng này đã được thanh toán thành công.";
                if (low.contains("danhgia") || low.contains("madh")) return "Đơn hàng này đã được đánh giá rồi.";
                if (low.contains("tendn") || low.contains("taikhoan")) return "Tên đăng nhập đã tồn tại.";
                if (low.contains("email")) return "Email đã được sử dụng.";
                if (low.contains("tendm")) return "Tên danh mục đã tồn tại.";
                return "Dữ liệu bị trùng lặp với bản ghi đã tồn tại.";
            }
            if (code == 547) {
                return "Dữ liệu vi phạm ràng buộc toàn vẹn của hệ thống.";
            }
            return "Không thể thực hiện thao tác dữ liệu. Vui lòng kiểm tra lại.";
        }
        return "Đã xảy ra lỗi khi xử lý yêu cầu. Vui lòng thử lại.";
    }

    private static SQLException findSql(Throwable ex) {
        Throwable cur = ex;
        while (cur != null) {
            if (cur instanceof SQLException se) return se;
            cur = cur.getCause();
        }
        return null;
    }
}
