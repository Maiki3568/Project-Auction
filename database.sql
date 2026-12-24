/* HỆ THỐNG ĐẤU GIÁ ĐỒ CỔ - SQL Server 2019+
   CẢNH BÁO: script XOÁ database DauGiaDoCo cũ rồi tạo lại (dùng để reset demo). */
USE master;
GO
IF DB_ID(N'DauGiaDoCo') IS NOT NULL
BEGIN
  ALTER DATABASE DauGiaDoCo SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
  DROP DATABASE DauGiaDoCo;
END
GO
CREATE DATABASE DauGiaDoCo;
GO
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'daugia')
  CREATE LOGIN daugia WITH PASSWORD = 'DauGia@123';
GO
USE DauGiaDoCo;
GO
CREATE USER daugia FOR LOGIN daugia;
ALTER ROLE db_owner ADD MEMBER daugia;
GO
SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

/* ===== BẢNG ===== */
CREATE TABLE NguoiDung (
  MaND INT IDENTITY PRIMARY KEY,
  TenDN VARCHAR(50) NOT NULL UNIQUE,
  MatKhau VARCHAR(100) NOT NULL,
  Email VARCHAR(100) NOT NULL UNIQUE,
  HoTen NVARCHAR(100) NOT NULL,
  SDT VARCHAR(15) NOT NULL,
  DiaChi NVARCHAR(255) NOT NULL
);
CREATE TABLE NhanVien (
  MaNV INT IDENTITY PRIMARY KEY,
  HoTen NVARCHAR(100) NOT NULL,
  TaiKhoan VARCHAR(50) NOT NULL UNIQUE,
  MatKhau VARCHAR(100) NOT NULL,
  ChucVu VARCHAR(20) NOT NULL
    CHECK (ChucVu IN ('QUAN_TRI','DUYET','GIAM_DINH','DONG_GOI','VAN_CHUYEN','CSKH'))
);
CREATE TABLE DanhMuc (
  MaDM INT IDENTITY PRIMARY KEY,
  TenDM NVARCHAR(100) NOT NULL UNIQUE,
  MoTa NVARCHAR(500) NULL,
  MaCha INT NULL REFERENCES DanhMuc(MaDM),
  CONSTRAINT CK_DM_Cha CHECK (MaCha IS NULL OR MaCha <> MaDM)
);
CREATE TABLE VatPham (
  MaVP INT IDENTITY PRIMARY KEY,
  TenVP NVARCHAR(150) NOT NULL,
  MoTa NVARCHAR(1000) NULL,
  NienDai NVARCHAR(100) NULL,
  TinhTrang NVARCHAR(255) NULL,
  MaDM INT NOT NULL REFERENCES DanhMuc(MaDM),
  MaNVDuyet INT NULL REFERENCES NhanVien(MaNV),
  TrangThai VARCHAR(20) NOT NULL DEFAULT 'CHO_DUYET'
    CHECK (TrangThai IN ('CHO_DUYET','SAN_SANG','DANG_DAU_GIA','DA_BAN')),
  CONSTRAINT CK_VP_Duyet CHECK (
    (TrangThai = 'CHO_DUYET' AND MaNVDuyet IS NULL) OR
    (TrangThai <> 'CHO_DUYET' AND MaNVDuyet IS NOT NULL))
);
CREATE TABLE HinhAnh (
  MaHA INT IDENTITY PRIMARY KEY,
  MaVP INT NOT NULL REFERENCES VatPham(MaVP),
  DuongDan VARCHAR(500) NOT NULL
);
CREATE TABLE PhienDauGia (
  MaPhien INT IDENTITY PRIMARY KEY,
  MaVP INT NOT NULL REFERENCES VatPham(MaVP),
  GiaKD DECIMAL(18,0) NOT NULL CHECK (GiaKD > 0),
  GiaHT DECIMAL(18,0) NOT NULL,
  BatDau DATETIME2(0) NOT NULL,
  KetThuc DATETIME2(0) NOT NULL,
  TrangThai VARCHAR(20) NOT NULL DEFAULT 'CHUA_DIEN_RA'
    CHECK (TrangThai IN ('CHUA_DIEN_RA','DANG_DIEN_RA','DA_KET_THUC','DA_HUY')),
  CONSTRAINT CK_Phien_Gio CHECK (KetThuc > BatDau),
  CONSTRAINT CK_Phien_Gia CHECK (GiaHT >= GiaKD)
);
/* Mỗi vật phẩm tối đa 1 phiên chưa kết thúc */
CREATE UNIQUE INDEX UX_Phien_Mo ON PhienDauGia(MaVP)
  WHERE TrangThai IN ('CHUA_DIEN_RA','DANG_DIEN_RA');
