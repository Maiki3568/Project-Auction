<<<<<<< HEAD
# Đấu giá đồ cổ trực tuyến (Java 21 + Spring Boot 4.1.4 + SQL Server)

Ứng dụng web đấu giá đồ cổ trực tuyến dùng **Spring Boot 4.1.4**, **Thymeleaf**, **Spring Security**, **Spring Data JPA** (đọc dữ liệu), **JdbcTemplate** (gọi thủ tục SQL Server `usp_...`), **Bootstrap 5** và **Microsoft SQL Server**.

---

## 1. Cài đặt & chạy nhanh chỉ bằng 1 câu lệnh (Windows)

Mở **PowerShell bằng quyền Run as Administrator**, `cd` vào thư mục dự án rồi chạy **đúng 1 câu lệnh**:

```powershell
powershell -ExecutionPolicy Bypass -File .\setup.ps1
```

Script `setup.ps1` sẽ tự động làm hết các bước:
1. Kiểm tra **JDK 21** (chưa có sẽ tự cài *Eclipse Temurin JDK 21* qua `winget` và đặt `JAVA_HOME`).
2. Kiểm tra **SQL Server** (tự dò `MSSQLSERVER` hoặc `SQLEXPRESS`, bật **Mixed Mode** + **TCP/IP cổng `1433`**, xóa *TCP Dynamic Ports* và restart dịch vụ).
3. Chạy `database.sql` (UTF-8) để tạo/reset CSDL `DauGiaDoCo` và kiểm tra tài khoản `daugia / DauGia@123`.
4. Chạy web qua `mvnw.cmd spring-boot:run`. Sau khi thấy dòng `Started DauGiaApp`, mở **http://localhost:8080** (dừng bằng `Ctrl+C`).

### Các lệnh nhanh cho những lần sau

| Mục đích | Lệnh |
|---|---|
| Chỉ cài đặt/kiểm tra môi trường & nạp DB (chưa chạy web) | `powershell -ExecutionPolicy Bypass -File .\setup.ps1 -NoRun` |
| Reset lại dữ liệu demo sạch về ban đầu (tắt web trước) | `powershell -ExecutionPolicy Bypass -File .\setup.ps1 -ResetDb` |
| Chạy web (lần sau không cần quyền Admin) | `.\mvnw.cmd spring-boot:run` |
| Chạy bộ kiểm thử JUnit T1–T12 trên SQL Server thật | `.\mvnw.cmd test` |

> **macOS / Linux / Docker:** Khởi động SQL Server bằng Docker với múi giờ Việt Nam để giờ phiên không lệch:
> ```bash
> docker run -e "ACCEPT_EULA=Y" -e "MSSQL_SA_PASSWORD=YourStrong@Password" -e "TZ=Asia/Ho_Chi_Minh" -p 1433:1433 -d mcr.microsoft.com/mssql/server:2022-latest
> ```
> Nạp `database.sql` bằng Azure Data Studio / SSMS / `sqlcmd`, rồi chạy `./mvnw spring-boot:run`.

---

## 2. Cấu hình kết nối (`application.properties`)

```properties
server.port=8080
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=DauGiaDoCo;encrypt=true;trustServerCertificate=true
spring.datasource.username=daugia
spring.datasource.password=DauGia@123
spring.jpa.hibernate.ddl-auto=none
```

---

## 3. Tài khoản và dữ liệu demo (mật khẩu tất cả: `123456`)

| Tài khoản | Vai trò | Màn hình chính sau đăng nhập |
|---|---|---|
| `admin` | Quản trị viên (`QUAN_TRI`) | `/admin/phien`, `/admin/danh-muc`, `/admin/vat-pham`, `/admin/nhan-vien` |
| `duyet` | Người duyệt vật phẩm (`DUYET`) | `/admin/vat-pham` |
| `giamdinh` | Người giám định (`GIAM_DINH`) | `/admin/vat-pham` |
| `donggoi` | Nhân viên đóng gói (`DONG_GOI`) | `/admin/don-hang` |
| `vanchuyen` | Nhân viên vận chuyển (`VAN_CHUYEN`) | `/admin/don-hang` |
| `cskh` | Chăm sóc khách hàng (`CSKH`) | `/admin/don-hang` (chỉ xem), `/admin/danh-gia` |
| `an`, `minh`, `hoa` | Người dùng (`USER`) | `/`, `/toi/dang-ky`, `/toi/don-hang` |

### Dữ liệu vật phẩm có sẵn sau khi nạp `database.sql`

