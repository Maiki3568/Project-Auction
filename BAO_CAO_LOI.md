# BÁO CÁO KIỂM THỬ LOGIC — HỆ THỐNG ĐẤU GIÁ ĐỒ CỔ TRỰC TUYẾN

> **Lưu ý:** Chưa chỉnh sửa bất kỳ dòng source code, file cấu hình hay dữ liệu gốc nào. Báo cáo này chỉ tổng hợp kết quả rà soát và kiểm thử thực tế để chờ duyệt.

## 1. Thông tin môi trường & phạm vi kiểm thử

- **Chuẩn nghiệp vụ:** `d:\PJ4-FINALE\Project-Auction\Đề bài.docx` (đã đọc đầy đủ 6 trang — bản rút gọn đã hiệu chỉnh).
- **Công nghệ:** Java 21 (Temurin 21.0.13.1), Spring Boot 4.1.4 (Maven Wrapper `mvnw.cmd`), Thymeleaf, Spring Security, JPA/JDBC, SQL Server (`localhost:1433`, DB `DauGiaDoCo`).
- **Build & Run:** `.\mvnw.cmd -DskipTests package` → `java -jar target\auction-system-1.0.0.jar` (không chạy `mvn test` và không chạy `database.sql` để bảo toàn dữ liệu hiện có).
- **URL đang chạy:** `http://localhost:8080` (phản hồi `HTTP 200`).
- **Dữ liệu kiểm thử:** Tất cả dữ liệu tạo mới đều có tiền tố `TEST_` (`TEST_buyer1`, `TEST_buyer2`, `TEST_badphone`, `TEST_người1`, `TEST_staff1`, vật phẩm `#7..#11`, phiên `#6..#9`, đơn hàng `#3`, đánh giá `#1`). Toàn bộ dữ liệu demo gốc (6 nhân viên, 3 người dùng, 5 danh mục, 6 vật phẩm, 5 phiên, 2 đơn hàng) được giữ nguyên.
- **Trình duyệt:** Đã mở `http://localhost:8080` trên trình duyệt mặc định Windows (`Start-Process "http://localhost:8080"`). Việc điều khiển & đọc console trực tiếp bằng browser subagent bị chặn do Chrome chưa bật remote debugging (`DevToolsActivePort` không tồn tại) — chi tiết ở Mục 6.

---

## 2. Bảng đối chiếu yêu cầu trong `Đề bài.docx` → File xử lý → Đánh giá