CREATE TABLE DangKy (
  MaDK INT IDENTITY PRIMARY KEY,
  MaND INT NOT NULL REFERENCES NguoiDung(MaND),
  MaPhien INT NOT NULL REFERENCES PhienDauGia(MaPhien),
  ThoiDiem DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
  TienCoc DECIMAL(18,0) NOT NULL CHECK (TienCoc > 0),
  CONSTRAINT UQ_DK UNIQUE (MaND, MaPhien)
);
CREATE TABLE LuotDatGia (
  MaLuot INT IDENTITY PRIMARY KEY,
  MaDK INT NOT NULL REFERENCES DangKy(MaDK),
  SoTien DECIMAL(18,0) NOT NULL CHECK (SoTien > 0),
  ThoiDiem DATETIME2(3) NOT NULL DEFAULT SYSDATETIME()
);
CREATE TABLE KetQua (
  MaKQ INT IDENTITY PRIMARY KEY,
  MaPhien INT NOT NULL UNIQUE REFERENCES PhienDauGia(MaPhien),
  MaNguoiThang INT NULL REFERENCES NguoiDung(MaND),
  GiaChot DECIMAL(18,0) NULL,
  CONSTRAINT UQ_KQ_Thang UNIQUE (MaKQ, MaNguoiThang),
  CONSTRAINT CK_KQ CHECK (
    (MaNguoiThang IS NULL AND GiaChot IS NULL) OR
    (MaNguoiThang IS NOT NULL AND GiaChot IS NOT NULL))
);
CREATE TABLE DonHang (
  MaDH INT IDENTITY PRIMARY KEY,
  MaKQ INT NOT NULL UNIQUE,
  MaNguoiMua INT NOT NULL,
  TongTien DECIMAL(18,0) NOT NULL CHECK (TongTien > 0),
  TrangThai VARCHAR(20) NOT NULL DEFAULT 'CHO_THANH_TOAN'
    CONSTRAINT CK_DH_TrangThai CHECK (TrangThai IN ('CHO_THANH_TOAN','DA_THANH_TOAN','DA_DONG_GOI','DANG_GIAO','HOAN_TAT','DA_HUY')),
  DonViVC NVARCHAR(100) NULL,
  MaVanDon VARCHAR(50) NULL,
  TaoLuc DATETIME2(0) NOT NULL CONSTRAINT DF_DH_TaoLuc DEFAULT SYSDATETIME(),
  /* Người mua bắt buộc là người thắng */
  CONSTRAINT FK_DH_KQ FOREIGN KEY (MaKQ, MaNguoiMua) REFERENCES KetQua(MaKQ, MaNguoiThang),
  CONSTRAINT UQ_DH_Mua UNIQUE (MaDH, MaNguoiMua),
  CONSTRAINT CK_DH_VC CHECK (TrangThai NOT IN ('DANG_GIAO','HOAN_TAT')
    OR (DonViVC IS NOT NULL AND MaVanDon IS NOT NULL))
);
CREATE TABLE ThanhToan (
  MaTT INT IDENTITY PRIMARY KEY,
  SoTien DECIMAL(18,0) NOT NULL CHECK (SoTien > 0),
  PhuongThuc VARCHAR(20) NOT NULL CHECK (PhuongThuc IN ('CHUYEN_KHOAN','THE','VI_DIEN_TU')),
  TrangThai VARCHAR(20) NOT NULL CHECK (TrangThai IN ('CHO_XU_LY','THANH_CONG','THAT_BAI','DA_HOAN')),
  MaDK INT NULL REFERENCES DangKy(MaDK),
  MaDH INT NULL REFERENCES DonHang(MaDH),
  ThoiDiem DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
  CONSTRAINT CK_TT_MotMuc CHECK (
    (MaDK IS NULL AND MaDH IS NOT NULL) OR (MaDK IS NOT NULL AND MaDH IS NULL))
);
CREATE UNIQUE INDEX UX_TT_DK_ThanhCong ON ThanhToan(MaDK)
  WHERE MaDK IS NOT NULL AND TrangThai = 'THANH_CONG';