| Vật phẩm | Tình huống có sẵn |
|---|---|
| Bình gốm hoa lam | Chờ duyệt (dùng cho luồng chính 5.1) |
| Tranh sơn mài phố cổ | Đang đấu giá 30 ngày, giá hiện tại `22.000.000 ₫` (`minh`, `hoa` đã cọc & đặt giá) |
| Tủ gỗ gụ | `an` đã mua, đơn `#1` đã hoàn tất, **chưa đánh giá** |
| Đĩa sứ men ngọc | `minh` đã thắng, đơn `#2` đã thanh toán, **chờ đóng gói** |
| Lư hương đồng | Phiên cũ không ai đặt giá, đang `Sẵn sàng đấu giá` |
| Tượng gỗ Di Lặc | Phiên cũ bị huỷ (đã hoàn cọc), đang `Sẵn sàng đấu giá` |

---

## 4. Màn hình & phân quyền URL

| URL | Quyền truy cập | Chức năng |
|---|---|---|
| `/`, `/phien/{id}` | Tất cả | Danh sách phiên, lọc danh mục (gồm cả danh mục con); chi tiết, ảnh, giá hiện tại, đếm ngược, lịch sử giá ẩn danh, tự cập nhật mỗi 3 giây qua `/api/phien/{id}` |
| `/register`, `/login` | Khách | Đăng ký đủ thông tin (chặn trùng tên đăng nhập cả `NhanVien` & `NguoiDung`), đăng nhập chung |
| `/toi/dang-ky` | `USER` | Xem các phiên đã đăng ký và trạng thái tiền cọc |
| `/toi/don-hang` | `USER` | Chỉ đơn của mình: thanh toán phần còn lại, xác nhận đã nhận hàng, đánh giá 1 lần (1–5 sao) |
| `/admin/danh-muc` | `QUAN_TRI` | Thêm/sửa danh mục cây cha–con, tự chặn vòng lặp |
| `/admin/vat-pham` | `QUAN_TRI`, `GIAM_DINH`, `DUYET` | `QUAN_TRI`: thêm/sửa + đường dẫn ảnh (khoá khi đang đấu giá/đã bán). `GIAM_DINH`: sửa niên đại, tình trạng khi chờ duyệt. `DUYET`: duyệt |
| `/admin/phien` | `QUAN_TRI` | Tạo phiên (chỉ chọn vật phẩm `Sẵn sàng đấu giá`), huỷ phiên |
| `/admin/don-hang` | `DONG_GOI`, `VAN_CHUYEN`, `CSKH` | `DONG_GOI`: đóng gói. `VAN_CHUYEN`: giao hàng (đơn vị + mã vận đơn). `CSKH`: chỉ xem |
| `/admin/danh-gia` | `CSKH` | Xem danh sách đánh giá khách hàng |
| `/admin/nhan-vien` | `QUAN_TRI` | Thêm/sửa nhân viên (1 chức vụ) |

---

## 5. Hướng dẫn chạy nghiệp vụ demo

> **Mẹo dùng nhiều vai cùng lúc:** Mở 3 hồ sơ trình duyệt hoặc cửa sổ ẩn danh: **A** cho `lan`, **B** cho `minh`, **C** cho nhân viên (đăng xuất rồi đăng nhập lại khi đổi vai).

### 5.1. Luồng chính (từ duyệt vật phẩm → đấu giá → thanh toán → giao nhận → đánh giá)