| Mục đề bài | Yêu cầu nghiệp vụ | File xử lý chính | Đánh giá | Ghi chú |
|---|---|---|---|---|
| **Mục 1.1** | Thực thể **Người dùng** (`MaND`, `TenDN`, `Email`, `HoTen`, `SDT`, `DiaChi`); `TenDN` và `Email` không trùng | `database.sql:23-31`, `NguoiDung.java`, `RegisterForm.java`, `ProfileForm.java`, `AuthBizService.java` | **Sai (validation / kiểu cột)** | Unique DB có đủ; nhưng thiếu `@Pattern` kiểm tra SĐT và `TenDN` là `VARCHAR(50)` làm hỏng ký tự tiếng Việt có dấu (xem `BUG-03`, `BUG-07`). |
| **Mục 1.2** | Thực thể **Nhân viên** (1 trong 6 chức vụ, `TaiKhoan` không trùng) | `database.sql:32-39`, `NhanVienService.java`, `AdminNhanVienController.java`, `SecurityConfig.java` | **Sai (session / RBAC)** | Ràng buộc 1 chức vụ & unique đúng; nhưng đổi chức vụ không làm mới/hủy phiên đang đăng nhập (`BUG-04`), và `QUAN_TRI` bị chặn 403 ở `/admin/don-hang`, `/admin/danh-gia` (`BUG-08`). |
| **Mục 1.3** | Thực thể **Danh mục đồ cổ** (tự quan hệ cha–con, tên không trùng) | `database.sql:40-46`, `DanhMucService.java`, `AdminDanhMucController.java` | **Đúng** | Có `CK_DM_Cha`, chặn vòng lặp đa cấp trong `DanhMucService.save`. |
| **Mục 1.4** | Thực thể **Vật phẩm** (mặc định `CHO_DUYET`, có `MaNVDuyet` mới sang `SAN_SANG`, `DA_BAN` không tạo phiên mới) | `database.sql:47-59`, `VatPhamService.java`, `AdminVatPhamController.java`, `admin/vat-pham.html` | **Sai** | Cho sửa vật phẩm `SAN_SANG` mà không reset về `CHO_DUYET` (`BUG-02`); click xem vật phẩm `CHO_DUYET` bị 404 (`BUG-05`); `DUYET` được dù chưa giám định (`BUG-12`). |
| **Mục 1.5** | Thực thể **Hình ảnh vật phẩm** (1-N) | `database.sql:60-64`, `MediaStorageService.java`, `VatPhamService.java` | **Sai (bảo mật)** | Upload file có kiểm tra magic bytes; nhưng nhập link `dsAnh` không kiểm tra giao thức, cho lưu `javascript:alert(1)` (`BUG-06`). |
| **Mục 1.6** | Thực thể **Phiên đấu giá** (4 trạng thái; `GiaHT` mặc định bằng `GiaKD`) | `database.sql:65-78, 163-176`, `PhienForm.java`, `AdminPhienController.java`, `PhienScheduler.java` | **Sai (một phần)** | `GiaHT` mặc định bằng `GiaKD` đúng; chặn `KetThuc <= BatDau` và `GiaKD <= 0` đúng; nhưng cho phép `BatDau` tuỳ ý trong quá khứ (`BUG-09`). |
| **Mục 1.7** | Thực thể **Đăng ký tham gia đấu giá** (UNIQUE theo cặp người dùng–phiên, kèm tiền cọc) | `database.sql:79-87, 177-191`, `HomeController.java:118-132` | **Đúng** | `UQ_DK(MaND, MaPhien)` + `usp_DangKy` khóa `UPDLOCK, HOLDLOCK`, cọc 10% làm tròn lên (`CEILING`). |
| **Mục 1.8** | Thực thể **Lượt đặt giá** (cao hơn giá hiện tại, chỉ khi `DANG_DIEN_RA`) | `database.sql:88-93, 192-212`, `HomeController.java:134-169`, `phien.js` | **Đúng (nghiệp vụ lõi) / Lỗi UI & phụ** | Kiểm tra `DANG_DIEN_RA`, `SoTien > GiaHT`, khóa đồng thời đúng; tuy nhiên cho tự đặt giá đè lên chính mình (`BUG-11`) và lỗi đồng bộ UI `phien.js` (`BUG-10`). |
| **Mục 1.9** | Thực thể **Kết quả đấu giá** (chỉ tạo khi `DA_KET_THUC`; `DA_HUY` không tạo; không có người đặt thì `NULL`) | `database.sql:94-103, 213-252` | **Đúng** | Đã kiểm chứng thực tế trên phiên `#7` (có người thắng), `#8` (không ai đặt), `#9` (đã hủy). |
| **Mục 1.10** | Thực thể **Đơn hàng** (1-1 với `KetQua`, `MaNguoiMua` phải trùng `MaNguoiThang`) | `database.sql:104-119`, `DonHangService.java`, `AdminDonHangController.java` | **Đúng** | FK ghép `FK_DH_KQ(MaKQ, MaNguoiMua)` ép toàn vẹn ở mức DB. |
| **Mục 1.11** | Thực thể **Thanh toán** (gắn đúng 1 trong 2 `MaDK` hoặc `MaDH`) | `database.sql:120-133, 253-267` | **Đúng (có lưu ý)** | `CK_TT_MotMuc`, filtered unique index chống thanh toán thành công trùng lặp đúng; nhưng `usp_ThanhToanDon` không kiểm tra hạn 48h trực tiếp (`BUG-13`). |
| **Mục 1.12** | Thực thể **Đánh giá** (1-1 với `DonHang`, 1–5 sao, sau khi `HOAN_TAT`, đúng người mua) | `database.sql:134-151`, `DonHangService.java:181-203` | **Đúng** | Có FK ghép `FK_DG_DH`, `UNIQUE MaDH`, `CHECK (SoSao BETWEEN 1 AND 5)` và trigger `trg_DanhGia`. |
| **Mục 3 – QT1** | Giá đặt phải cao hơn giá hiện tại | `database.sql:208`, `HomeController.java` | **Đúng** | Đã tái hiện từ chối `=` và `<` giá hiện tại, thập phân, âm, chữ. |
| **Mục 3 – QT2** | Chỉ đặt giá khi phiên `DANG_DIEN_RA` | `database.sql:202` | **Đúng** | Đã tái hiện từ chối đặt trước giờ mở (`#9`) và sau giờ đóng (`#7`). |
| **Mục 3 – QT3** | Mỗi người dùng chỉ đăng ký 1 lần/phiên | `database.sql:86, 184` | **Đúng** | Đã tái hiện từ chối đăng ký lần 2 trên `#9`. |
| **Mục 3 – QT4** | Chỉ tạo phiên cho vật phẩm đã duyệt & `SAN_SANG`; `DA_BAN` không đấu giá lại | `database.sql:169-171` | **Đúng (nhưng hổng do `BUG-02`)** | `usp_TaoPhien` chặn đúng; nhưng có thể sửa nội dung vật phẩm `SAN_SANG` sau khi đã duyệt (`BUG-02`). |
| **Mục 3 – QT5** | Tối đa 1 phiên `CHUA_DIEN_RA`/`DANG_DIEN_RA` cho mỗi vật phẩm | `database.sql:77-78` | **Đúng** | Có filtered unique index `UX_Phien_Mo`. |
| **Mục 3 – QT6** | `KetQua` chỉ tạo khi `DA_KET_THUC`; `DA_HUY` không tạo `KetQua`/`DonHang` | `database.sql:213-252` | **Đúng** | Đã đối chiếu SQL trên `#7`, `#8`, `#9`. |
| **Mục 3 – QT7** | `MaNguoiMua` = `MaNguoiThang`; `MaNguoiDG` = `MaNguoiMua` | `database.sql:114, 141` | **Đúng** | FK ghép + kiểm tra ở service và SP. |
| **Mục 4 (B1–B8)** | Luồng chính: đăng ký → xem → cọc → đặt giá → kết thúc → tạo đơn → thanh toán phần còn lại → đóng gói/giao → đánh giá | Toàn bộ luồng `Auth` / `Home` / `Toi` / `Admin` | **Đúng** | Đã chạy trọn luồng trên `TEST_buyer1` + Phiên `#7` + Đơn `#3` + Đánh giá `#1`. |