CREATE UNIQUE INDEX UX_TT_DH_ThanhCong ON ThanhToan(MaDH)
  WHERE MaDH IS NOT NULL AND TrangThai = 'THANH_CONG';
CREATE TABLE DanhGia (
  MaDG INT IDENTITY PRIMARY KEY,
  MaDH INT NOT NULL UNIQUE,
  MaNguoiDG INT NOT NULL,
  SoSao TINYINT NOT NULL CHECK (SoSao BETWEEN 1 AND 5),
  NoiDung NVARCHAR(1000) NULL,
  /* Người đánh giá bắt buộc là người mua */
  CONSTRAINT FK_DG_DH FOREIGN KEY (MaDH, MaNguoiDG) REFERENCES DonHang(MaDH, MaNguoiMua)
);
GO

CREATE TRIGGER trg_DanhGia ON DanhGia AFTER INSERT, UPDATE AS
BEGIN
  SET NOCOUNT ON;
  IF EXISTS (SELECT 1 FROM inserted i JOIN DonHang h ON h.MaDH = i.MaDH WHERE h.TrangThai <> 'HOAN_TAT')
    THROW 50070, N'Chỉ được đánh giá khi đơn hàng đã hoàn tất', 1;
END
GO

/* ===== THỦ TỤC NGHIỆP VỤ ===== */
CREATE PROCEDURE usp_DuyetVatPham @vp INT, @nv INT AS
BEGIN
  SET NOCOUNT ON;
  IF NOT EXISTS (SELECT 1 FROM NhanVien WHERE MaNV = @nv AND ChucVu = 'DUYET')
    THROW 50001, N'Chỉ Người duyệt vật phẩm được duyệt', 1;
  UPDATE VatPham SET TrangThai = 'SAN_SANG', MaNVDuyet = @nv
    WHERE MaVP = @vp AND TrangThai = 'CHO_DUYET';
  IF @@ROWCOUNT = 0 THROW 50002, N'Vật phẩm không ở trạng thái Chờ duyệt', 1;
END
GO
CREATE PROCEDURE usp_TaoPhien @vp INT, @gia DECIMAL(18,0), @bd DATETIME2(0), @kt DATETIME2(0) AS
BEGIN
  SET NOCOUNT ON; SET XACT_ABORT ON;
  IF @gia <= 0 THROW 50010, N'Giá khởi điểm phải lớn hơn 0', 1;
  IF @kt <= @bd OR @kt <= SYSDATETIME() THROW 50011, N'Thời gian kết thúc không hợp lệ', 1;
  BEGIN TRAN;
    UPDATE VatPham SET TrangThai = 'DANG_DAU_GIA' WHERE MaVP = @vp AND TrangThai = 'SAN_SANG';
    IF @@ROWCOUNT = 0
      THROW 50012, N'Vật phẩm chưa sẵn sàng (chưa duyệt, đang đấu giá hoặc đã bán)', 1;
    DECLARE @tt VARCHAR(20) = CASE WHEN @bd <= SYSDATETIME() THEN 'DANG_DIEN_RA' ELSE 'CHUA_DIEN_RA' END;
    INSERT INTO PhienDauGia (MaVP, GiaKD, GiaHT, BatDau, KetThuc, TrangThai) VALUES (@vp, @gia, @gia, @bd, @kt, @tt);
  COMMIT;
END
GO
CREATE PROCEDURE usp_DangKy @nd INT, @phien INT, @pt VARCHAR(20) AS
BEGIN
  SET NOCOUNT ON; SET XACT_ABORT ON;
  DECLARE @gia DECIMAL(18,0), @coc DECIMAL(18,0), @dk INT;
  BEGIN TRAN;
    SELECT @gia = GiaKD FROM PhienDauGia WITH (UPDLOCK, HOLDLOCK)
      WHERE MaPhien = @phien AND TrangThai IN ('CHUA_DIEN_RA','DANG_DIEN_RA') AND KetThuc > SYSDATETIME();
    IF @gia IS NULL THROW 50020, N'Phiên không còn nhận đăng ký', 1;
    IF EXISTS (SELECT 1 FROM DangKy WHERE MaND = @nd AND MaPhien = @phien)
      THROW 50021, N'Bạn đã đăng ký phiên này rồi', 1;
    SET @coc = CEILING(@gia * 0.1);
    INSERT INTO DangKy (MaND, MaPhien, TienCoc) VALUES (@nd, @phien, @coc);
    SET @dk = SCOPE_IDENTITY();
    INSERT INTO ThanhToan (SoTien, PhuongThuc, TrangThai, MaDK) VALUES (@coc, @pt, 'THANH_CONG', @dk);
  COMMIT;