| # | Ai | Thao tác | Kết quả mong đợi |
|---|---|---|---|
| 1 | `duyet` | Vào `/admin/vat-pham` → bấm **Duyệt** ở *Bình gốm hoa lam* | Chuyển sang `Sẵn sàng đấu giá` |
| 2 | `admin` | Vào `/admin/phien` → tạo phiên cho *Bình gốm hoa lam*, giá `10000000`, bắt đầu sau 3 phút, kết thúc sau 10 phút *(khi demo nhanh có thể chỉnh +2 phút / +5 phút)* | Phiên `Chưa diễn ra`; vật phẩm chuyển `Đang đấu giá` |
| 3 | A | Vào `/register` → tạo tài khoản `lan` (mật khẩu `123456`, email `lan@demo.vn`, đủ họ tên/SĐT/địa chỉ) → đăng nhập | Đăng ký & đăng nhập thành công |
| 4 | `lan` | Trang chủ `/` → lọc danh mục **Gốm sứ** → mở *Bình gốm hoa lam* | Hiển thị bình gốm (dù thuộc danh mục con *Bình gốm*) |
| 5 | `lan` | Chọn phương thức thanh toán → bấm **Đăng ký & Nộp cọc** | Cọc `1.000.000 ₫` (`Đã thanh toán`); khi phiên `Chưa diễn ra` ô đặt giá bị khoá |
| 6 | `minh` | Đăng nhập ở B → mở cùng phiên → **Đăng ký & Nộp cọc** | Cọc `1.000.000 ₫` (`Đã thanh toán`) |
| 7 | `lan` | Đợi đến giờ bắt đầu (trang tự cập nhật mỗi 3 giây sang `Đang diễn ra`), đặt `11000000` | Giá hiện tại `11.000.000 ₫`, lịch sử hiện `Người tham gia #... (Bạn)` |
| 8 | `minh` | Đặt `12000000` | Máy A tự cập nhật giá `12.000.000 ₫` trong ~3 giây |
| 9 | `lan` | Thử đặt `11500000` | **Bị từ chối** (`Giá đặt phải cao hơn giá hiện tại`) |
| 10 | `lan` | Đặt `13000000` | Thành công, giá hiện tại `13.000.000 ₫` |
| 11 | (hết giờ) | Đợi hết giờ (scheduler 5 giây tự chạy `usp_CapNhatPhien`) | Phiên `Đã kết thúc`; `lan` thắng `13.000.000 ₫`; vào `/toi/dang-ky` của `minh` thấy `Đã hoàn cọc` |
| 12 | `lan` | Vào `/toi/don-hang` → bấm **Thanh toán** | Tổng `13.000.000 ₫`, trừ cọc `1.000.000 ₫`, trả **`12.000.000 ₫`** → `Đã thanh toán` |
| 13 | `donggoi` | Vào `/admin/don-hang` → bấm **Xác nhận đóng gói** | `Đã đóng gói` |
| 14 | `vanchuyen` | Vào `/admin/don-hang` → nhập `GHN`, `GHN123456` → **Giao hàng** | `Đang giao` |
| 15 | `lan` | Vào `/toi/don-hang` → bấm **Xác nhận đã nhận hàng** | `Hoàn tất` |
| 16 | `lan` | Chọn `5 sao`, nhập nhận xét → **Gửi đánh giá** | Hiện `Đã đánh giá: 5 / 5 sao`, form biến mất (không đánh giá lần 2 được) |

### 5.2. Huỷ phiên
`admin` tạo phiên cho *Lư hương đồng* (thời gian tương lai) → `lan` và `minh` đăng ký cọc → `admin` bấm **Huỷ phiên** ở `/admin/phien`.
- Kết quả: phiên `Đã huỷ`, cọc của `lan` & `minh` đều `Đã hoàn cọc` trên `/toi/dang-ky`, không sinh đơn hàng, vật phẩm quay lại `Sẵn sàng đấu giá`.

### 5.3. Phiên không ai đặt giá
`admin` tạo phiên cho *Tượng gỗ Di Lặc* (bắt đầu ngay, kết thúc sau 1–2 phút), **không ai đặt giá**.
- Kết quả: sau giờ kết thúc (~5 giây), phiên `Đã kết thúc`, kết quả `Không có người đặt giá`, không sinh đơn hàng, vật phẩm quay lại `Sẵn sàng đấu giá`.

### 5.4. Quản lý & CSKH
- `admin`: vào `/admin/danh-muc` thêm `Tranh lụa` (cha: `Tranh cổ`); thử sửa `Gốm sứ` chọn cha là `Bình gốm` sẽ bị chặn vòng lặp.
- `admin`: vào `/admin/vat-pham` thêm vật phẩm kèm 2 đường dẫn ảnh (mỗi dòng 1 đường dẫn, ví dụ `/img/vp2.svg` và `/img/vp1.svg`).
- `giamdinh`: cập nhật **Niên đại**, **Tình trạng** khi vật phẩm đang `Chờ duyệt`. Sau đó `duyet` bấm **Duyệt**.
- `admin`: vào `/admin/nhan-vien` thêm nhân viên mới (mỗi nhân viên 1 chức vụ).
- `donggoi` → `vanchuyen` → `minh`: hoàn tất đơn `#2` (*Đĩa sứ men ngọc*) có sẵn.
- `an`: vào `/toi/don-hang` đánh giá đơn `#1` (*Tủ gỗ gụ*) có sẵn.
- `cskh`: xem `/admin/don-hang` (chỉ xem, không có nút đóng gói/giao) và `/admin/danh-gia`.

---

## 6. Hướng dẫn chi tiết Đặt cọc & Thanh toán (mô phỏng)