---

## 3. Danh sách lỗi phát hiện

### `BUG-01` — POST không có quyền hoặc thiếu CSRF trả về **HTTP 500** thay vì **HTTP 403**
- **Mức độ:** **Cao**
- **Trạng thái:** **Đã tái hiện** (kèm log server)
- **Bước tái hiện:**
  1. Đăng nhập `giamdinh`, gửi `POST /admin/vat-pham/1/duyet` (kèm CSRF hợp lệ).
  2. Hoặc dùng `TEST_buyer1` gửi `POST /phien/7/dat-gia` với `soTien=1200000` nhưng không gửi `_csrf`.
  3. Hoặc dùng `admin` gửi `POST /phien/7/dat-gia` với `soTien=1200000`.
- **Kết quả mong đợi:** Trả về HTTP `403 Forbidden`.
- **Kết quả thực tế:** Cả 3 trường hợp đều trả về **HTTP `500`** với log server:
  `ERROR vn.daugia.config.GlobalAdvice : Lỗi xử lý tại /error/403: Request method 'POST' is not supported`
  (lúc `17:11:48.594`, `17:13:16.921`, `17:13:16.954`).
- **File & dòng gây lỗi:**
  - `src/main/java/vn/daugia/config/SecurityConfig.java:97` (dùng `accessDeniedPage("/error/403")` — forward giữ nguyên HTTP method `POST`).
  - `src/main/java/vn/daugia/controller/ErrorPageController.java:8` (chỉ khai báo `@GetMapping("/error/403")`).
  - `src/main/java/vn/daugia/config/GlobalAdvice.java:105-115` (`@ExceptionHandler(Exception.class)` nuốt lỗi `HttpRequestMethodNotSupportedException` và đổi thành HTTP 500).
- **Cách sửa:** Đổi `@GetMapping("/error/403")` thành `@RequestMapping("/error/403")` và set `response.setStatus(HttpServletResponse.SC_FORBIDDEN)` (hoặc cấu hình `AccessDeniedHandler` trả thẳng 403/JSON cho API).

---

### `BUG-02` — Admin sửa vật phẩm đã duyệt (`SAN_SANG`) mà không reset trạng thái về `CHO_DUYET`
- **Mức độ:** **Cao**
- **Trạng thái:** **Đã tái hiện**
- **Bước tái hiện:**
  1. `admin` tạo vật phẩm `TEST_Binh Co Win` (`MaVP=7`).
  2. `giamdinh` giám định (`NienDai='TEST_The ky 18'`, `TinhTrang='TEST_Nguyen ven'`).
  3. `duyet` duyệt vật phẩm → SQL: `TrangThai='SAN_SANG'`, `MaNVDuyet=2`.
  4. `admin` sửa `MaVP=7` thành `TenVP='TEST_Binh Co Win (Da Sua Sau Duyet)'`, `NienDai='TEST_TK21 (Gia Mao)'`, `MoTa='TEST_Da sua noi dung sau khi duyet!'` qua `POST /admin/vat-pham/luu`.
- **Kết quả mong đợi:** Hoặc không cho sửa vật phẩm đã duyệt, hoặc nếu cho sửa thì phải reset `TrangThai='CHO_DUYET'` và `MaNVDuyet=NULL` để thẩm định/duyệt lại.
- **Kết quả thực tế:** Hệ thống trả `HTTP 302 OK: Cập nhật vật phẩm thành công!`. Truy vấn SQL:
  `7 | TEST_Binh Co Win (Da Sua Sau Duyet) | TEST_TK21 (Gia Mao) | 2 | SAN_SANG`.
  Có thể đánh tráo toàn bộ tên/mô tả/niên đại/ảnh vật phẩm sau khi đã duyệt rồi mở phiên đấu giá ngay.
- **File & dòng gây lỗi:**
  - `src/main/java/vn/daugia/service/VatPhamService.java:25-27` (`canEditAdmin()` cho phép sửa cả `SAN_SANG`).
  - `src/main/java/vn/daugia/service/VatPhamService.java:166-225` (`saveByAdmin` không reset `TrangThai` và `MaNVDuyet` khi sửa vật phẩm đang `SAN_SANG`).