END
GO
CREATE PROCEDURE usp_DatGia @nd INT, @phien INT, @tien DECIMAL(18,0) AS
BEGIN
  SET NOCOUNT ON; SET XACT_ABORT ON;
  DECLARE @ht DECIMAL(18,0), @tt VARCHAR(20), @bd DATETIME2(0), @kt DATETIME2(0), @dk INT, @now DATETIME2(3);
  BEGIN TRAN;
    SELECT @ht = GiaHT, @tt = TrangThai, @bd = BatDau, @kt = KetThuc
      FROM PhienDauGia WITH (UPDLOCK, HOLDLOCK) WHERE MaPhien = @phien;
    SET @now = SYSDATETIME();
    IF @tt IS NULL OR @tt NOT IN ('CHUA_DIEN_RA','DANG_DIEN_RA') OR @now < @bd OR @now >= @kt
      THROW 50030, N'Phiên không ở trạng thái đang diễn ra', 1;
    SELECT @dk = d.MaDK FROM DangKy d
      JOIN ThanhToan t ON t.MaDK = d.MaDK AND t.TrangThai = 'THANH_CONG'
      WHERE d.MaND = @nd AND d.MaPhien = @phien;
    IF @dk IS NULL THROW 50031, N'Bạn chưa đăng ký hoặc chưa đặt cọc phiên này', 1;
    IF @tien IS NULL OR @tien <= @ht THROW 50032, N'Giá đặt phải cao hơn giá hiện tại', 1;
    INSERT INTO LuotDatGia (MaDK, SoTien) VALUES (@dk, @tien);
    UPDATE PhienDauGia SET GiaHT = @tien, TrangThai = 'DANG_DIEN_RA' WHERE MaPhien = @phien;
  COMMIT;
END
GO
CREATE PROCEDURE usp_ChotPhien @phien INT AS
BEGIN
  SET NOCOUNT ON; SET XACT_ABORT ON;
  DECLARE @vp INT, @win INT, @gia DECIMAL(18,0), @kq INT;
  BEGIN TRAN;
    SELECT @vp = MaVP FROM PhienDauGia WITH (UPDLOCK, HOLDLOCK)
      WHERE MaPhien = @phien AND TrangThai IN ('CHUA_DIEN_RA','DANG_DIEN_RA') AND KetThuc <= SYSDATETIME();
    IF @vp IS NOT NULL
    BEGIN
      UPDATE PhienDauGia SET TrangThai = 'DA_KET_THUC' WHERE MaPhien = @phien;
      SELECT TOP 1 @win = d.MaND, @gia = l.SoTien
        FROM LuotDatGia l JOIN DangKy d ON d.MaDK = l.MaDK
        WHERE d.MaPhien = @phien ORDER BY l.SoTien DESC, l.ThoiDiem ASC, l.MaLuot ASC;
      INSERT INTO KetQua (MaPhien, MaNguoiThang, GiaChot) VALUES (@phien, @win, @gia);
      SET @kq = SCOPE_IDENTITY();
      IF @win IS NOT NULL
      BEGIN
        INSERT INTO DonHang (MaKQ, MaNguoiMua, TongTien) VALUES (@kq, @win, @gia);
        UPDATE VatPham SET TrangThai = 'DA_BAN' WHERE MaVP = @vp;
      END
      ELSE
        UPDATE VatPham SET TrangThai = 'SAN_SANG' WHERE MaVP = @vp;
      /* Hoàn cọc người không thắng */
      UPDATE t SET TrangThai = 'DA_HOAN'
        FROM ThanhToan t JOIN DangKy d ON d.MaDK = t.MaDK
        WHERE d.MaPhien = @phien AND t.TrangThai = 'THANH_CONG' AND (@win IS NULL OR d.MaND <> @win);
    END
  COMMIT;