Toàn bộ luồng tiền tệ đều là **thanh toán mô phỏng** (luôn ghi nhận `THANH_CONG` khi hợp lệ) và xử lý hoàn toàn qua **Stored Procedure trong SQL Server** (Java không tự `UPDATE` trạng thái tiền hay đơn hàng):

### 6.1. Hai loại giao dịch trong bảng `ThanhToan`
- **Thanh toán tiền cọc** (`MaDK` khác NULL, `MaDH` = NULL): thực hiện khi đăng ký tham gia phiên trên trang `/phien/{id}`.
- **Thanh toán đơn hàng** (`MaDH` khác NULL, `MaDK` = NULL): thực hiện khi người thắng thanh toán phần còn lại trên trang `/toi/don-hang`.

### 6.2. Công thức & 3 phương thức hỗ trợ
- **Tiền cọc bắt buộc:** 10% giá khởi điểm, làm tròn lên (`CEILING(GiaKD * 0.1)`). Ví dụ giá khởi điểm `10.000.000 ₫` → cọc `1.000.000 ₫`.
- **Tiền còn lại người thắng phải trả:** `TongTien - TienCoc`. Ví dụ thắng `13.000.000 ₫`, đã cọc `1.000.000 ₫` → trả tiếp `12.000.000 ₫`.
- **Phương thức thanh toán (3 lựa chọn trên form):**
  - `CHUYEN_KHOAN` — Chuyển khoản
  - `THE` — Thẻ ngân hàng
  - `VI_DIEN_TU` — Ví điện tử

### 6.3. Vòng đời tiền cọc & đơn hàng

| Tình huống | Thủ tục gọi | Kết quả trong CSDL |
|---|---|---|
| Người dùng đăng ký phiên & nộp cọc | `usp_DangKy(@nd, @phien, @pt)` | Tạo `DangKy` (`TienCoc = CEILING(GiaKD * 0.1)`) + `ThanhToan` (`THANH_CONG`, `MaDK`) |
| Phiên kết thúc, **có người thắng** | `usp_ChotPhien(@phien)` | Tạo `KetQua` + `DonHang` (`CHO_THANH_TOAN`); người thua được chuyển `ThanhToan.TrangThai = 'DA_HOAN'`; người thắng giữ cọc `THANH_CONG` để trừ vào đơn |
| Phiên kết thúc, **không ai đặt giá** | `usp_ChotPhien(@phien)` | Tạo `KetQua` (`MaNguoiThang = NULL`); **hoàn cọc** (`DA_HOAN`) cho tất cả người đã đăng ký; vật phẩm về `SAN_SANG` |
| Quản trị **huỷ phiên** | `usp_HuyPhien(@phien)` | Phiên → `DA_HUY`; **hoàn cọc** (`DA_HOAN`) cho tất cả người đã đăng ký; không tạo `KetQua`/`DonHang`; vật phẩm về `SAN_SANG` |
| Người thắng **thanh toán đơn** | `usp_ThanhToanDon(@nd, @dh, @pt)` | Tạo `ThanhToan` (`SoTien = TongTien - TienCoc`, `THANH_CONG`, `MaDH`); đơn → `DA_THANH_TOAN` |

> Xem trạng thái cọc tại `/toi/dang-ky`; xem số tiền Tổng / Đã cọc / Còn phải trả và thực hiện thanh toán tại `/toi/don-hang`.

---

## 7. Kiểm thử ràng buộc (JUnit & SSMS)

### 7.1. Chạy tự động bằng JUnit trên SQL Server thật
```powershell
.\mvnw.cmd test
```
Lớp `ConstraintsIntegrationTest` tự động reset `database.sql`, kiểm tra mật khẩu BCrypt của tài khoản demo và chạy toàn bộ **T1–T12** (kể cả T12 đồng thời 2 kết nối/transaction khóa bản ghi).

### 7.2. Chạy tay trực tiếp trên SSMS
Chạy lại `database.sql`, `USE DauGiaDoCo;`, rồi **chạy từng lệnh theo đúng thứ tự**:

| Mã | Lệnh | Mong đợi |
|---|---|---|
| T1 | `EXEC usp_DatGia 2,1,22000000;` | Lỗi: giá phải cao hơn |
| T2 | `EXEC usp_DatGia 1,2,99000000;` | Lỗi: phiên không đang diễn ra |
| T3 | `EXEC usp_DangKy 2,1,'THE';` | Lỗi: đã đăng ký |
| T4 | `EXEC usp_DangKy 1,1,'THE';` | Thành công |