- **Cách sửa:** Khi sửa vật phẩm đang ở `SAN_SANG`, reset `vp.setTrangThai("CHO_DUYET")` và `vp.setMaNVDuyet(null)` (hoặc khóa sửa hoàn toàn sau khi duyệt, tùy nghiệp vụ).

---

### `BUG-03` — `NguoiDung.TenDN` dùng `VARCHAR(50)` làm hỏng tên đăng nhập tiếng Việt có dấu và khóa tài khoản ngay sau đăng ký
- **Mức độ:** **Cao**
- **Trạng thái:** **Đã tái hiện**
- **Bước tái hiện:**
  1. Đăng ký tài khoản với `tenDN = "TEST_người1"`, `email = "test_vn1@demo.vn"`, `matKhau = "Test@1234"`.
  2. Ngay sau đó đăng nhập bằng đúng `username = "TEST_người1"`, `password = "Test@1234"`.
- **Kết quả mong đợi:** Hoặc từ chối đăng ký tên đăng nhập có dấu/ký tự đặc biệt bằng `@Pattern`, hoặc lưu/đăng nhập được đúng giá trị đã đăng ký.
- **Kết quả thực tế:** Đăng ký thành công (`HTTP 302 -> /login`), nhưng SQL Server lưu thành **`TEST_ngư?i1`** (`MaND=7`). Đăng nhập bằng `TEST_người1` thất bại (`HTTP 302 -> /login?error`).
- **File & dòng gây lỗi:**
  - `database.sql:25` (`TenDN VARCHAR(50) NOT NULL UNIQUE`) — tương tự `database.sql:35` (`NhanVien.TaiKhoan VARCHAR(50)`).
  - `src/main/java/vn/daugia/dto/RegisterForm.java:8-10` (thiếu `@Pattern` giới hạn ký tự ASCII không dấu cho `tenDN`).
  - `src/main/java/vn/daugia/dto/NhanVienForm.java:13-15` (cùng thiếu `@Pattern`).
- **Cách sửa:** Thêm `@Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "...")` cho `RegisterForm.tenDN` và `NhanVienForm.taiKhoan` (hoặc đổi cột sang `NVARCHAR(50)` nếu muốn hỗ trợ Unicode).

---

### `BUG-04` — Đổi chức vụ nhân viên không làm mới hoặc hủy phiên đăng nhập đang hoạt động
- **Mức độ:** **Cao**
- **Trạng thái:** **Đã tái hiện**
- **Bước tái hiện:**
  1. `admin` tạo nhân viên `TEST_staff1` với chức vụ `DUYET`.
  2. Đăng nhập `TEST_staff1` (kiểm tra `GET /admin/vat-pham` → `HTTP 200`).
  3. `admin` đổi chức vụ `TEST_staff1` từ `DUYET` sang `DONG_GOI`.
  4. Dùng nguyên session cũ của `TEST_staff1` gọi `GET /admin/vat-pham` và `GET /admin/don-hang`.
- **Kết quả mong đợi:** Quyền cũ (`DUYET`) bị thu hồi ngay (`GET /admin/vat-pham` → `403`, buộc đăng nhập lại hoặc cập nhật quyền mới).
- **Kết quả thực tế:** Session cũ vẫn giữ nguyên quyền cũ: `GET /admin/vat-pham = 200` (lẽ ra `403`), `GET /admin/don-hang = 403` (lẽ ra `200`).
- **File & dòng gây lỗi:** `src/main/java/vn/daugia/service/NhanVienService.java:47-86` (không gọi `SessionRegistry`/invalidate session khi đổi `chucVu` hoặc đổi mật khẩu).
- **Cách sửa:** Cấu hình `SessionRegistry` trong Spring Security và expire toàn bộ session của nhân viên đó khi `chucVu` thay đổi (hoặc dùng filter đối chiếu lại vai trò từ DB).

---

### `BUG-05` — Nhân viên click vào vật phẩm `CHO_DUYET` trên `/admin/vat-pham` bị lỗi **HTTP 404**
- **Mức độ:** **Trung bình**
- **Trạng thái:** **Đã tái hiện**
- **Bước tái hiện:**
  1. Đăng nhập `admin`, `giamdinh` hoặc `duyet`.
  2. Vào `/admin/vat-pham`, click vào tên vật phẩm `TEST_Binh Co Win` (`MaVP=7`, đang `CHO_DUYET`, link `/vat-pham/7`).
- **Kết quả mong đợi:** Nhân viên có quyền (`QUAN_TRI`, `GIAM_DINH`, `DUYET`) xem được đầy đủ hồ sơ (mô tả, tất cả hình ảnh) trước khi giám định/duyệt.
- **Kết quả thực tế:** Cả 3 vai trò `admin`, `giamdinh`, `duyet` đều nhận **HTTP `404`**. Bảng `/admin/vat-pham` cũng không hiển thị mô tả (`MoTa`) hay gallery ảnh.
- **File & dòng gây lỗi:**
  - `src/main/resources/templates/admin/vat-pham.html:111` (trỏ link tới `/vat-pham/{id}` công khai).
  - `src/main/java/vn/daugia/service/VatPhamService.java:105-107` (`getPublicDetail` chặn mọi vật phẩm `CHO_DUYET` không phân biệt người xem là nhân viên hay khách).
