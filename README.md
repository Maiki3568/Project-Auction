# Auctique — Hệ Thống Đấu Giá Đồ Cổ Trực Tuyến

Ứng dụng web đấu giá đồ cổ trực tuyến theo kiến trúc nguyên khối (**Monolithic SSR**): **Spring Boot 4.1.4**, **Thymeleaf**, **Spring Security 7.1.4**, **Spring Data JPA**, **JdbcTemplate** (gọi Stored Procedure SQL Server `usp_*`), **Bootstrap 5.3.3** và **Microsoft SQL Server**.

> **Lưu ý kiến trúc:** Backend và Frontend (Thymeleaf HTML/CSS/JS) chạy **chung một tiến trình** tại cổng `8080`. Dự án **không có** Frontend dev server riêng (như React/Vite/Node.js) và **không có** Swagger/OpenAPI.

---

## Mục lục

1. [Tổng quan dự án](#1-tổng-quan-dự-án)
2. [Công nghệ sử dụng](#2-công-nghệ-sử-dụng)
3. [Cấu trúc thư mục](#3-cấu-trúc-thư-mục)
4. [Yêu cầu môi trường](#4-yêu-cầu-môi-trường)
5. [Hướng dẫn cài đặt & chạy dự án (Windows PowerShell)](#5-hướng-dẫn-cài-đặt--chạy-dự-án-windows-powershell)
6. [Biến môi trường & cấu hình](#6-biến-môi-trường--cấu-hình)
7. [Tài khoản mẫu & dữ liệu seed](#7-tài-khoản-mẫu--dữ-liệu-seed)
8. [Danh sách API & Endpoints](#8-danh-sách-api--endpoints)
9. [Các lệnh hữu ích khác](#9-các-lệnh-hữu-ích-khác)
10. [Xử lý lỗi thường gặp](#10-xử-lý-lỗi-thường-gặp)
11. [Tài khoản demo và dữ liệu test](#11-tài-khoản-demo-và-dữ-liệu-test)
12. [Kịch bản demo từng bước (10 luồng)](#12-kịch-bản-demo-từng-bước-10-luồng)

---

## 1. Tổng quan dự án

### Mục đích hệ thống
Hệ thống **Auctique (`DauGiaDoCo`)** mô phỏng trọn vẹn vòng đời đấu giá đồ cổ trực tuyến:
1. Quản trị viên thêm danh mục cây cha–con và nhập thông tin, hình ảnh vật phẩm đồ cổ.
2. Người giám định cập nhật niên đại, tình trạng bảo quản khi vật phẩm đang chờ duyệt.
3. Người duyệt kiểm duyệt vật phẩm (`CHO_DUYET` → `SAN_SANG`).
4. Quản trị viên tạo phiên đấu giá (tối đa 1 phiên chưa kết thúc cho mỗi vật phẩm; vật phẩm đã bán không thể đấu giá lại).
5. Người dùng đăng ký tham gia, nộp **tiền cọc 10% giá khởi điểm** (`CEILING(GiaKD * 0.1)`, thanh toán mô phỏng) và đặt giá ẩn danh cạnh tranh theo thời gian thực (tự cập nhật mỗi 3 giây qua `/api/phien/{id}`).
6. Hết giờ, `PhienScheduler` (chu kỳ 5 giây) gọi `usp_CapNhatPhien` → `usp_ChotPhien`: tạo `KetQua` (cùng giá ưu tiên lượt sớm hơn rồi `MaLuot` nhỏ hơn), sinh `DonHang` cho người thắng và tự động hoàn cọc (`DA_HOAN`) cho người thua (hoặc hoàn toàn bộ nếu không ai đặt giá / huỷ phiên). Nếu người thắng không thanh toán quá **`app.order-payment-timeout-hours`** giờ (mặc định `48`), `usp_HuyDonQuaHan` tự động huỷ đơn (`DA_HUY`), **không hoàn cọc**, đưa vật phẩm về `SAN_SANG` và loại trừ khỏi doanh thu.
7. Người thắng thanh toán phần còn lại (`TongTien - TienCoc`) → Đóng gói → Giao hàng (kèm đơn vị vận chuyển & mã vận đơn) → Xác nhận đã nhận hàng → Đánh giá **1 lần** (1–5 sao).

### Vai trò người dùng & tính năng theo từng vai trò

| Vai trò (Role) | Mã quyền trong DB / Security | Tính năng chính |
|---|---|---|
| **Khách vãng lai** | Chưa đăng nhập | Xem trang chủ (`/`), tìm/lọc phiên đấu giá (`/phien`, báo lỗi và bỏ chọn nếu `?dm=` không tồn tại), xem bộ sưu tập vật phẩm đã duyệt (`/vat-pham`, ẩn vật phẩm `CHO_DUYET` và ẩn tên nhân viên duyệt, trả HTTP `404` khi mở trực tiếp), xem chi tiết phiên & lịch sử giá ẩn danh (`/phien/{id}`), đăng ký tài khoản (`/register`), đăng nhập (`/login`). |
| **Người dùng** | `USER` | Mọi quyền khách + đăng ký & nộp cọc 10% (`/phien/{id}/dang-ky`), đặt giá số nguyên VND hợp lệ (`/phien/{id}/dat-gia`), xem phiên đã đăng ký & trạng thái cọc (`/toi/dang-ky`), xem lịch sử giao dịch cọc/đơn hàng (`/toi/thanh-toan`), quản lý đơn thắng (thanh toán phần còn lại, xác nhận nhận hàng, đánh giá 1 lần tại `/toi/don-hang`), cập nhật hồ sơ & đổi mật khẩu (`/toi/ho-so`). |
| **Quản trị viên** | `QUAN_TRI` | Bảng điều khiển tổng quan có KPI doanh thu (`/admin`, loại đơn `DA_HUY`), quản lý danh mục cây cha–con chống vòng lặp (`/admin/danh-muc`), thêm/sửa vật phẩm + tải nhiều ảnh có kiểm tra magic bytes & tự dọn file mồ côi khi lỗi DB lưu tại `media/vat-pham/` (`/admin/vat-pham`, khoá sửa khi đang đấu giá hoặc đã bán), tạo/huỷ phiên đấu giá (`/admin/phien`), quản lý nhân viên & bảo vệ không cho hạ quyền `QUAN_TRI` cuối cùng (`/admin/nhan-vien`), xem danh sách khách hàng (`/admin/nguoi-dung`), đổi mật khẩu (`/toi/ho-so`). |
| **Người giám định** | `GIAM_DINH` | Xem bảng điều khiển (`/admin`, không có KPI doanh thu), cập nhật niên đại & tình trạng bảo quản cho vật phẩm đang `CHO_DUYET` (`/admin/vat-pham`), đổi mật khẩu (`/toi/ho-so`). |
| **Người duyệt vật phẩm** | `DUYET` | Xem bảng điều khiển (`/admin`, không có KPI doanh thu), duyệt vật phẩm từ `CHO_DUYET` sang `SAN_SANG` (`/admin/vat-pham/{id}/duyet`), đổi mật khẩu (`/toi/ho-so`). |
| **Nhân viên đóng gói** | `DONG_GOI` | Xem bảng điều khiển (`/admin`, không có KPI doanh thu), xem đơn hàng và xác nhận đóng gói đơn `DA_THANH_TOAN` → `DA_DONG_GOI` (`/admin/don-hang`), đổi mật khẩu (`/toi/ho-so`). |
| **Nhân viên vận chuyển** | `VAN_CHUYEN` | Xem bảng điều khiển (`/admin`, không có KPI doanh thu), xem đơn hàng và nhập đơn vị vận chuyển + mã vận đơn chuyển `DA_DONG_GOI` → `DANG_GIAO` (`/admin/don-hang`), đổi mật khẩu (`/toi/ho-so`). |
| **Chăm sóc khách hàng** | `CSKH` | Xem bảng điều khiển (`/admin`, không có KPI doanh thu), theo dõi đơn hàng ở chế độ chỉ đọc (`/admin/don-hang`), xem danh sách khách hàng (`/admin/nguoi-dung`), xem đánh giá khách hàng (`/admin/danh-gia`), đổi mật khẩu (`/toi/ho-so`). |

> **Lưu ý thanh toán mô phỏng:** Mọi giao dịch tiền cọc và thanh toán đơn hàng hiện xử lý mô phỏng (luôn ghi nhận `THANH_CONG` khi hợp lệ) thông qua Stored Procedure SQL Server (`usp_DangKy`, `usp_ThanhToanDon`, `usp_ChotPhien`, `usp_HuyPhien`). 3 phương thức được hỗ trợ: `CHUYEN_KHOAN`, `THE`, `VI_DIEN_TU`.

---

## 2. Công nghệ sử dụng

Tất cả phiên bản dưới đây đọc trực tiếp từ `pom.xml`, `.mvn/wrapper/maven-wrapper.properties`, `src/main/resources/templates/fragments/layout.html` và output `.\mvnw.cmd dependency:list`.

### Backend
| Công nghệ / Thư viện | Phiên bản | Vai trò |
|---|---|---|
| Java (JDK) | `21` | Ngôn ngữ & nền tảng chạy ứng dụng |
| Spring Boot | `4.1.4` | Framework chính (`spring-boot-starter-parent`) |
| Spring WebMVC | `7.0.12` | Controller MVC & REST JSON API |
| Spring Security | `7.1.4` | Xác thực Session/Form Login (BCrypt), CSRF, phân quyền URL & `SavedRequest` |
| Spring Data JPA | `4.1.4` | Đọc dữ liệu thực thể qua Repository |
| Hibernate ORM | `7.4.18.Final` | ORM mapping (`ddl-auto=none`) |
| Spring JDBC / HikariCP | `7.0.2` | `JdbcTemplate` gọi Stored Procedure `usp_*`, Connection Pool |
| Hibernate Validator | `9.1.6.Final` | Bean Validation (`@NotBlank`, `@Digits`, `@DecimalMin`, `@Email`, `@Size`...) |
| Jackson (`tools.jackson.core`) | `3.1.9` | Tuần tự hoá JSON cho `/api/phien/{id}` |
| Apache Tomcat (embedded) | `11.0.30` | Servlet container nhúng |

### Frontend (Server-Side Rendered)
| Công nghệ / Thư viện | Phiên bản | Vai trò |
|---|---|---|
| Thymeleaf (`thymeleaf-spring6`) | `3.1.7.RELEASE` | Template engine render HTML phía server |
| Bootstrap (CDN) | `5.3.3` | Lưới bố cục, biểu mẫu, cảnh báo, modal responsive |
| Bootstrap Icons (CDN) | `1.11.3` | Bộ biểu tượng giao diện |
| Vanilla JavaScript | ES6+ | Đếm ngược phiên, polling `/api/phien/{id}` mỗi 3s (`phien.js`) |
| Custom CSS | — | Giao diện thương hiệu Auctique (`static/css/app.css`) |

### Database & Công cụ Build / Test
| Công nghệ / Thư viện | Phiên bản | Vai trò |
|---|---|---|
| Microsoft SQL Server | `2019+` *(đã kiểm thử trên `17.0`)* | RDBMS lưu trữ 12 bảng, 12 Stored Procedure (`usp_*`) |
| Microsoft JDBC Driver (`mssql-jdbc`) | `13.4.0.jre11` | Kết nối JDBC tới SQL Server |
| Apache Maven / Wrapper | `3.9.9` / `3.3.2` | Quản lý dependencies, build JAR (`mvnw.cmd`) |
| JUnit Jupiter | `6.0.3` | Bộ kiểm thử ràng buộc CSDL & hồi quy nghiệp vụ (30 tests) |
| Spring Security Test | `7.1.4` | Hỗ trợ MockMvc + CSRF/role trong `BusinessLogicRegressionTest` (scope `test`) |

**Dịch vụ tích hợp bên ngoài:** Dự án không có cổng thanh toán thật, dịch vụ email/SMS, Redis, Elasticsearch hay Swagger/OpenAPI.

---

## 3. Cấu trúc thư mục

```text
auction-system/
├── .mvn/wrapper/maven-wrapper.properties  # Cấu hình Maven Wrapper 3.3.2 (Maven 3.9.9)
├── private/ownership-certificates/        # Thư mục dự trữ chứng nhận sở hữu
├── database.sql                           # Script xuất từ SSMS: tạo DB, 12 bảng, 12 SP & dữ liệu seed (CẢNH BÁO: có DROP DATABASE)
├── pom.xml                                # Cấu hình Maven, dependencies & Java 21
├── setup.ps1                              # Script tự động kiểm tra JDK 21, cấu hình SQL Server, nạp DB & chạy web
├── mvnw / mvnw.cmd                        # Maven Wrapper cho Linux/macOS và Windows
├── Đề bài.docx                            # Tài liệu đặc tả nghiệp vụ gốc
├── README.md                              # Tài liệu hướng dẫn này
└── src/
    ├── main/
    │   ├── java/vn/daugia/
    │   │   ├── DauGiaApp.java             # Entry point (@SpringBootApplication, @EnableScheduling)
    │   │   ├── config/                    # Cấu hình hệ thống & bảo mật
    │   │   │   ├── AuthService.java       # UserDetailsService tra NhanVien rồi NguoiDung
    │   │   │   ├── AuthUser.java          # Principal chứa id, hoTen, role, staff
    │   │   │   ├── Fmt.java               # Định dạng tiền VND, thời gian, nhãn/badge trạng thái
    │   │   │   ├── GlobalAdvice.java      # @ModelAttribute (me, fmt) & xử lý lỗi HTML/JSON
    │   │   │   ├── MediaConfig.java       # Phục vụ ảnh upload tại /media/** từ app.media-dir
    │   │   │   ├── PhienScheduler.java    # Job 5 giây gọi usp_CapNhatPhien
    │   │   │   └── SecurityConfig.java    # Phân quyền URL, BCrypt, Form Login, SavedRequest check
    │   │   ├── controller/                # Web MVC & REST Controllers
    │   │   │   ├── AdminDashboardController.java  # GET /admin, /admin/nguoi-dung
    │   │   │   ├── AdminDanhGiaController.java    # GET /admin/danh-gia
    │   │   │   ├── AdminDanhMucController.java    # GET/POST /admin/danh-muc/**
    │   │   │   ├── AdminDonHangController.java    # GET/POST /admin/don-hang/**
    │   │   │   ├── AdminNhanVienController.java   # GET/POST /admin/nhan-vien/**
    │   │   │   ├── AdminPhienController.java      # GET/POST /admin/phien/**
    │   │   │   ├── AdminVatPhamController.java    # GET/POST /admin/vat-pham/** (gồm upload ảnh)
    │   │   │   ├── AuthController.java            # GET /login, GET/POST /register
    │   │   │   ├── ErrorPageController.java       # GET /error/403
    │   │   │   ├── HomeController.java            # /, /phien, /vat-pham, đặt cọc & đặt giá
    │   │   │   ├── PhienApiController.java        # GET /api/phien/{id} (JSON polling)
    │   │   │   └── ToiController.java             # /toi/** (hồ sơ, đổi MK, cọc, đơn hàng, thanh toán)
    │   │   ├── dto/                       # Form validation DTOs & API Record
    │   │   │   ├── DanhGiaForm.java, DanhMucForm.java, GiamDinhForm.java, GiaoHangForm.java
    │   │   │   ├── NhanVienForm.java, PasswordForm.java, PhienForm.java, ProfileForm.java
    │   │   │   ├── RegisterForm.java, VatPhamForm.java
    │   │   │   └── PhienApiDto.java       # Record JSON trả về từ /api/phien/{id}
    │   │   ├── entity/                    # 12 JPA Entities ánh xạ đúng tên bảng SQL Server
    │   │   │   └── DangKy, DanhGia, DanhMuc, DonHang, HinhAnh, KetQua, LuotDatGia, NguoiDung, NhanVien, PhienDauGia, ThanhToan, VatPham
    │   │   ├── repo/                      # 12 Spring Data JPA Repositories
    │   │   └── service/                   # Tầng nghiệp vụ & DAO gọi Stored Procedure
    │   │       ├── AuthBizService.java    # Đăng ký, cập nhật hồ sơ, đổi mật khẩu, ds khách hàng
    │   │       ├── BizException.java      # Ngoại lệ nghiệp vụ (HTTP 400)
    │   │       ├── NotFoundException.java # Ngoại lệ không tìm thấy / ẩn (HTTP 404)
    │   │       ├── DanhMucService.java    # Cây danh mục cha–con, chặn vòng lặp
    │   │       ├── DonHangService.java    # Đơn hàng, tính conLai, đánh giá, lịch sử thanh toán
    │   │       ├── MediaStorageService.java # Kiểm tra magic bytes, lưu & dọn ảnh upload
    │   │       ├── NhanVienService.java   # Quản lý nhân viên, khoá hạ quyền QUAN_TRI cuối cùng
    │   │       ├── PhienService.java      # Danh sách/tìm kiếm/chi tiết phiên, chọn cọc 1-N an toàn
    │   │       ├── SpDao.java             # Gọi 12 Stored Procedure SQL Server qua JdbcTemplate
    │   │       ├── SqlErrorMapper.java    # Chuyển mã lỗi SQL (50000+, 2627, 2601, 547) sang tiếng Việt
    │   │       └── VatPhamService.java    # Quản lý vật phẩm, lọc công khai ẩn CHO_DUYET & tên NV duyệt
    │   └── resources/
    │       ├── application.properties     # Cấu hình server, datasource, JPA, multipart, media-dir
    │       ├── static/                    # Tài nguyên tĩnh Frontend
    │       │   ├── css/app.css            # Stylesheet Auctique
    │       │   ├── js/phien.js            # Đếm ngược & polling JSON 3s cho trang chi tiết phiên
    │       │   └── img/                   # Ảnh vật phẩm mẫu, logo.svg, default.svg và ảnh giao diện
    │       └── templates/                 # Giao diện Thymeleaf (SSR)
    │           ├── fragments/layout.html  # Head, header, nav, admin subnav, alerts, footer
    │           ├── index.html, login.html, register.html, error.html
    │           ├── phien-list.html, phien-detail.html
    │           ├── vat-pham-list.html, vat-pham-detail.html
    │           ├── error/403.html
    │           ├── toi/                   # dang-ky.html, don-hang.html, ho-so.html, thanh-toan.html
    │           └── admin/                 # dashboard, danh-gia, danh-muc, don-hang, nguoi-dung, nhan-vien, phien, vat-pham
    └── test/java/vn/daugia/
        ├── ConstraintsIntegrationTest.java  # Kiểm thử ràng buộc SQL T0–T12 (13 tests, có guard DB)
        └── BusinessLogicRegressionTest.java # Kiểm thử hồi quy B1–B8, CN-3/4, upload, N+1, timeout, IDOR/CSRF (17 tests)
```

---

## 4. Yêu cầu môi trường

| Phần mềm / Công cụ | Phiên bản yêu cầu | Ghi chú |
|---|---|---|
| **JDK** | `21` (ví dụ Eclipse Temurin 21) | Bắt buộc (`pom.xml` đặt `<java.version>21</java.version>`) |
| **Microsoft SQL Server** | `2019+` *(hoặc Docker `2022-latest`)* | Bật **Mixed Mode** (SQL Server & Windows Auth) và **TCP/IP cổng `1433`** |
| **SQL Server Command Line (`sqlcmd`)** | ODBC Tools `17+` | Dùng để nạp `database.sql` và chạy kiểm thử |
| **Git** | Khuyến nghị bản mới nhất | Quản lý mã nguồn |
| **VS Code** *(khuyến nghị)* | Bản mới nhất | Cài thêm *Extension Pack for Java* nếu cần debug |

### Lệnh kiểm tra nhanh trên Windows PowerShell (VS Code Terminal)

```powershell
java -version
echo $env:JAVA_HOME
Get-Command sqlcmd -ErrorAction SilentlyContinue | Select-Object Source
Test-NetConnection -ComputerName 127.0.0.1 -Port 1433 -WarningAction SilentlyContinue | Select-Object TcpTestSucceeded
git --version
```

---

## 5. Hướng dẫn cài đặt & chạy dự án (Windows PowerShell)

> **Hiểu nhanh trong 15 giây (dành cho người mới):**
> Hệ thống này chỉ gồm **2 phần** chạy trên máy bạn:
> 1. **SQL Server** — nơi lưu dữ liệu (tài khoản, đồ cổ, phiên đấu giá, đơn hàng).
> 2. **Code Java (Spring Boot)** — chạy lên sẽ mở thành trang web tại **`http://localhost:8080`**.
>
> - Bạn **không cần** cài Maven riêng (`mvnw.cmd` trong dự án tự tải giúp).
> - Bạn **không cần** cài Docker nếu máy Windows đã cài sẵn SQL Server.
> - Bạn **không bắt buộc** mở Tab 2 kiểm tra JSON API (chỉ dành cho người muốn test kỹ thuật; mở Chrome là dùng được ngay).

---

### Cách 1 — Chạy tự động bằng 1 lệnh (`setup.ps1`, khuyên dùng cho lần đầu)

> **Cảnh báo:** `setup.ps1` sẽ chạy `database.sql`, vốn có lệnh **`DROP DATABASE`** để tạo mới CSDL demo. **Không chạy** nếu bạn muốn giữ lại dữ liệu đang có trong DB.

1. Nhấn nút **Windows** trên bàn phím → gõ `PowerShell` → click chuột phải vào **Windows PowerShell** → chọn **Run as Administrator**.
2. Copy dán 2 dòng sau rồi nhấn **Enter** *(thay `<DIEN_DUONG_DAN_THU_MUC_DU_AN>` bằng thư mục chứa repo trên máy bạn, ví dụ `D:\projects\Online-Auction-System-SpringBoot-Starter`)*:

```powershell
cd "<DIEN_DUONG_DAN_THU_MUC_DU_AN>\auction-system"
powershell -ExecutionPolicy Bypass -File .\setup.ps1
```

Script sẽ tự làm 4 việc: kiểm tra/cài JDK 21 → bật SQL Server cổng `1433` (Mixed Mode) → nạp database mẫu → khởi chạy website. Khi Terminal hiện dòng **`Started DauGiaApp`**, mở trình duyệt vào **`http://localhost:8080`**.

Nếu chỉ muốn chuẩn bị môi trường & nạp DB mà **chưa** chạy web:

```powershell
powershell -ExecutionPolicy Bypass -File .\setup.ps1 -NoRun
```

---

### Cách 2 — Làm từng bước thủ công trong VS Code (dễ hiểu, không cần chạy quyền Admin)

#### Bước 1: Mở đúng thư mục dự án trong VS Code

1. Mở **VS Code** → bấm **File → Open Folder...** → chọn đúng thư mục **`auction-system`**.
2. Mở Terminal bên dưới VS Code bằng phím tắt **`Ctrl + ~`** *(phím dấu ngã dưới nút `Esc`)*, hoặc vào menu **Terminal → New Terminal**.
3. Dán 2 dòng sau để chắc chắn bạn đang đứng đúng chỗ *(nếu Terminal đã đứng sẵn ở `...\auction-system>` thì chỉ cần chạy dòng thứ 2)*:

```powershell
cd "<DIEN_DUONG_DAN_THU_MUC_DU_AN>\auction-system"
Get-ChildItem pom.xml, database.sql, mvnw.cmd
```

- **Dấu hiệu đúng:** Terminal liệt kê đủ cả 3 file `pom.xml`, `database.sql`, `mvnw.cmd`.

#### Bước 2: Kiểm tra file cấu hình kết nối Database (`src/main/resources/application.properties`)

Hiểu đơn giản, file này cho code Java biết cách kết nối tới SQL Server (địa chỉ máy, tên database, tài khoản và mật khẩu SQL).

- Nếu bạn cài SQL Server bình thường trên máy và nạp `database.sql` ở Bước 3 thì file **đã khớp sẵn — không cần sửa gì**.
- Chỉ cần sửa khi bạn tự đổi cổng, đổi tên DB hoặc mật khẩu SQL khác đi:

```properties
server.port=8080
spring.datasource.url=<DIEN_DB_URL>
spring.datasource.username=<DIEN_DB_USER>
spring.datasource.password=<DIEN_DB_PASSWORD>
spring.jpa.hibernate.ddl-auto=none
spring.jpa.open-in-view=false
spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl
server.servlet.encoding.charset=UTF-8
server.servlet.encoding.enabled=true
server.servlet.encoding.force=true
spring.thymeleaf.encoding=UTF-8
spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=25MB
app.media-dir=media
app.order-payment-timeout-hours=48
```

*Giải thích các placeholder:*
- `<DIEN_DB_URL>`: Chuỗi JDBC kết nối SQL Server, ví dụ `jdbc:sqlserver://localhost:1433;databaseName=<DIEN_TEN_DB>;encrypt=true;trustServerCertificate=true`.
- `<DIEN_DB_USER>`: Tên đăng nhập SQL Server tương ứng (xem tài khoản khởi tạo trong `database.sql`).
- `<DIEN_DB_PASSWORD>`: Mật khẩu của tài khoản SQL Server tương ứng (không đưa mật khẩu thật lên kho mã nguồn công khai).

#### Bước 3: Tạo Database & dữ liệu mẫu *(CHỈ LÀM 1 LẦN khi mới cài)*

> **Cảnh báo mất dữ liệu:** File `database.sql` có lệnh `DROP DATABASE` ở đầu file (xoá DB cũ để tạo lại từ đầu). **Chỉ chạy** khi cài lần đầu hoặc khi muốn reset toàn bộ về dữ liệu demo.

```powershell
sqlcmd -S "localhost,1433" -E -b -f 65001 -i .\database.sql
```

*Ý nghĩa nhanh từng tham số:*
- `-S "localhost,1433"`: kết nối vào SQL Server trên chính máy bạn ở cổng `1433`.
- `-E`: đăng nhập bằng tài khoản Windows hiện tại.
- `-b`: dừng ngay nếu có lỗi SQL.
- `-f 65001`: nạp đúng tiếng Việt có dấu (UTF-8), thiếu tham số này sẽ lỗi font dữ liệu.
- `-i .\database.sql`: chạy file tạo 12 bảng, 12 thủ tục lưu trữ và dữ liệu mẫu.

- **Dấu hiệu thành công:** Lệnh kết thúc với exit code `0` và in dòng cuối `Changed database context to 'master'.` *(cảnh báo `The module 'usp_CapNhatPhien' depends on the missing object 'usp_ChotPhien'` khi chạy là bình thường do SSMS xuất thủ tục theo bảng chữ cái; `usp_ChotPhien` được tạo ngay sau đó)*.
- **Lưu ý đường dẫn file DB:** `database.sql` hiện là bản xuất từ SSMS nên có khai báo đường dẫn cứng `MSSQL16.SQLEXPRESS` cho file `.mdf`/`.ldf`. Nếu máy bạn dùng phiên bản SQL Server hoặc instance khác (hoặc Docker Linux), hãy sửa 2 dòng `FILENAME` trong `CREATE DATABASE [DauGiaDoCo]` cho phù hợp.

*(Tuỳ chọn — chỉ dùng nếu máy bạn **không** cài SQL Server bản Windows hoặc đang dùng macOS/Linux)*: khởi chạy SQL Server bằng **Docker**:

```powershell
docker run -e "ACCEPT_EULA=Y" -e "MSSQL_SA_PASSWORD=<DIEN_MAT_KHAU_SA_MANH>" -e "TZ=Asia/Ho_Chi_Minh" -p 1433:1433 -d mcr.microsoft.com/mssql/server:2022-latest
```

*(Đặt `TZ=Asia/Ho_Chi_Minh` để giờ mở/đóng phiên không lệch múi giờ Việt Nam.)*

#### Bước 4: Tải thư viện & khởi động Website (trong Terminal VS Code)

**Tab 1 — Chạy Backend & Web Frontend (bắt buộc):**

Vì hệ thống dùng kiến trúc **Monolithic Spring Boot + Thymeleaf**, cả giao diện web lẫn Backend API chạy chung một lệnh và chung cổng **`8080`**:

```powershell
cd "<DIEN_DUONG_DAN_THU_MUC_DU_AN>\auction-system"
.\mvnw.cmd spring-boot:run
```

- **Lần đầu chạy:** Máy sẽ tự tải Apache Maven `3.9.9` và các thư viện Spring Boot vào `~/.m2/repository`, nên hãy kiên nhẫn đợi khoảng **1–3 phút**. Những lần sau chỉ mất vài giây.
- **Dấu hiệu thành công:** Terminal hiện dòng **`Started DauGiaApp in ... seconds`**.
- **Lưu ý:** **Giữ nguyên cửa sổ Terminal này mở** trong lúc dùng web. Khi muốn tắt web, click vào Terminal và bấm **`Ctrl + C`**.

*(Tuỳ chọn cho dev: có thể kiểm tra biên dịch trước bằng `.\mvnw.cmd -q test-compile`, hoặc tạm trỏ sang DB khác mà không sửa file `application.properties` bằng cách chạy trước `$env:SPRING_DATASOURCE_URL = "<DIEN_DB_URL>"` trong cùng phiên PowerShell rồi mới chạy `.\mvnw.cmd spring-boot:run`.)*

**Tab 2 — Kiểm tra REST API bằng lệnh *(tuỳ chọn, không bắt buộc)*:**

Mở thêm 1 tab Terminal (dấu `+` trong khung Terminal VS Code) nếu muốn xem dữ liệu JSON thô của phiên đấu giá #1:

```powershell
cd "<DIEN_DUONG_DAN_THU_MUC_DU_AN>\auction-system"
Invoke-RestMethod -Uri "http://localhost:8080/api/phien/1" | ConvertTo-Json -Depth 3
```

*(Nếu PowerShell 5.1 hiển thị lỗi font tiếng Việt từ phản hồi JSON, bạn cứ mở trực tiếp http://localhost:8080/api/phien/1 trên trình duyệt.)*

#### Bước 5: Mở trình duyệt & đăng nhập thử

Mở Chrome hoặc Edge, truy cập **`http://localhost:8080`**, bấm **Đăng nhập** và thử ngay các tài khoản demo (mật khẩu chung: **`123456`**):
- **Người mua:** `an`, `minh`, hoặc `hoa`
- **Quản trị viên (Admin):** `admin` *(các tài khoản nhân viên khác xem ở Mục 11)*

---

### Lần sau tắt máy mở lại thì chạy thế nào?

Bạn **KHÔNG** cần làm lại từ đầu và **KHÔNG** chạy lại `database.sql` (chạy lại sẽ mất dữ liệu bạn đã thử!). Chỉ cần 3 bước:
1. Mở VS Code vào thư mục `auction-system` → bấm **`Ctrl + ~`** mở Terminal.
2. Gõ đúng 1 lệnh:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
3. Đợi hiện **`Started DauGiaApp`** → mở **`http://localhost:8080`**.

### Các URL truy cập sau khi khởi động

| Thành phần | URL |
|---|---|
| **Web Frontend (Trang chủ)** | http://localhost:8080 |
| **Danh sách phiên đấu giá** | http://localhost:8080/phien |
| **Bộ sưu tập hiện vật** | http://localhost:8080/vat-pham |
| **Đăng nhập / Đăng ký** | http://localhost:8080/login · http://localhost:8080/register |
| **Bảng điều khiển nhân viên** | http://localhost:8080/admin |
| **REST JSON API (Polling phiên)** | http://localhost:8080/api/phien/1 |
| **Swagger / OpenAPI** | *Dự án không có* |

---

## 6. Biến môi trường & cấu hình

Spring Boot cho phép ghi đè mọi khoá trong `src/main/resources/application.properties` bằng biến môi trường (viết HOA, đổi dấu `.` thành `_`, dấu `-` thành `_`).

| Tên khoá (`application.properties`) / Biến môi trường | Giá trị mẫu | Bắt buộc | Ý nghĩa |
|---|---|---|---|
| `server.port` / `SERVER_PORT` | `8080` | Có (có mặc định) | Cổng HTTP của ứng dụng web & API |
| `spring.datasource.url` / `SPRING_DATASOURCE_URL` | `<DIEN_DB_URL>` | Có | Chuỗi kết nối JDBC SQL Server |
| `spring.datasource.username` / `SPRING_DATASOURCE_USERNAME` | `<DIEN_DB_USER>` | Có | Tài khoản đăng nhập SQL Server |
| `spring.datasource.password` / `SPRING_DATASOURCE_PASSWORD` | `<DIEN_DB_PASSWORD>` | Có | Mật khẩu tài khoản SQL Server |
| `spring.jpa.hibernate.ddl-auto` | `none` | Có | Không cho Hibernate tự sửa schema (dùng `database.sql`) |
| `spring.jpa.open-in-view` | `false` | Không | Tắt Open Session in View để tránh rò kết nối |
| `spring.jpa.hibernate.naming.physical-strategy` | `org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl` | Có | Giữ nguyên tên bảng/cột PascalCase của SQL Server |
| `server.servlet.encoding.charset` | `UTF-8` | Không | Bảng mã HTTP mặc định |
| `server.servlet.encoding.enabled` | `true` | Không | Bật ép bảng mã request/response |
| `server.servlet.encoding.force` | `true` | Không | Ép UTF-8 cho cả request & response |
| `spring.thymeleaf.encoding` | `UTF-8` | Không | Bảng mã đọc template Thymeleaf |
| `spring.servlet.multipart.max-file-size` | `5MB` | Không | Dung lượng tối đa mỗi ảnh upload |
| `spring.servlet.multipart.max-request-size` | `25MB` | Không | Tổng dung lượng tối đa 1 request upload nhiều ảnh |
| `app.media-dir` / `APP_MEDIA_DIR` | `media` | Không | Thư mục lưu tệp ảnh tải lên (phục vụ tại `/media/**`) |
| `app.order-payment-timeout-hours` / `APP_ORDER_PAYMENT_TIMEOUT_HOURS` | `48` | Không | Số giờ tối đa chờ người thắng thanh toán trước khi `usp_HuyDonQuaHan` tự động huỷ đơn (`DA_HUY`), không hoàn cọc và trả vật phẩm về `SAN_SANG` |

*Ghi chú:* Dự án **không có** file `.env` hay `.env.example`; toàn bộ cấu hình mặc định nằm trong `src/main/resources/application.properties`.

---

## 7. Tài khoản mẫu & dữ liệu seed

Khi nạp `database.sql`, hệ thống tạo sẵn **10 tài khoản** (6 nhân viên + 4 người dùng). 9 tài khoản demo ban đầu dùng cùng mật khẩu `123456`; tài khoản `customer` được lưu từ bản xuất SSMS với mật khẩu riêng (hash BCrypt). *(Lưu ý: `database.sql` hiện được xuất từ SSMS ngày `31/12/2026`, nên các mốc thời gian phiên/đơn hàng là ngày giờ cố định thay vì `SYSDATETIME()` / `DATEADD(...)`.)*

| Vai trò | Tên đăng nhập (`TaiKhoan` / `TenDN`) | Email | Mật khẩu | Màn hình chính sau đăng nhập |
|---|---|---|---|---|
| Quản trị viên (`QUAN_TRI`) | `admin` | *(không có)* | `123456` | `/admin` |
| Người duyệt vật phẩm (`DUYET`) | `duyet` | *(không có)* | `123456` | `/admin` → `/admin/vat-pham` |
| Người giám định (`GIAM_DINH`) | `giamdinh` | *(không có)* | `123456` | `/admin` → `/admin/vat-pham` |
| Nhân viên đóng gói (`DONG_GOI`) | `donggoi` | *(không có)* | `123456` | `/admin` → `/admin/don-hang` |
| Nhân viên vận chuyển (`VAN_CHUYEN`) | `vanchuyen` | *(không có)* | `123456` | `/admin` → `/admin/don-hang` |
| Chăm sóc khách hàng (`CSKH`) | `cskh` | *(không có)* | `123456` | `/admin` → `/admin/don-hang`, `/admin/danh-gia` |
| Người dùng (`USER`) | `an` | `an@demo.vn` | `123456` | `/` (đang giữ giá cao nhất phiên `#1`; có đơn `#1` `HOAN_TAT` đã đánh giá 5 sao) |
| Người dùng (`USER`) | `minh` | `minh@demo.vn` | `123456` | `/` (đã cọc phiên `#1`; có đơn `#2` `DA_THANH_TOAN`, đơn `#3` `CHO_THANH_TOAN`) |
| Người dùng (`USER`) | `hoa` | `hoa@demo.vn` | `123456` | `/` (đã cọc phiên `#1`; có đơn `#4` `DA_DONG_GOI`, đơn `#5` `CHO_THANH_TOAN`) |
| Người dùng (`USER`) | `customer` | `thulinh@gmail.com` | *(mật khẩu riêng)* | `/` (Bùi Thu Linh) |

### Vật phẩm có sẵn sau khi nạp `database.sql` (18 vật phẩm, 10 danh mục, 14 phiên, 5 đơn hàng, 1 đánh giá)

| `#` | Tên vật phẩm | Trạng thái | Ghi chú kiểm thử |
|---|---|---|---|
| 1 | Bình gốm hoa lam | `CHO_DUYET` | Ẩn với khách vãng lai; dùng cho luồng giám định → duyệt → mở phiên |
| 2 | Tranh sơn mài phố cổ | `DANG_DAU_GIA` | Phiên `#1` đang diễn ra, giá hiện tại `22.500.000 ₫` (`an` dẫn đầu) |
| 3 | Tủ gỗ gụ | `DA_BAN` | Đơn `#1` (`an`) đã `HOAN_TAT`, đã có đánh giá 5 sao (`DanhGia #1`) |
| 4 | Đĩa sứ men ngọc | `DA_BAN` | Đơn `#2` (`minh`) đã `DA_THANH_TOAN`, chờ đóng gói |
| 5 | Lư hương đồng | `SAN_SANG` | Phiên cũ không ai đặt giá, có thể mở phiên mới |
| 6 | Tượng gỗ Di Lặc | `SAN_SANG` | Phiên cũ đã huỷ (đã hoàn cọc), có thể mở phiên mới |
| 7 | Ấm tử sa Nghi Hưng khắc thơ | `CHO_DUYET` | Ẩn với khách vãng lai |
| 8 | Đồng hồ quả lắc ODO Pháp 8 gông | `CHO_DUYET` | Ẩn với khách vãng lai |
| 9 | Ngọc bội Phỉ Thúy chạm rồng | `CHO_DUYET` | Ẩn với khách vãng lai |
| 10 | Đỉnh đồng tam sự khảm ngũ sắc | `DA_BAN` | Phiên `#6` đã kết thúc; đơn `#5` (`hoa`) `CHO_THANH_TOAN` |
| 11 | Bình hút lộc men rạn đắp nổi | `DANG_DAU_GIA` | Phiên `#7` đã huỷ; phiên `#14` đang diễn ra (`17.000.000 ₫`) |
| 12 | Tranh thủy mặc Tùng Hạc Diên Niên | `DANG_DAU_GIA` | Phiên `#8` đang diễn ra (`10.500.000 ₫`) |
| 13 | Sập gỗ trắc khảm ốc xà cừ | `DANG_DAU_GIA` | Phiên `#9` đã huỷ; phiên `#13` `CHUA_DIEN_RA` (`100.000.000 ₫`) |
| 14 | Đồng hồ bỏ túi Omega vàng 18K | `DANG_DAU_GIA` | Phiên `#10` `CHUA_DIEN_RA` (`25.000.000 ₫`) |
| 15 | Chiếc trâm vàng nạm ngọc trai cổ | `SAN_SANG` | Sẵn sàng mở phiên mới |
| 16 | Bộ sắc phong triều Nguyễn đóng triện | `SAN_SANG` | Sẵn sàng mở phiên mới |
| 17 | Choé sứ Chu Đậu vẽ vàng kim | `DA_BAN` | Phiên `#11` đã kết thúc; đơn `#3` (`minh`) `CHO_THANH_TOAN` |
| 18 | Tượng đồng Quan Công trấn ải | `DA_BAN` | Phiên `#12` đã kết thúc; đơn `#4` (`hoa`) `DA_DONG_GOI` |

---

## 8. Danh sách API & Endpoints

### 8.1. Trang công khai & REST JSON API
| Method | Endpoint | Mô tả | Đăng nhập / Role |
|---|---|---|---|
| `GET` | `/` | Trang chủ (lọc `?dm={id}` gồm danh mục con; ẩn vật phẩm `CHO_DUYET`) | Công khai |
| `GET` | `/phien` | Danh sách phiên đấu giá (`?dm=`, `?q=`, `?tt=`, `?sort=`) | Công khai |
| `GET` | `/phien/{id}` | Chi tiết phiên, ảnh, đếm ngược, lịch sử giá ẩn danh | Công khai |
| `GET` | `/vat-pham` | Bộ sưu tập vật phẩm đã duyệt (`?dm=`, `?q=`, `?tt=`, ẩn `CHO_DUYET`) | Công khai |
| `GET` | `/vat-pham/{id}` | Chi tiết hiện vật đã duyệt (ẩn `CHO_DUYET` → HTTP `404`, ẩn tên NV duyệt) | Công khai |
| `GET` | `/api/phien/{id}` | **REST JSON** trạng thái phiên, giá hiện tại, `daDangKy`, `daCoc`, lịch sử giá; trả JSON lỗi chuẩn HTTP `400` (tham số sai kiểu như `/api/phien/abc`), `404` (không tìm thấy như `/api/phien/99999`), `500` (generic) | Công khai *(cờ `daDangKy`, `daCoc` tuỳ session)* |
| `GET` | `/media/**` | Phục vụ tệp ảnh đã tải lên từ thư mục `app.media-dir` | Công khai |

### 8.2. Xác thực & Tài khoản
| Method | Endpoint | Mô tả | Đăng nhập / Role |
|---|---|---|---|
| `GET` / `POST` | `/login` | Đăng nhập chung cho `NhanVien` & `NguoiDung` (Spring Security Form Login) | Công khai |
| `GET` / `POST` | `/register` | Đăng ký tài khoản người dùng mới (kiểm tra trùng cả 2 bảng tài khoản) | Công khai |
| `POST` | `/logout` | Đăng xuất & huỷ phiên (kèm CSRF token) | Đã đăng nhập |
| `GET` / `POST` | `/toi/ho-so` | Xem/cập nhật hồ sơ cá nhân (`POST` chỉ cho `USER`) | Đã đăng nhập |
| `POST` | `/toi/doi-mat-khau` | Đổi mật khẩu (xác minh mật khẩu cũ bằng BCrypt) | Đã đăng nhập |

### 8.3. Người dùng (`USER`)
| Method | Endpoint | Mô tả | Đăng nhập / Role |
|---|---|---|---|
| `POST` | `/phien/{id}/dang-ky` | Đăng ký tham gia phiên & nộp cọc 10% (`pt`: `CHUYEN_KHOAN`/`THE`/`VI_DIEN_TU`) | `USER` |
| `POST` | `/phien/{id}/dat-gia` | Đặt giá mới (`soTien`: số nguyên dương VND, chấp nhận 1 loại dấu phân cách hàng nghìn nhất quán) | `USER` |
| `GET` | `/toi/dang-ky` | Xem các phiên đã đăng ký và trạng thái tiền cọc | `USER` |
| `GET` | `/toi/thanh-toan` | Lịch sử giao dịch tiền cọc & thanh toán đơn hàng | `USER` |
| `GET` | `/toi/don-hang` | Danh sách đơn hàng thắng đấu giá (đơn đã thanh toán hiển thị còn phải trả `0 ₫`) | `USER` |
| `POST` | `/toi/don-hang/{id}/thanh-toan` | Thanh toán phần còn lại (`TongTien - TienCoc`) cho đơn của mình | `USER` |
| `POST` | `/toi/don-hang/{id}/nhan-hang` | Xác nhận đã nhận hàng cho đơn `DANG_GIAO` của mình | `USER` |
| `POST` | `/toi/don-hang/{id}/danh-gia` | Đánh giá 1 lần (1–5 sao) cho đơn `HOAN_TAT` của mình | `USER` |

### 8.4. Quản trị & Nhân viên (`/admin/**`)
| Method | Endpoint | Mô tả | Đăng nhập / Role |
|---|---|---|---|
| `GET` | `/admin` | Bảng điều khiển tổng quan (KPI **doanh thu** chỉ tính & hiển thị cho `QUAN_TRI`) | Tất cả 6 role nhân viên |
| `GET` | `/admin/nguoi-dung` | Danh sách khách hàng & số phiên/đơn hàng | `QUAN_TRI`, `CSKH` |
| `GET` | `/admin/danh-muc` | Xem & form thêm/sửa danh mục cây cha–con | `QUAN_TRI` |
| `POST` | `/admin/danh-muc/luu` | Lưu danh mục (tự chặn chọn chính nó hoặc con làm cha) | `QUAN_TRI` |
| `GET` | `/admin/vat-pham` | Danh sách vật phẩm (kèm form theo vai trò) | `QUAN_TRI`, `GIAM_DINH`, `DUYET` |
| `POST` | `/admin/vat-pham/luu` | Thêm/sửa vật phẩm kèm link ảnh hoặc upload nhiều ảnh (`files`) | `QUAN_TRI` |
| `POST` | `/admin/vat-pham/{id}/giam-dinh` | Cập nhật niên đại & tình trạng khi `CHO_DUYET` | `GIAM_DINH` |
| `POST` | `/admin/vat-pham/{id}/duyet` | Duyệt vật phẩm `CHO_DUYET` → `SAN_SANG` (`usp_DuyetVatPham`) | `DUYET` |
| `GET` | `/admin/phien` | Danh sách & form tạo phiên (`?tt=`, `?q=`) | `QUAN_TRI` |
| `POST` | `/admin/phien/tao` | Tạo phiên mới (`giaKD` số nguyên dương tối đa 18 chữ số; bắt đầu ngay nếu `batDau <= now`) | `QUAN_TRI` |
| `POST` | `/admin/phien/{id}/huy` | Huỷ phiên chưa kết thúc, hoàn cọc & trả vật phẩm về `SAN_SANG` | `QUAN_TRI` |
| `GET` | `/admin/don-hang` | Danh sách đơn hàng & theo dõi vận chuyển | `DONG_GOI`, `VAN_CHUYEN`, `CSKH` |
| `POST` | `/admin/don-hang/{id}/dong-goi` | Xác nhận đóng gói đơn `DA_THANH_TOAN` → `DA_DONG_GOI` | `DONG_GOI` |
| `POST` | `/admin/don-hang/{id}/giao-hang` | Nhập đơn vị VC & mã vận đơn → `DANG_GIAO` | `VAN_CHUYEN` |
| `GET` | `/admin/danh-gia` | Xem danh sách đánh giá khách hàng | `CSKH` |
| `GET` | `/admin/nhan-vien` | Danh sách & form thêm/sửa nhân viên | `QUAN_TRI` |
| `POST` | `/admin/nhan-vien/luu` | Lưu nhân viên (chặn hạ quyền `QUAN_TRI` cuối cùng với khoá dòng giao dịch) | `QUAN_TRI` |

---

## 9. Các lệnh hữu ích khác

| Mục đích | Lệnh PowerShell |
|---|---|
| Biên dịch kiểm tra nhanh (không chạy test) | `.\mvnw.cmd -q test-compile` |
| Build file JAR production (bỏ qua test) | `.\mvnw.cmd -DskipTests package` |
| Chạy file JAR production đã build | `java -jar .\target\auction-system-1.0.0.jar` |
| Kiểm tra code style / Lint | *Dự án không có cấu hình linter riêng* |
| Reset lại dữ liệu demo sạch *(MẤT DỮ LIỆU DB HIỆN TẠI!)* | `powershell -ExecutionPolicy Bypass -File .\setup.ps1 -ResetDb` |

### Chạy bộ kiểm thử tự động JUnit (30 tests, an toàn trên DB test riêng)

> **CẢNH BÁO CỰC KỲ QUAN TRỌNG:** Cả `ConstraintsIntegrationTest` (13 tests) và `BusinessLogicRegressionTest` (17 tests) đều có `@BeforeAll` / `@BeforeEach` gọi `sqlcmd` để **DROP & tạo lại** cơ sở dữ liệu theo `-Ddb.script` (mặc định `database.sql`). Hai class đã được gắn chốt an toàn yêu cầu cả `SPRING_DATASOURCE_URL` và `-Ddb.script` cùng trỏ về DB test. **Khuyến nghị luôn chạy trên DB test riêng** (ví dụ `DauGiaDoCo_Test`):

```powershell
# 1. Tạo bản sao tạm database_test.sql (ngoài repo) đã đổi toàn bộ tên DB thành DauGiaDoCo_Test
$testSql = "$env:TEMP\database_test.sql"
(Get-Content .\database.sql -Raw -Encoding UTF8) -replace 'DauGiaDoCo', 'DauGiaDoCo_Test' | Set-Content $testSql -Encoding UTF8

# 2. Chạy toàn bộ test T0–T12 trên DauGiaDoCo_Test (không ảnh hưởng DB thật)
$testUrl = "<DIEN_DB_TEST_URL>"   # ví dụ JDBC trỏ tới databaseName=DauGiaDoCo_Test
$env:SPRING_DATASOURCE_URL = $testUrl
.\mvnw.cmd test "-DargLine=-Dspring.datasource.url=$testUrl -Ddb.script=$testSql"
Remove-Item Env:SPRING_DATASOURCE_URL
```

---

## 10. Xử lý lỗi thường gặp

| Triệu chứng / Lỗi | Nguyên nhân | Lệnh / Cách xử lý nhanh (PowerShell) |
|---|---|---|
| `Port 8080 was already in use` | Đã có tiến trình giữ cổng `8080` | Tìm & dừng PID hoặc đổi cổng tạm:<br>`Get-NetTCPConnection -LocalPort 8080 \| Select-Object OwningProcess`<br>`Stop-Process -Id <PID> -Force`<br>*(hoặc chạy với `--server.port=8081`)* |
| `Connection refused ... localhost:1433` | SQL Server chưa bật TCP/IP cổng `1433` hoặc dịch vụ đang dừng | Mở PowerShell Admin chạy `powershell -ExecutionPolicy Bypass -File .\setup.ps1 -NoRun` hoặc kiểm tra dịch vụ: `Get-Service *SQL*` |
| `Login failed for user ...` | Chưa bật **Mixed Mode Authentication** hoặc chưa tạo login DB | Bật Mixed Mode trong SQL Server Properties → Security, restart dịch vụ SQL Server, rồi nạp lại `database.sql` (chú ý cảnh báo mất dữ liệu) |
| `running scripts is disabled on this system` | Chính sách thực thi PowerShell chặn chạy `.ps1` | Chạy kèm cờ bypass: `powershell -ExecutionPolicy Bypass -File .\setup.ps1 -NoRun` |
| `JAVA_HOME` sai hoặc không nhận `java` | Chưa cài JDK 21 hoặc biến môi trường trỏ JDK khác | Kiểm tra: `java -version`; `echo $env:JAVA_HOME`. Đặt tạm trong tab PowerShell: `$env:JAVA_HOME = "<DIEN_DUONG_DAN_JDK_21>"; $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"` |
| Không tìm thấy lệnh `sqlcmd` | Chưa cài SQL Server Command Line Utilities | Cài *Microsoft Command Line Utilities for SQL Server* (ODBC Tools) rồi mở lại Terminal VS Code |
| Tiếng Việt bị lỗi font trong DB | Nạp `database.sql` thiếu cờ UTF-8 | Luôn dùng `-f 65001`: `sqlcmd -S "localhost,1433" -E -b -f 65001 -i .\database.sql` |
| Không DROP được DB khi reset | App hoặc SSMS đang mở kết nối tới DB | Dừng app (`Ctrl + C`) và đóng các tab query SSMS đang chọn DB đó |
| Lỗi `403 Forbidden` khi gọi `POST` từ Postman / `Invoke-RestMethod` | Spring Security bật **CSRF** mặc định cho mọi request `POST` | Khi gọi form `POST` từ script ngoài, cần gửi kèm session cookie và tham số `_csrf` lấy từ trang HTML (trình duyệt tự xử lý sẵn qua `th:action`). |
| Lỗi **CORS** khi gọi `/api/phien/{id}` từ domain/port khác | Ứng dụng là SSR cùng origin, không cấu hình CORS mở rộng | Gọi API từ chính origin `http://localhost:8080` hoặc cấu hình proxy khi tích hợp frontend ngoài |
| `Msg 1934 ... incorrect settings: 'QUOTED_IDENTIFIER'` khi chạy `UPDATE` tay bằng `sqlcmd` | `sqlcmd` mặc định `QUOTED_IDENTIFIER OFF` trên bảng có filtered index (`UX_Phien_Mo`) | Thêm `SET QUOTED_IDENTIFIER ON;` ở đầu câu lệnh SQL |
| Thiếu package Maven khi offline / tải lỗi | Lỗi mạng hoặc cache `~/.m2` hỏng | Chạy lại `.\mvnw.cmd -U test-compile` khi có kết nối mạng |

---

## 11. Tài khoản demo và dữ liệu test

> **Cảnh báo:** Toàn bộ giao dịch đặt cọc và thanh toán trong hệ thống là **thanh toán giả lập** (xử lý mô phỏng qua Stored Procedure `usp_DangKy` và `usp_ThanhToanDon`, luôn ghi nhận `THANH_CONG` khi hợp lệ). Hệ thống **không** tích hợp cổng thanh toán thật và **không** có số thẻ test — **chỉ để kiểm thử, không nhập thông tin thẻ hay tài khoản ngân hàng thật.**

### 11.1. Bảng tài khoản demo (9 tài khoản mật khẩu `123456` + 1 tài khoản `customer` mật khẩu riêng)

| Vai trò | Tên đăng nhập | Mật khẩu | Phạm vi kiểm thử |
|---|---|---|---|
| Quản trị viên (`QUAN_TRI`) | `admin` | `123456` | Dashboard có KPI doanh thu (`/admin`), danh mục cây (`/admin/danh-muc`), thêm/sửa vật phẩm & upload ảnh (`/admin/vat-pham`), tạo/huỷ phiên (`/admin/phien`), quản lý nhân viên (`/admin/nhan-vien`), danh sách khách hàng (`/admin/nguoi-dung`). |
| Người duyệt vật phẩm (`DUYET`) | `duyet` | `123456` | Dashboard (không có doanh thu), duyệt vật phẩm từ `CHO_DUYET` sang `SAN_SANG` (`/admin/vat-pham`). |
| Người giám định (`GIAM_DINH`) | `giamdinh` | `123456` | Dashboard (không có doanh thu), cập nhật niên đại & tình trạng khi vật phẩm đang `CHO_DUYET` (`/admin/vat-pham`). |
| Nhân viên đóng gói (`DONG_GOI`) | `donggoi` | `123456` | Dashboard (không có doanh thu), xác nhận đóng gói đơn `DA_THANH_TOAN` → `DA_DONG_GOI` (`/admin/don-hang`). |
| Nhân viên vận chuyển (`VAN_CHUYEN`) | `vanchuyen` | `123456` | Dashboard (không có doanh thu), nhập đơn vị VC & mã vận đơn cho đơn `DA_DONG_GOI` → `DANG_GIAO` (`/admin/don-hang`). |
| Chăm sóc khách hàng (`CSKH`) | `cskh` | `123456` | Dashboard (không có doanh thu), xem đơn hàng chỉ đọc (`/admin/don-hang`), xem khách hàng (`/admin/nguoi-dung`), xem đánh giá (`/admin/danh-gia`). |
| Người mua (`USER`) | `an` | `123456` | Đã cọc và đang giữ giá cao nhất phiên `#1` (`22.500.000 ₫`); có sẵn đơn `#1` (*Tủ gỗ gụ*, `HOAN_TAT`, đã đánh giá 5 sao). |
| Người mua (`USER`) | `minh` | `123456` | Đã cọc phiên `#1` (*Tranh sơn mài phố cổ*); có đơn `#2` (*Đĩa sứ men ngọc*, `DA_THANH_TOAN`, chờ đóng gói) và đơn `#3` (*Choé sứ Chu Đậu vẽ vàng kim*, `CHO_THANH_TOAN`). |
| Người mua (`USER`) | `hoa` | `123456` | Đã cọc phiên `#1`; có đơn `#4` (*Tượng đồng Quan Công trấn ải*, `DA_DONG_GOI`) và đơn `#5` (*Đỉnh đồng tam sự khảm ngũ sắc*, `CHO_THANH_TOAN`). |
| Người mua (`USER`) | `customer` | *(mật khẩu riêng)* | Tài khoản bổ sung trong dữ liệu `database.sql` (Bùi Thu Linh, `thulinh@gmail.com`). |

*(Lưu ý: Chỉ ghi mật khẩu demo của tài khoản ứng dụng; mật khẩu SQL Server không được ghi trong tài liệu này.)*

### 11.2. Bảng dữ liệu test tiêu biểu

| Nhóm kiểm thử | Dữ liệu nhập | Kết quả mong đợi |
|---|---|---|
| Đăng ký trùng tài khoản khách | `tenDN = lan` *(đã tồn tại)* | Từ chối: `Tên đăng nhập đã tồn tại.` |
| Đăng ký trùng tài khoản nhân viên | `tenDN = admin` | Từ chối: `Tên đăng nhập đã tồn tại.` |
| Đăng ký trùng email | `email = an@demo.vn` | Từ chối: `Email đã được sử dụng.` |
| Đăng nhập sai mật khẩu | `username = lan`, `password = wrongpass` | Redirect `/login?error`, hiện: `Tên đăng nhập hoặc mật khẩu không chính xác.` |
| Lọc danh mục không tồn tại | `GET /?dm=99999` (hoặc `/phien?dm=99999`, `/vat-pham?dm=99999`) | Bỏ chọn danh mục, hiện cảnh báo: `Danh mục bạn chọn không tồn tại. Đang hiển thị tất cả.` |
| Mở trực tiếp vật phẩm chờ duyệt | `GET /vat-pham/{id}` với `TrangThai = CHO_DUYET` | Trả **HTTP `404`**, không lộ thông tin vật phẩm |
| Giá khởi điểm có phần thập phân | `giaKD = 1000000.99` tại `/admin/phien/tao` | Từ chối validation: `Giá khởi điểm phải là số nguyên dương (tối đa 18 chữ số)` |
| Đăng ký cọc lần 2 cùng phiên | Bấm / gửi POST `/phien/{id}/dang-ky` khi đã đăng ký | Từ chối: `Bạn đã đăng ký phiên này rồi` |
| Đặt giá khi chưa đăng ký / chưa cọc | `soTien = 11000000` (tài khoản `an` chưa cọc phiên đó) | Từ chối: `Bạn chưa đăng ký hoặc chưa đặt cọc phiên này` |
| Đặt giá hợp lệ (số nguyên thuần) | `soTien = 11000000` (cao hơn giá hiện tại `10.000.000 ₫`) | Thành công: `Đặt giá thành công!`, `GiaHT = 11000000` |
| Đặt giá hợp lệ (1 loại dấu phân cách hàng nghìn) | `soTien = 12.000.000` (cao hơn giá hiện tại `11.000.000 ₫`) | Thành công: `Đặt giá thành công!`, `GiaHT = 12000000` |
| Đặt giá bằng giá hiện tại | `soTien = 10000000` (khi `GiaHT = 10000000`) | Từ chối: `Giá đặt phải cao hơn giá hiện tại` |
| Đặt giá thấp hơn giá hiện tại | `soTien = 11500000` (khi `GiaHT = 12000000`) | Từ chối: `Giá đặt phải cao hơn giá hiện tại` |
| Đặt giá có phần thập phân | `soTien = 11000000.5` hoặc `23000000.00` | Từ chối: `Số tiền đặt giá phải là số nguyên dương hợp lệ (VND).` |
| Đặt giá trộn dấu / âm / ký hiệu khoa học | `23.000,000`, `-500`, `1.5e7`, `23,00000` | Từ chối: `Số tiền đặt giá phải là số nguyên dương hợp lệ (VND).` |
| API phiên không tồn tại / sai kiểu | `GET /api/phien/99999` · `GET /api/phien/abc` | JSON lỗi **HTTP `404`** · **HTTP `400`** |
| Đánh giá trùng trên đơn đã đánh giá | `POST /toi/don-hang/{id}/danh-gia` lần 2 | Từ chối: `Đơn hàng này đã được đánh giá rồi.` |

---

## 12. Kịch bản demo từng bước (10 luồng)

> Toàn bộ 10 luồng dưới đây đã được chạy kiểm chứng trực tiếp trên **`DauGiaDoCo_Test`** (dữ liệu seed mới, mọi thời gian tính tương đối từ thời điểm chạy). Để thử nhiều vai cùng lúc, mở nhiều cửa sổ trình duyệt/ẩn danh riêng.

### Luồng 1 — Đăng ký, đăng nhập & chặn trùng tên đăng nhập / email
- **Tài khoản dùng:** Khách chưa đăng nhập (và tài khoản vừa tạo `lan` / `123456`).
- **Các bước:**
  1. Mở `http://localhost:8080/register`, nhập `tenDN = lan`, `matKhau = 123456`, `hoTen = Nguyễn Thị Lan`, `email = lan@demo.vn`, `sdt = 0909123456`, `diaChi = Hà Nội`, bấm **Đăng Ký Tài Khoản**.
  2. Thử đăng ký lại với `tenDN = lan` (hoặc `tenDN = admin`, email khác) rồi bấm **Đăng Ký Tài Khoản**.
  3. Thử đăng ký lại với `tenDN = lan3`, `email = an@demo.vn` rồi bấm **Đăng Ký Tài Khoản**.
  4. Mở `/login`, thử nhập `username = lan`, `password = wrongpass` → bấm **Đăng Nhập Sàn**.
  5. Nhập đúng `username = lan`, `password = 123456` → bấm **Đăng Nhập Sàn**.
- **Kết quả mong đợi:**
  - Bước 1: Chuyển sang `/login`, hiện thông báo `Đăng ký tài khoản thành công! Vui lòng đăng nhập.`; bảng `NguoiDung` có bản ghi `lan` (mật khẩu lưu dạng BCrypt).
  - Bước 2: Hiện lỗi `Tên đăng nhập đã tồn tại.` (chặn trùng cả `NguoiDung` lẫn `NhanVien`).
  - Bước 3: Hiện lỗi `Email đã được sử dụng.`.
  - Bước 4: Redirect `/login?error`, hiện lỗi `Tên đăng nhập hoặc mật khẩu không chính xác.`.
  - Bước 5: Đăng nhập thành công, chuyển về `/`.

### Luồng 2 — Thêm, giám định, duyệt vật phẩm & ẩn vật phẩm chưa duyệt với khách
- **Tài khoản dùng:** `admin`, Khách chưa đăng nhập, `giamdinh`, `duyet` (mật khẩu tất cả: `123456`).
- **Các bước:**
  1. Đăng nhập `admin`, vào `/admin/vat-pham`, nhập `tenVP = Chén trà sứ cổ`, `maDM = Gốm sứ`, `nienDai = Thế kỷ 19`, `tinhTrang = Khá`, `moTa = Chén men lam`, `dsAnh = /img/binh-gom-hoa-lam.jpg` (hoặc tải ảnh JPG/PNG/WEBP/GIF thật từ máy), bấm **Lưu vật phẩm**.
  2. Mở trình duyệt chưa đăng nhập (Khách): kiểm tra `/`, `/vat-pham` và mở trực tiếp `/vat-pham/{MaVP_moi}`.
  3. Đăng nhập `giamdinh`, vào `/admin/vat-pham`, bấm **Giám định** ở dòng *Chén trà sứ cổ* (`/admin/vat-pham?gd={MaVP_moi}`), sửa `nienDai = Cuối thế kỷ 19`, `tinhTrang = Nguyên vẹn`, bấm **Lưu kết quả giám định**.
  4. Đăng nhập `duyet`, vào `/admin/vat-pham`, bấm **Duyệt** ở dòng *Chén trà sứ cổ*.
  5. Khách mở lại `/vat-pham/{MaVP_moi}`.
- **Kết quả mong đợi:**
  - Bước 1: Hiện `Thêm vật phẩm thành công!`; DB: `VatPham.TrangThai = 'CHO_DUYET'`, `MaNVDuyet = NULL`.
  - Bước 2: `/` và `/vat-pham` **không** hiển thị *Chén trà sứ cổ*; truy cập trực tiếp `/vat-pham/{MaVP_moi}` trả **HTTP `404`**.
  - Bước 3: Hiện `Cập nhật thông tin giám định thành công!`.
  - Bước 4: Hiện `Duyệt vật phẩm thành công! Vật phẩm đã sẵn sàng đấu giá.`; DB: `VatPham.TrangThai = 'SAN_SANG'`, `MaNVDuyet = 2`.
  - Bước 5: Trả **HTTP `200`**, hiển thị vật phẩm và **không** hiển thị tên nhân viên duyệt (`Lê Văn Duyệt`).

### Luồng 3 — Tạo phiên đấu giá bắt đầu ngay, kéo dài vài phút
- **Tài khoản dùng:** `admin` (`123456`).
- **Các bước:**
  1. Vào `/admin/phien`, chọn vật phẩm *Chén trà sứ cổ* (đang `SAN_SANG`).
  2. Thử nhập `giaKD = 1000000.99`, `batDau = hiện tại + 5 phút`, `ketThuc = hiện tại + 15 phút`, bấm **Tạo phiên đấu giá**.
  3. Nhập `giaKD = 10000000`, `batDau = hiện tại - 1 phút` *(hoặc đúng phút hiện tại)*, `ketThuc = hiện tại + 5 phút`, bấm **Tạo phiên đấu giá**.
- **Kết quả mong đợi:**
  - Bước 2: Form báo lỗi validation `Giá khởi điểm phải là số nguyên dương (tối đa 18 chữ số)`, không tạo phiên.
  - Bước 3: Hiện `Tạo phiên đấu giá thành công!`; DB: `PhienDauGia.TrangThai = 'DANG_DIEN_RA'` **ngay lập tức** (không phải chờ scheduler), `GiaHT = GiaKD = 10000000`, `VatPham.TrangThai = 'DANG_DAU_GIA'`.

### Luồng 4 — Đăng ký tham gia phiên và đặt cọc (10%)
- **Tài khoản dùng:** `lan` và `minh` (`123456`).
- **Các bước:**
  1. Đăng nhập `lan`, mở `/phien/{MaPhien_moi}`, chọn phương thức `Chuyển khoản ngân hàng` (`CHUYEN_KHOAN`), bấm **Đăng ký & Nộp cọc**.
  2. Thử gửi lại yêu cầu đăng ký lần 2 vào cùng `/phien/{MaPhien_moi}/dang-ky`.
  3. Đăng nhập `minh`, mở cùng `/phien/{MaPhien_moi}`, chọn `Thẻ ngân hàng` (`THE`), bấm **Đăng ký & Nộp cọc**.
- **Kết quả mong đợi:**
  - Bước 1 & 3: Hiện `Đăng ký tham gia và nộp cọc thành công!`, badge trạng thái cọc `Đã thanh toán`; DB: 2 dòng `DangKy` với `TienCoc = 1000000` (`CEILING(10000000 * 0.1)`) và 2 dòng `ThanhToan` với `TrangThai = 'THANH_CONG'`, `MaDH = NULL`.
  - Bước 2: Hiện lỗi `Bạn đã đăng ký phiên này rồi`.

### Luồng 5 — Hai người đặt giá & từ chối giá không hợp lệ / chưa đăng ký
- **Tài khoản dùng:** `an` (chưa đăng ký phiên này), `lan`, `minh` (`123456`).
- **Các bước:**
  1. `an` (chưa đăng ký) thử gửi POST `/phien/{MaPhien_moi}/dat-gia` với `soTien = 11000000`.
  2. `lan` nhập `10000000` (bằng giá hiện tại), bấm **Đặt giá**.
  3. `lan` nhập `11000000.5` (có phần thập phân), bấm **Đặt giá**.
  4. `lan` nhập `11000000`, bấm **Đặt giá**.
  5. `minh` nhập `12.000.000` (dùng dấu chấm phân cách hàng nghìn nhất quán), bấm **Đặt giá**.
  6. `lan` nhập `11500000` (thấp hơn giá hiện tại), bấm **Đặt giá**.
  7. `lan` nhập `13000000`, bấm **Đặt giá**.
- **Kết quả mong đợi:**
  - Bước 1: Hiện lỗi `Bạn chưa đăng ký hoặc chưa đặt cọc phiên này`.
  - Bước 2 & 6: Hiện lỗi `Giá đặt phải cao hơn giá hiện tại`.
  - Bước 3: Hiện lỗi `Số tiền đặt giá phải là số nguyên dương hợp lệ (VND).`.
  - Bước 4, 5, 7: Hiện `Đặt giá thành công!`, lịch sử giá ẩn danh tự cập nhật mỗi 3 giây (`Người tham gia #...`), DB: `PhienDauGia.GiaHT` lần lượt là `11000000` → `12000000` → `13000000` và có 3 bản ghi `LuotDatGia`.

### Luồng 6 — Chốt phiên: xác định người thắng, tạo đơn, hoàn cọc người thua
- **Tài khoản dùng:** Scheduler tự động (mỗi 5 giây), sau đó kiểm tra bằng `minh` và `lan`.
- **Các bước:**
  1. Chờ đến qua giờ `KetThuc` của phiên *(khi test nhanh trên **`DauGiaDoCo_Test`**, có thể chạy `UPDATE PhienDauGia SET KetThuc = DATEADD(SECOND, -2, SYSDATETIME()) WHERE MaPhien = {MaPhien_moi}` rồi chờ 5–10 giây)*.
  2. `minh` vào `/toi/dang-ky` kiểm tra trạng thái cọc.
  3. `lan` vào `/toi/don-hang` kiểm tra đơn hàng vừa sinh.
- **Kết quả mong đợi:**
  - `PhienScheduler` gọi `usp_CapNhatPhien` → `usp_ChotPhien`:
    - `PhienDauGia.TrangThai = 'DA_KET_THUC'`.
    - `KetQua`: `MaNguoiThang = MaND của lan`, `GiaChot = 13000000`.
    - `DonHang`: `TrangThai = 'CHO_THANH_TOAN'`, `TongTien = 13000000`, `MaNguoiMua = MaND của lan`.
    - `VatPham.TrangThai = 'DA_BAN'`.
    - `ThanhToan` cọc của `minh` chuyển **`DA_HOAN`** (hiển thị `Đã hoàn cọc` trên `/toi/dang-ky`); cọc của `lan` giữ **`THANH_CONG`** để trừ vào đơn hàng.

### Luồng 7 — Huỷ phiên và phiên không ai đặt giá (hoàn cọc)
- **Tài khoản dùng:** `admin`, `minh`, `an` (`123456`).
- **7a. Huỷ phiên:**
  1. `admin` tại `/admin/phien`: tạo phiên cho *Lư hương đồng* (`MaVP = 5`), `giaKD = 3000000`, `batDau = hiện tại + 10 phút`, `ketThuc = hiện tại + 30 phút`.
  2. `minh` mở phiên đó và bấm **Đăng ký & Nộp cọc** (`300.000 ₫`, phương thức `Ví điện tử` / `VI_DIEN_TU`).
  3. `admin` tại `/admin/phien`, bấm **Huỷ phiên** ở dòng phiên vừa tạo.
  - **Kết quả mong đợi:** Hiện `Huỷ phiên thành công! Tiền cọc đã được hoàn và vật phẩm đã sẵn sàng lại.`; DB: `PhienDauGia.TrangThai = 'DA_HUY'`, **không** tạo `KetQua`/`DonHang`, cọc `minh` chuyển `DA_HOAN`, `VatPham #5` quay về `SAN_SANG`.
- **7b. Phiên không ai đặt giá:**
  1. `admin` tạo phiên cho *Tượng gỗ Di Lặc* (`MaVP = 6`), `giaKD = 8000000`, `batDau = hiện tại - 1 phút`, `ketThuc = hiện tại + 5 phút`.
  2. `an` mở phiên và bấm **Đăng ký & Nộp cọc** (`800.000 ₫`), **không ai đặt giá**.
  3. Chờ hết giờ (trên DB test rút ngắn `KetThuc` để scheduler chốt ngay).
  - **Kết quả mong đợi:** DB: `PhienDauGia.TrangThai = 'DA_KET_THUC'`, `KetQua.MaNguoiThang = NULL`, `GiaChot = NULL`, **không** sinh `DonHang`, cọc `an` chuyển `DA_HOAN`, `VatPham #6` quay về `SAN_SANG`.

### Luồng 8 — Người thắng thanh toán phần còn lại & tự động huỷ đơn quá hạn 48 giờ
- **Tài khoản dùng:** `lan` (8a), `minh` / dữ liệu test quá hạn (8b).
- **8a. Thanh toán phần còn lại:**
  1. `lan` vào `/toi/don-hang`, kiểm tra dòng đơn mới tạo ở Luồng 6 (`Tổng: 13.000.000 ₫`, `Đã cọc: 1.000.000 ₫`, `Còn phải trả: 12.000.000 ₫`).
  2. Chọn phương thức `Chuyển khoản` (`CHUYEN_KHOAN`), bấm **Thanh toán**.
  - **Kết quả mong đợi:** Hiện `Thanh toán đơn hàng thành công!`; DB: thêm `ThanhToan` với `SoTien = 12000000`, `TrangThai = 'THANH_CONG'`, `MaDH = {MaDH}`; `DonHang.TrangThai = 'DA_THANH_TOAN'`; trên giao diện `Còn phải trả` chuyển thành **`0 ₫`**.
- **8b. Quá hạn thanh toán (mặc định `48` giờ, cấu hình qua `app.order-payment-timeout-hours`):**
  1. Trên **`DauGiaDoCo_Test`**, đặt một đơn thử (ví dụ `MaDH = 2`) về `TrangThai = 'CHO_THANH_TOAN'` và `TaoLuc = DATEADD(HOUR, -49, SYSDATETIME())`.
  2. Chờ scheduler 5 giây gọi `usp_HuyDonQuaHan`.
  3. Đăng nhập `minh`, mở `/toi/don-hang`.
  - **Kết quả mong đợi:** DB: `DonHang.TrangThai = 'DA_HUY'`, tiền cọc (`ThanhToan.MaDK = 5`) giữ nguyên `THANH_CONG` (**không hoàn cọc**), vật phẩm liên quan (`MaVP = 4`) trở về `SAN_SANG`, doanh thu `sumDoanhThu()` loại trừ đơn `DA_HUY`; giao diện hiện: `Đơn hàng đã bị huỷ do quá hạn thanh toán. Tiền cọc không được hoàn lại.`.

### Luồng 9 — Đóng gói, giao hàng, xác nhận nhận hàng & đánh giá 1–5 sao
- **Tài khoản dùng:** `donggoi`, `vanchuyen`, `lan`, `cskh` (`123456`).
- **Các bước:**
  1. Đăng nhập `donggoi`, vào `/admin/don-hang`, bấm **Xác nhận đóng gói** ở đơn của `lan`.
  2. Đăng nhập `vanchuyen`, vào `/admin/don-hang`, nhập `Đơn vị vận chuyển = GHN`, `Mã vận đơn = GHN202601`, bấm **Giao hàng**.
  3. Đăng nhập `lan`, vào `/toi/don-hang`, bấm **Xác nhận đã nhận hàng**.
  4. `lan` chọn `5` sao, nhập nhận xét `Rất đẹp, giao nhanh`, bấm **Gửi đánh giá**.
  5. Thử gửi POST `/toi/don-hang/{MaDH}/danh-gia` lần thứ 2.
  6. Đăng nhập `cskh`, vào `/admin/danh-gia`.
- **Kết quả mong đợi:**
  - Bước 1: Hiện `Đã xác nhận đóng gói đơn hàng #{MaDH}.`; DB: `DonHang.TrangThai = 'DA_DONG_GOI'`.
  - Bước 2: Hiện `Đã chuyển sang trạng thái Đang giao cho đơn hàng #{MaDH}.`; DB: `DonHang.TrangThai = 'DANG_GIAO'`, `DonViVC = 'GHN'`, `MaVanDon = 'GHN202601'`.
  - Bước 3: Hiện `Xác nhận đã nhận hàng thành công. Bạn có thể đánh giá đơn hàng!`; DB: `DonHang.TrangThai = 'HOAN_TAT'`.
  - Bước 4: Hiện `Cảm ơn bạn đã đánh giá đơn hàng!`; DB: thêm 1 dòng `DanhGia` (`SoSao = 5`).
  - Bước 5: Hiện lỗi `Đơn hàng này đã được đánh giá rồi.` (chặn bởi cả service lẫn `UNIQUE(MaDH)`).
  - Bước 6: `cskh` nhìn thấy đánh giá `Rất đẹp, giao nhanh` tại `/admin/danh-gia`.

### Luồng 10 — Phân quyền, chặn IDOR & chỉ quản trị viên thấy doanh thu
- **Tài khoản dùng:** `an` (`USER`), `cskh` (`CSKH`), `minh` (`USER`), `admin` (`QUAN_TRI`) — mật khẩu `123456`.
- **Các bước:**
  1. `an` truy cập `/admin/phien`.
  2. `cskh` truy cập `/admin/nhan-vien`, sau đó truy cập `/admin`.
  3. `admin` truy cập `/admin`.
  4. `minh` gửi POST thử vào đơn hàng của `lan` (`thanh-toan`, `nhan-hang`, `danh-gia`).
- **Kết quả mong đợi:**
  - Bước 1: **HTTP `403`** — trang `403 — Không có quyền truy cập`.
  - Bước 2: `/admin/nhan-vien` trả **HTTP `403`**; `/admin` trả **HTTP `200`** và **không** hiển thị thẻ `Doanh thu đã thanh toán` (bị chặn từ server).
  - Bước 3: `/admin` trả **HTTP `200`** và hiển thị đầy đủ thẻ `Doanh thu đã thanh toán`.
  - Bước 4: Cả 3 thao tác IDOR đều bị từ chối:
    - `thanh-toan` → `Đơn không phải của bạn hoặc không chờ thanh toán`
    - `nhan-hang` → `Đơn không phải của bạn hoặc chưa giao`
    - `danh-gia` → `Bạn không có quyền đánh giá đơn hàng này.`