T5–T7: chạy khối sau với `@vp` lần lượt là `1` (chưa duyệt), `3` (đã bán), `2` (đang đấu giá). Cả ba phải báo lỗi.

```sql
DECLARE @vp INT = 1;
DECLARE @a DATETIME2(0) = SYSDATETIME(), @b DATETIME2(0) = DATEADD(HOUR,1,SYSDATETIME());
EXEC usp_TaoPhien @vp, 1000000, @a, @b;
```

**T9** – không ai đặt giá:
```sql
SELECT * FROM KetQua WHERE MaPhien = 4;   -- người thắng NULL
SELECT * FROM DonHang WHERE MaKQ = 3;     -- rỗng
```

**T10** – cả hai lệnh phải lỗi khoá ngoại:
```sql
UPDATE DonHang SET MaNguoiMua = 3 WHERE MaDH = 1;
INSERT INTO DanhGia (MaDH, MaNguoiDG, SoSao) VALUES (1, 2, 5);
```

**T11** – đánh giá:
```sql
INSERT INTO DanhGia (MaDH, MaNguoiDG, SoSao) VALUES (2, 2, 5);  -- lỗi: chưa hoàn tất
INSERT INTO DanhGia (MaDH, MaNguoiDG, SoSao) VALUES (1, 1, 5);  -- thành công
INSERT INTO DanhGia (MaDH, MaNguoiDG, SoSao) VALUES (1, 1, 4);  -- lỗi: trùng
```

**T12** – hai người đặt cùng giá một lúc (mở 2 cửa sổ query):
```sql
-- Cửa sổ 1
BEGIN TRAN; EXEC usp_DatGia 2,1,23000000;
-- Cửa sổ 2 (sẽ đứng chờ)
EXEC usp_DatGia 3,1,23000000;
-- Quay lại cửa sổ 1
COMMIT;   -- cửa sổ 2 báo lỗi giá không cao hơn
```

**T8 (chạy sau cùng)** – huỷ phiên:
```sql
EXEC usp_HuyPhien 1;
SELECT TrangThai FROM VatPham WHERE MaVP = 2;                 -- SAN_SANG
SELECT * FROM KetQua WHERE MaPhien = 1;                       -- rỗng
SELECT t.TrangThai FROM ThanhToan t JOIN DangKy d ON d.MaDK = t.MaDK
 WHERE d.MaPhien = 1;                                         -- đều DA_HOAN
```

---

## 8. Lỗi thường gặp

| Lỗi | Cách xử lý |
|---|---|
| `SQL Server can bat Mixed Mode va TCP/IP cong 1433` | Mở PowerShell bằng **Run as Administrator** và chạy lại `powershell -ExecutionPolicy Bypass -File .\setup.ps1` |
| `Login failed for user 'daugia'` | Chưa bật Mixed Mode hoặc chưa khởi động lại dịch vụ SQL Server |
| `Connection refused ... 1433` | Chưa bật TCP/IP hoặc cổng không phải `1433` |
| Tiếng Việt bị lỗi font | Luôn nạp `database.sql` bằng UTF-8 (`-f 65001` trong `sqlcmd` — `setup.ps1` đã đặt sẵn) |
| `Port 8080 was already in use` | Tắt tiến trình đang giữ cổng 8080 hoặc đổi `server.port` trong `application.properties` |
| Không xoá được CSDL khi reset | Tắt web (`Ctrl+C`) và đóng các cửa sổ query khác trong SSMS |
| `JAVA_HOME` không đúng | Chạy lại `.\setup.ps1` để tự dò/cài JDK 21 |

---

## 9. Giả định bổ sung ngoài đề
- Cọc 10% giá khởi điểm; hoàn cọc cho người không thắng; cọc người thắng trừ vào đơn.
- Phải nộp cọc mới được đặt giá; được đăng ký đến trước khi phiên kết thúc.
- Thanh toán mô phỏng, luôn thành công.
- Thêm thuộc tính mật khẩu (BCrypt) cho Người dùng, Nhân viên.
- Vật phẩm trở lại `SAN_SANG` khi phiên bị huỷ hoặc không ai đặt giá.
- Trạng thái đơn hàng gồm 5 bước; người mua xác nhận đã nhận hàng.
- Quản trị viên tạo/huỷ phiên.
- **Chưa xử lý:** người thắng không thanh toán (đề không quy định); đơn giữ `CHO_THANH_TOAN`.
=======
# Project-Auction
pj4
>>>>>>> 3182d4dea34c0eba09bdde95f54cecf848e36ef3