- **Cách sửa:** Tạo endpoint `/admin/vat-pham/{id}` riêng cho `QUAN_TRI`/`GIAM_DINH`/`DUYET` (hiển thị đủ mô tả & gallery), hoặc cho phép 3 role đó xem `CHO_DUYET` trong `getPublicDetail`.

---

### `BUG-06` — Đường dẫn hình ảnh (`dsAnh`) không kiểm tra giao thức URL (chấp nhận `javascript:alert(1)`)
- **Mức độ:** **Trung bình**
- **Trạng thái:** **Đã tái hiện**
- **Bước tái hiện:**
  1. Đăng nhập `admin`, tạo vật phẩm `TEST_Item_BadUrl` (`MaVP=10`) với `dsAnh = "javascript:alert(1)"`.
- **Kết quả mong đợi:** Từ chối các URL không bắt đầu bằng `/`, `http://`, `https://`.
- **Kết quả thực tế:** Lưu thành công vào DB (`HinhAnh`: `MaHA=10 | MaVP=10 | DuongDan='javascript:alert(1)'`).
- **File & dòng gây lỗi:** `src/main/java/vn/daugia/service/VatPhamService.java:179-186, 199-210`.
- **Cách sửa:** Kiểm tra whitelist giao thức cho từng dòng URL trong `dsAnh` (chỉ cho phép đường dẫn nội bộ `/img/...`, `/media/...` hoặc `http://`/`https://` hợp lệ).

---

### `BUG-07` — Thiếu kiểm tra định dạng số điện thoại (`SDT`) khi đăng ký và cập nhật hồ sơ
- **Mức độ:** **Trung bình**
- **Trạng thái:** **Đã tái hiện**
- **Bước tái hiện:**
  1. Đăng ký tài khoản `TEST_badphone` (`email = "test_badphone@demo.vn"`) với `sdt = "khong-phai-sdt"`.
- **Kết quả mong đợi:** Từ chối số điện thoại sai định dạng.
- **Kết quả thực tế:** Đăng ký thành công (`HTTP 302 -> /login`), SQL lưu: `6 | TEST_badphone | test_badphone@demo.vn | khong-phai-sdt`.
- **File & dòng gây lỗi:**
  - `src/main/java/vn/daugia/dto/RegisterForm.java:25-27`
  - `src/main/java/vn/daugia/dto/ProfileForm.java:18-20`
- **Cách sửa:** Bổ sung `@Pattern(regexp = "^(\\+84|0)[0-9]{8,10}$", message = "Số điện thoại không hợp lệ")`.

---

### `BUG-08` — Trang `/admin` dashboard rò rỉ dữ liệu cho vai trò không có quyền; `QUAN_TRI` không xem được đơn hàng & đánh giá
- **Mức độ:** **Trung bình**
- **Trạng thái:** **Đã tái hiện**
- **Bước tái hiện:**
  1. Đăng nhập lần lượt `donggoi`, `vanchuyen`, `cskh`: gọi `GET /admin/vat-pham` và `GET /admin/phien` → `403`. Nhưng gọi `GET /admin` → `200`, nội dung HTML vẫn hiển thị `Bình gốm hoa lam` (vật phẩm chờ duyệt) và `Tranh sơn mài phố cổ` (phiên đấu giá gần đây).
  2. Đăng nhập `admin` (`QUAN_TRI`): gọi `GET /admin/don-hang` và `GET /admin/danh-gia` → `403`.
- **Kết quả mong đợi:** Chỉ hiển thị khối dữ liệu dashboard đúng theo quyền vai trò; (cân nhắc) cho phép `QUAN_TRI` xem chế độ chỉ-đọc đối với đơn hàng và đánh giá.
- **Kết quả thực tế:** Cả 3 vai trò `donggoi`, `vanchuyen`, `cskh` đều có `SeesPendingItem=True` và `SeesRecentSession=True` trên `/admin`. Ngoài ra `AdminDashboardController.java:53` còn truy vấn và đưa `recentOrders` vào model dù template `admin/dashboard.html` không dùng.
- **File & dòng gây lỗi:**
  - `src/main/java/vn/daugia/controller/AdminDashboardController.java:33-54`
  - `src/main/resources/templates/admin/dashboard.html:92-141`
  - `src/main/java/vn/daugia/config/SecurityConfig.java:77-80`
- **Cách sửa:** Bọc các truy vấn và khối hiển thị `pendingItems`/`recentSessions` theo đúng role; bỏ biến `recentOrders` thừa; quyết định rõ có mở GET chỉ-đọc `/admin/don-hang` và `/admin/danh-gia` cho `QUAN_TRI` hay không.

---