END
GO
CREATE PROCEDURE usp_CapNhatPhien AS
BEGIN
  SET NOCOUNT ON;
  UPDATE PhienDauGia SET TrangThai = 'DANG_DIEN_RA'
    WHERE TrangThai = 'CHUA_DIEN_RA' AND BatDau <= SYSDATETIME() AND KetThuc > SYSDATETIME();
  DECLARE @id INT = 0;
  WHILE 1 = 1
  BEGIN
    SELECT @id = MIN(MaPhien) FROM PhienDauGia
      WHERE MaPhien > @id AND TrangThai IN ('CHUA_DIEN_RA','DANG_DIEN_RA') AND KetThuc <= SYSDATETIME();
    IF @id IS NULL BREAK;
    EXEC usp_ChotPhien @id;
  END
END
GO
CREATE PROCEDURE usp_HuyPhien @phien INT AS
BEGIN
  SET NOCOUNT ON; SET XACT_ABORT ON;
  DECLARE @vp INT;
  BEGIN TRAN;
    SELECT @vp = MaVP FROM PhienDauGia WITH (UPDLOCK, HOLDLOCK)
      WHERE MaPhien = @phien AND TrangThai IN ('CHUA_DIEN_RA','DANG_DIEN_RA') AND KetThuc > SYSDATETIME();
    IF @vp IS NULL THROW 50040, N'Không thể huỷ phiên đã kết thúc hoặc đã huỷ', 1;
    UPDATE PhienDauGia SET TrangThai = 'DA_HUY' WHERE MaPhien = @phien;
    UPDATE VatPham SET TrangThai = 'SAN_SANG' WHERE MaVP = @vp;
    UPDATE t SET TrangThai = 'DA_HOAN'
      FROM ThanhToan t JOIN DangKy d ON d.MaDK = t.MaDK
      WHERE d.MaPhien = @phien AND t.TrangThai = 'THANH_CONG';
  COMMIT;
END
GO
CREATE PROCEDURE usp_ThanhToanDon @nd INT, @dh INT, @pt VARCHAR(20) AS
BEGIN
  SET NOCOUNT ON; SET XACT_ABORT ON;
  DECLARE @con DECIMAL(18,0);
  BEGIN TRAN;
    SELECT @con = h.TongTien - d.TienCoc
      FROM DonHang h WITH (UPDLOCK, HOLDLOCK)
      JOIN KetQua k ON k.MaKQ = h.MaKQ
      JOIN DangKy d ON d.MaPhien = k.MaPhien AND d.MaND = h.MaNguoiMua
      WHERE h.MaDH = @dh AND h.MaNguoiMua = @nd AND h.TrangThai = 'CHO_THANH_TOAN';
    IF @con IS NULL THROW 50050, N'Đơn không phải của bạn hoặc không chờ thanh toán', 1;
    INSERT INTO ThanhToan (SoTien, PhuongThuc, TrangThai, MaDH) VALUES (@con, @pt, 'THANH_CONG', @dh);
    UPDATE DonHang SET TrangThai = 'DA_THANH_TOAN' WHERE MaDH = @dh;
  COMMIT;
END
GO
CREATE PROCEDURE usp_DongGoi @nv INT, @dh INT AS
BEGIN
  SET NOCOUNT ON;
  IF NOT EXISTS (SELECT 1 FROM NhanVien WHERE MaNV = @nv AND ChucVu = 'DONG_GOI')
    THROW 50060, N'Chỉ Nhân viên đóng gói được thực hiện', 1;
  UPDATE DonHang SET TrangThai = 'DA_DONG_GOI' WHERE MaDH = @dh AND TrangThai = 'DA_THANH_TOAN';
  IF @@ROWCOUNT = 0 THROW 50061, N'Đơn chưa thanh toán hoặc đã đóng gói', 1;
END
GO
CREATE PROCEDURE usp_GiaoHang @nv INT, @dh INT, @dv NVARCHAR(100), @mvd VARCHAR(50) AS
BEGIN
  SET NOCOUNT ON;
  IF NOT EXISTS (SELECT 1 FROM NhanVien WHERE MaNV = @nv AND ChucVu = 'VAN_CHUYEN')
    THROW 50062, N'Chỉ Nhân viên vận chuyển được thực hiện', 1;
  IF ISNULL(@dv, N'') = N'' OR ISNULL(@mvd, '') = ''
    THROW 50063, N'Phải nhập đơn vị vận chuyển và mã vận đơn', 1;
  UPDATE DonHang SET TrangThai = 'DANG_GIAO', DonViVC = @dv, MaVanDon = @mvd
    WHERE MaDH = @dh AND TrangThai = 'DA_DONG_GOI';
  IF @@ROWCOUNT = 0 THROW 50064, N'Đơn chưa được đóng gói', 1;
END
GO
CREATE PROCEDURE usp_NhanHang @nd INT, @dh INT AS
BEGIN
  SET NOCOUNT ON;
  UPDATE DonHang SET TrangThai = 'HOAN_TAT'
    WHERE MaDH = @dh AND MaNguoiMua = @nd AND TrangThai = 'DANG_GIAO';
  IF @@ROWCOUNT = 0 THROW 50065, N'Đơn không phải của bạn hoặc chưa giao', 1;
END
GO
CREATE PROCEDURE usp_HuyDonQuaHan @gio INT = 48 AS
BEGIN
  SET NOCOUNT ON; SET XACT_ABORT ON;
  IF @gio IS NULL OR @gio <= 0 THROW 50082, N'Số giờ quá hạn không hợp lệ', 1;
  BEGIN TRAN;
    DECLARE @expired TABLE (MaDH INT PRIMARY KEY, MaVP INT);
    INSERT INTO @expired (MaDH, MaVP)
      SELECT h.MaDH, p.MaVP
      FROM DonHang h WITH (UPDLOCK, HOLDLOCK)
      JOIN KetQua k ON k.MaKQ = h.MaKQ
      JOIN PhienDauGia p ON p.MaPhien = k.MaPhien
      WHERE h.TrangThai = 'CHO_THANH_TOAN'
        AND DATEADD(HOUR, @gio, h.TaoLuc) <= SYSDATETIME();

    IF EXISTS (SELECT 1 FROM @expired)
    BEGIN
      UPDATE h SET TrangThai = 'DA_HUY'
        FROM DonHang h JOIN @expired e ON e.MaDH = h.MaDH;
      /* Không hoàn cọc của người thắng; trả vật phẩm về SAN_SANG nếu đang DA_BAN và không có phiên mở */
      UPDATE v SET TrangThai = 'SAN_SANG'
        FROM VatPham v
        WHERE v.TrangThai = 'DA_BAN'
          AND v.MaVP IN (SELECT DISTINCT MaVP FROM @expired)
          AND NOT EXISTS (
            SELECT 1 FROM PhienDauGia p2
            WHERE p2.MaVP = v.MaVP AND p2.TrangThai IN ('CHUA_DIEN_RA','DANG_DIEN_RA')
          );
    END
  COMMIT;
END
GO

/* ===== DỮ LIỆU DEMO (mật khẩu tất cả: 123456) ===== */
DECLARE @h VARCHAR(100) = '$2a$10$XcElTN3HG6w.9fr1qEkDrewkgoSUV2fT0OADI5UR1BpFXnuFeRksy';
DECLARE @n DATETIME2(0) = SYSDATETIME();

INSERT INTO NhanVien (HoTen, TaiKhoan, MatKhau, ChucVu) VALUES
 (N'Trần Quản Trị','admin',@h,'QUAN_TRI'), (N'Lê Văn Duyệt','duyet',@h,'DUYET'),
 (N'Phạm Giám Định','giamdinh',@h,'GIAM_DINH'), (N'Vũ Đóng Gói','donggoi',@h,'DONG_GOI'),
 (N'Đỗ Vận Chuyển','vanchuyen',@h,'VAN_CHUYEN'), (N'Ngô Chăm Sóc','cskh',@h,'CSKH');

INSERT INTO NguoiDung (TenDN, MatKhau, Email, HoTen, SDT, DiaChi) VALUES
 ('an',@h,'an@demo.vn',N'Nguyễn Văn An','0900000001',N'Hà Nội'),
 ('minh',@h,'minh@demo.vn',N'Trần Quang Minh','0900000002',N'Đà Nẵng'),
 ('hoa',@h,'hoa@demo.vn',N'Lê Thị Hoa','0900000003',N'TP. Hồ Chí Minh');

INSERT INTO DanhMuc (TenDM, MoTa, MaCha) VALUES
 (N'Gốm sứ',N'Đồ gốm, đồ sứ cổ',NULL), (N'Đồ gỗ',NULL,NULL), (N'Tranh cổ',NULL,NULL),
 (N'Đồ đồng',NULL,NULL), (N'Bình gốm',N'Danh mục con của Gốm sứ',1);