### `BUG-09` — Cho phép tạo phiên đấu giá với thời gian bắt đầu (`BatDau`) tuỳ ý trong quá khứ
- **Mức độ:** **Trung bình**
- **Trạng thái:** **Đã tái hiện**
- **Bước tái hiện:**
  1. `admin` tạo phiên cho vật phẩm `TEST_Item_PastStart` (`MaVP=11`, đã duyệt `SAN_SANG`) với `BatDau = 2020-01-01T00:00`, `KetThuc = 2026-12-26T17:17`, `GiaKD = 500000`.
- **Kết quả mong đợi:** Từ chối thời gian bắt đầu quá khứ (hoặc chỉ cho sai lệch vài giây/phút khi mở ngay).
- **Kết quả thực tế:** Tạo thành công (`Phiên #6 | MaVP=11 | BatDau=2020-01-01 00:00:00 | TrangThai=DANG_DIEN_RA`). Đã hủy ngay phiên `#6` sau khi kiểm thử để giữ sạch dữ liệu.
- **File & dòng gây lỗi:**
  - `database.sql:163-175` (`usp_TaoPhien` chỉ kiểm tra `@kt <= @bd OR @kt <= SYSDATETIME()`, không kiểm tra `@bd`).
  - `src/main/java/vn/daugia/dto/PhienForm.java:20-26`.
- **Cách sửa:** Thêm kiểm tra `@bd` không được nhỏ hơn `SYSDATETIME()` quá một ngưỡng hợp lý (ví dụ 1–5 phút).

---

### `BUG-10` — Lỗi đồng bộ giao diện real-time trong `phien.js` khi phiên chuyển trạng thái qua polling
- **Mức độ:** **Trung bình**
- **Trạng thái:** **Nghi ngờ do đọc code** (chưa kiểm tra DOM trực tiếp trên trình duyệt do Chrome chưa bật remote debugging; JSON `/api/phien/7` đã xác nhận `toiThang: true`, `trangThai: "DA_KET_THUC"`)
- **Mô tả:**
  1. Trong `phien.js:74-90`, hàm `renderResult(d)` chỉ dựng hộp chữ `"Kết quả phiên: Bạn đã thắng phiên đấu giá này!"` và giá chốt, **không dựng nút `<a href="/toi/don-hang">Tới trang đơn hàng để thanh toán</a>`** như bản render Thymeleaf ở `phien-detail.html:113-115`. Người thắng phải nhấn F5 tải lại trang mới thấy nút thanh toán.
  2. Hàm `syncForms(d)` (`phien.js:107-128`) chỉ enable/disable `#bid-input` và `#bid-btn`, **không ẩn/disable các nút đặt giá nhanh `.quick-bid-btn`** khi phiên kết thúc qua polling.
- **File & dòng gây lỗi:**
  - `src/main/resources/static/js/phien.js:74-128`
  - `src/main/resources/templates/phien-detail.html:113-115, 166-173`
- **Cách sửa:** Khi `d.toiThang === true`, bổ sung tạo thẻ `<a>` tới `/toi/don-hang` trong `renderResult(d)`; đồng thời đồng bộ `disabled`/ẩn cho `.quick-bid-btn` trong `syncForms(d)`.

---

### `BUG-11` — Cho phép người đang dẫn đầu tự đặt giá đè lên chính lượt đặt cao nhất của mình (self-outbidding)
- **Mức độ:** **Thấp**
- **Trạng thái:** **Đã tái hiện**
- **Bước tái hiện:**
  1. Trên phiên `#7`, `TEST_buyer1` đặt `1.000.001 ₫` (đang là người dẫn đầu duy nhất).
  2. `TEST_buyer1` đặt tiếp `1.100.000 ₫`.
- **Kết quả mong đợi:** Nên cảnh báo hoặc chặn tự đặt giá đè lên chính mình (tránh thao tác nhầm đẩy giá).
- **Kết quả thực tế:** Cả hai lượt đều thành công (`MaLuot=9` = `1000001`, `MaLuot=10` = `1100000`, đều của `TEST_buyer1`). *(Lưu ý: `Đề bài.docx` không cấm quy tắc này — chỉ nêu khuyến nghị nghiệp vụ).*
- **File & dòng gây lỗi:** `database.sql:192-212` (`usp_DatGia`).
- **Cách sửa:** Nếu muốn chặn, kiểm tra lượt `TOP 1` của phiên trong `usp_DatGia`: nếu `MaND` của lượt cao nhất trùng `@nd` thì báo lỗi (hoặc hỏi xác nhận phía UI).

---

### `BUG-12` — `DUYET` được vật phẩm chưa giám định & GET `?edit=`/`?gd=` vẫn mở form cho vật phẩm bị khóa
- **Mức độ:** **Thấp**
- **Trạng thái:** **Đã tái hiện**
- **Bước tái hiện:**
  1. `TEST_Binh Co NoBid` (`MaVP=8`) và `TEST_Binh Co Future` (`MaVP=9`) có `NienDai = NULL`, `TinhTrang = NULL`. `duyet` vẫn duyệt thành công sang `SAN_SANG`.
  2. `giamdinh` truy cập `GET /admin/vat-pham?gd=2` (vật phẩm demo đang `DANG_DAU_GIA`) → vẫn hiện form giám định (`ShowsForm=True`).
  3. `admin` truy cập `GET /admin/vat-pham?edit=7` (khi đang `DANG_DAU_GIA`) → vẫn hiện form sửa (`ShowsForm=True`), đến khi bấm lưu POST mới bị chặn `"Không thể sửa vật phẩm đang đấu giá hoặc đã bán."`.
- **File & dòng gây lỗi:**
  - `database.sql:154-161` (`usp_DuyetVatPham` không kiểm tra đã có `NienDai`/`TinhTrang`).
  - `src/main/java/vn/daugia/controller/AdminVatPhamController.java:46-59`.
- **Cách sửa:** Kiểm tra trạng thái ngay ở handler GET `?edit=` và `?gd=` (redirect kèm flash `err` thay vì mở form); cân nhắc bổ sung cảnh báo/yêu cầu giám định trước khi duyệt nếu quy trình nội bộ bắt buộc.

---

### `BUG-13` — `usp_ThanhToanDon` không kiểm tra trực tiếp điều kiện quá hạn 48 giờ
- **Mức độ:** **Thấp**
- **Trạng thái:** **Nghi ngờ do đọc code**
- **Mô tả:** `PhienScheduler` chạy mỗi 5 giây gọi `usp_HuyDonQuaHan(48)`. Trong khoảng trễ tối đa 5 giây sau mốc 48h (hoặc khi scheduler lỗi/chậm), người mua vẫn có thể gọi `usp_ThanhToanDon` thành công vì thủ tục chỉ kiểm tra `TrangThai = 'CHO_THANH_TOAN'`.
- **File & dòng gây lỗi:** `database.sql:253-267`.
- **Cách sửa:** Truyền thêm `@gioTimeout` vào `usp_ThanhToanDon` và kiểm tra `DATEADD(HOUR, @gioTimeout, h.TaoLuc) > SYSDATETIME()`.

---

## 4. Tóm tắt kết quả 6 nhóm kịch bản kiểm thử

| # | Nhóm kiểm thử | Kết quả | Bằng chứng chính |
|---|---|---|---|
| 1 | Đăng ký, đăng nhập, phân quyền, gõ thẳng URL admin | **Đạt một phần (phát hiện `BUG-01`, `BUG-03`, `BUG-04`, `BUG-07`, `BUG-08`)** | Khách chưa đăng nhập bị `302 -> /login`; `USER` gõ `/admin*` bị `403`; trùng username/email/pw ngắn bị chặn; POST sai quyền/thiếu CSRF bị `500`; `TEST_người1` bị hỏng thành `TEST_ngư?i1`. |
| 2 | Vật phẩm, duyệt, tạo phiên | **Đạt một phần (phát hiện `BUG-02`, `BUG-05`, `BUG-06`, `BUG-09`, `BUG-12`)** | Tạo phiên cho `CHO_DUYET`, `DANG_DAU_GIA`, `giaKD <= 0`, `giaKD` thập phân, `ketThuc < batDau`, `ketThuc` quá khứ đều bị chặn. Nhưng sửa `SAN_SANG` không reset duyệt, link `CHO_DUYET` lỗi 404, chấp nhận `javascript:alert(1)` và `BatDau` năm 2020. |
| 3 | Đặt giá (sai, trước mở, sau đóng, chưa cọc, bước giá) | **Đạt** (ghi nhận `BUG-11`) | Chặn trước giờ mở (`#9`), sau giờ đóng (`#7`), chưa đăng ký, `pt=FAKE`, `=`/`<` giá hiện tại, âm, thập phân, chữ. Cho phép `+1 ₫` (`1.000.001 ₫`) và self-outbid (`1.100.000 ₫`). |
| 4 | Đặt giá đồng thời (2 request cùng lúc `1.500.000 ₫`) | **Đạt** | `TEST_buyer2` thành công (`MaLuot=11`, `17:13:17.198`), `TEST_buyer1` bị từ chối `"Giá đặt phải cao hơn giá hiện tại"`. SQL chỉ có đúng 1 bản ghi `1.500.000 ₫` nhờ `UPDLOCK, HOLDLOCK`. |
| 5 | Kết thúc phiên (`#7` có người thắng, `#8` không ai đặt, `#9` hủy) | **Đạt** | `#7`: `DA_KET_THUC`, `MaNguoiThang=4 (TEST_buyer1)`, `GiaChot=1600000`, `DonHang #3`, `VatPham #7 = DA_BAN`, hoàn cọc `TEST_buyer2`, giữ cọc `TEST_buyer1`. `#8`: `DA_KET_THUC`, `MaNguoiThang=NULL`, không tạo `DonHang`, `VatPham #8 = SAN_SANG`, hoàn cọc `TEST_buyer1`. `#9`: `DA_HUY`, không `KetQua`, `VatPham #9 = SAN_SANG`, hoàn cọc `TEST_buyer1`. |
| 6 | Thanh toán đồng thời, giao hàng, nhận hàng, đánh giá | **Đạt** | Non-winner bị chặn thanh toán/nhận hàng/đánh giá. 2 request thanh toán đồng thời + 1 request tuần tự chỉ tạo **1** bản ghi `ThanhToan` (`MaTT=13`, `1.500.000 ₫`, đã trừ cọc `100.000 ₫`). Giao trước đóng gói, giao rỗng, đánh giá `0`/`6` sao, đánh giá trước `HOAN_TAT`, đánh giá lần 2 đều bị chặn. `CSKH` thấy `TEST_San pham dep` tại `/admin/danh-gia`. |