INSERT INTO VatPham (TenVP, MoTa, NienDai, TinhTrang, MaDM, MaNVDuyet, TrangThai) VALUES
 (N'Bình gốm hoa lam',N'Bình vẽ hoa sen',N'Thế kỷ 18',N'Tốt',5,NULL,'CHO_DUYET'),
 (N'Tranh sơn mài phố cổ',NULL,N'Đầu thế kỷ 20',N'Khá',3,2,'DANG_DAU_GIA'),
 (N'Tủ gỗ gụ',NULL,N'Thế kỷ 19',N'Tốt',2,2,'DA_BAN'),
 (N'Đĩa sứ men ngọc',NULL,N'Thế kỷ 17',N'Sứt nhẹ',1,2,'DA_BAN'),
 (N'Lư hương đồng',NULL,N'Thế kỷ 19',N'Tốt',4,2,'SAN_SANG'),
 (N'Tượng gỗ Di Lặc',NULL,N'Đầu thế kỷ 20',N'Tốt',2,2,'SAN_SANG');

INSERT INTO HinhAnh (MaVP, DuongDan) VALUES
 (1,'/img/binh-gom-hoa-lam.jpg'), (2,'/img/tranh-son-mai-pho-co.jpg'), (3,'/img/tu-go-gu.jpg'),
 (4,'/img/dia-su-men-ngoc.jpg'), (5,'/img/lu-huong-dong.jpg'), (6,'/img/tuong-go-di-lac.jpg');

INSERT INTO PhienDauGia (MaVP, GiaKD, GiaHT, BatDau, KetThuc, TrangThai) VALUES
 (2,20000000,22000000,DATEADD(HOUR,-1,@n),DATEADD(DAY,30,@n),'DANG_DIEN_RA'),
 (3,12000000,15500000,DATEADD(DAY,-10,@n),DATEADD(DAY,-9,@n),'DA_KET_THUC'),
 (4,5000000,6000000,DATEADD(DAY,-5,@n),DATEADD(DAY,-4,@n),'DA_KET_THUC'),
 (5,3000000,3000000,DATEADD(DAY,-3,@n),DATEADD(DAY,-2,@n),'DA_KET_THUC'),
 (6,8000000,8000000,DATEADD(DAY,-2,@n),DATEADD(DAY,5,@n),'DA_HUY');

INSERT INTO DangKy (MaND, MaPhien, ThoiDiem, TienCoc) VALUES
 (2,1,DATEADD(HOUR,-2,@n),2000000), (3,1,DATEADD(HOUR,-2,@n),2000000),
 (1,2,DATEADD(DAY,-11,@n),1200000), (2,2,DATEADD(DAY,-11,@n),1200000),
 (2,3,DATEADD(DAY,-6,@n),500000),   (1,5,DATEADD(DAY,-3,@n),800000);

INSERT INTO LuotDatGia (MaDK, SoTien, ThoiDiem) VALUES
 (1,21000000,DATEADD(MINUTE,-30,@n)), (2,22000000,DATEADD(MINUTE,-20,@n)),
 (3,13000000,DATEADD(MINUTE,-14000,@n)), (4,14000000,DATEADD(MINUTE,-13900,@n)),
 (3,15500000,DATEADD(MINUTE,-13800,@n)), (5,6000000,DATEADD(MINUTE,-6500,@n));

INSERT INTO KetQua (MaPhien, MaNguoiThang, GiaChot) VALUES (2,1,15500000), (3,2,6000000), (4,NULL,NULL);

INSERT INTO DonHang (MaKQ, MaNguoiMua, TongTien, TrangThai, DonViVC, MaVanDon) VALUES
 (1,1,15500000,'HOAN_TAT',N'Giao Hàng Nhanh','GHN000001'),
 (2,2,6000000,'DA_THANH_TOAN',NULL,NULL);

INSERT INTO ThanhToan (SoTien, PhuongThuc, TrangThai, MaDK, MaDH) VALUES
 (2000000,'THE','THANH_CONG',1,NULL), (2000000,'THE','THANH_CONG',2,NULL),
 (1200000,'THE','THANH_CONG',3,NULL), (1200000,'THE','DA_HOAN',4,NULL),
 (500000,'THE','THANH_CONG',5,NULL),  (800000,'THE','DA_HOAN',6,NULL),
 (14300000,'CHUYEN_KHOAN','THANH_CONG',NULL,1), (5500000,'CHUYEN_KHOAN','THANH_CONG',NULL,2);
GO
PRINT N'Tạo CSDL DauGiaDoCo thành công.';
GO