---

## 5. Log server & Console trình duyệt

- **Log server (Spring Boot `task-120`):**
  - Khởi động thành công trên cổng `8080` trong `13.801s`. Không có lỗi scheduler, không có deadlock SQL.
  - Có **3 dòng `ERROR`** (đều từ `BUG-01`):
    - `2026-12-26T17:11:48.594+07:00 ERROR GlobalAdvice : Lỗi xử lý tại /error/403: Request method 'POST' is not supported`
    - `2026-12-26T17:13:16.921+07:00 ERROR GlobalAdvice : Lỗi xử lý tại /error/403: Request method 'POST' is not supported`
    - `2026-12-26T17:13:16.954+07:00 ERROR GlobalAdvice : Lỗi xử lý tại /error/403: Request method 'POST' is not supported`
- **Console trình duyệt:** Chưa đọc được trực tiếp do Chrome remote debugging chưa bật (chi tiết ở Mục 6).

---

## 6. Các mục chưa kiểm thử được và lý do

1. **Kiểm tra UI tương tác & console trình duyệt qua Antigravity browser:** Bị chặn do Chrome chưa bật remote debugging (`DevToolsActivePort` không tồn tại tại `C:\Users\hieum\AppData\Local\Google\Chrome\User Data\DevToolsActivePort`). Có thể kiểm thử lại sau khi người dùng bật `chrome://inspect/#remote-debugging`.
2. **Kiểm tra số dư âm / ví điện tử:** `Đề bài.docx` và hệ thống không có mô hình ví hay số dư tài khoản; thanh toán được mô phỏng trực tiếp sang `THANH_CONG`.
3. **Kiểm tra sai bước giá:** `Đề bài.docx` không quy định bước giá tối thiểu, chỉ yêu cầu `SoTien > GiaHT`. Hệ thống đang chấp nhận tăng tối thiểu `+1 ₫` (đã xác nhận `1.000.001 ₫`).
4. **Kiểm tra tự đấu giá sản phẩm của người bán:** `Đề bài.docx` không có vai trò người bán (vật phẩm do Quản trị viên đăng); tài khoản nhân viên bị chặn `POST /phien/{id}/dat-gia` (tuy nhiên bị lỗi `BUG-01` trả 500 thay vì 403).
5. **Kiểm tra xóa vật phẩm đã có người đặt giá:** Hệ thống không có chức năng xóa vật phẩm hoặc xóa phiên (chỉ có chức năng hủy phiên).
6. **Kiểm tra tự động hủy đơn quá hạn 48 giờ trên luồng thực tế:** Không thay đổi `app.order-payment-timeout-hours` và không chỉnh sửa `TaoLuc` trực tiếp trong DB để giữ nguyên cấu hình và dữ liệu.

---

## 7. Thông tin truy cập & tài khoản thử nghiệm

- **URL:** `http://localhost:8080`
- **Trang đăng nhập:** `http://localhost:8080/login`

| Vai trò | Tên đăng nhập | Mật khẩu | Ghi chú |
|---|---|---|---|
| Khách hàng (thử, thắng phiên `#7`, đơn `#3`) | `TEST_buyer1` | `Test@1234` | Tài khoản mới tạo (`TEST_`) |
| Khách hàng (thử, thua phiên `#7`, đã hoàn cọc) | `TEST_buyer2` | `Test@1234` | Tài khoản mới tạo (`TEST_`) |
| Khách hàng (demo có sẵn) | `an` / `minh` / `hoa` | `123456` | Không sửa trong lúc test |
| Quản trị viên (`QUAN_TRI`) | `admin` | `123456` | Demo có sẵn |
| Người duyệt vật phẩm (`DUYET`) | `duyet` | `123456` | Demo có sẵn |
| Người giám định (`GIAM_DINH`) | `giamdinh` | `123456` | Demo có sẵn |
| Nhân viên đóng gói (`DONG_GOI`) | `donggoi` | `123456` | Demo có sẵn |
| Nhân viên vận chuyển (`VAN_CHUYEN`) | `vanchuyen` | `123456` | Demo có sẵn |
| CSKH (`CSKH`) | `cskh` | `123456` | Demo có sẵn |
| Nhân viên thử (đã đổi `DUYET` → `DONG_GOI`) | `TEST_staff1` | `Test@1234` | Dùng kiểm chứng `BUG-04` |
