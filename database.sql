USE [master]
GO
IF DB_ID(N'DauGiaDoCo') IS NOT NULL
BEGIN
    ALTER DATABASE [DauGiaDoCo] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE [DauGiaDoCo];
END
GO
/****** Object:  Database [DauGiaDoCo]    Script Date: 12/31/2026 11:59:30 AM ******/
CREATE DATABASE [DauGiaDoCo]
 CONTAINMENT = NONE
 ON  PRIMARY 
( NAME = N'DauGiaDoCo', FILENAME = N'C:\Program Files\Microsoft SQL Server\MSSQL16.SQLEXPRESS\MSSQL\DATA\DauGiaDoCo.mdf' , SIZE = 8192KB , MAXSIZE = UNLIMITED, FILEGROWTH = 65536KB )
 LOG ON 
( NAME = N'DauGiaDoCo_log', FILENAME = N'C:\Program Files\Microsoft SQL Server\MSSQL16.SQLEXPRESS\MSSQL\DATA\DauGiaDoCo_log.ldf' , SIZE = 8192KB , MAXSIZE = 2048GB , FILEGROWTH = 65536KB )
 WITH CATALOG_COLLATION = DATABASE_DEFAULT, LEDGER = OFF
GO
ALTER DATABASE [DauGiaDoCo] SET COMPATIBILITY_LEVEL = 160
GO
IF (1 = FULLTEXTSERVICEPROPERTY('IsFullTextInstalled'))
begin
EXEC [DauGiaDoCo].[dbo].[sp_fulltext_database] @action = 'enable'
end
GO
ALTER DATABASE [DauGiaDoCo] SET ANSI_NULL_DEFAULT OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET ANSI_NULLS OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET ANSI_PADDING OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET ANSI_WARNINGS OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET ARITHABORT OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET AUTO_CLOSE ON 
GO
ALTER DATABASE [DauGiaDoCo] SET AUTO_SHRINK OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET AUTO_UPDATE_STATISTICS ON 
GO
ALTER DATABASE [DauGiaDoCo] SET CURSOR_CLOSE_ON_COMMIT OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET CURSOR_DEFAULT  GLOBAL 
GO
ALTER DATABASE [DauGiaDoCo] SET CONCAT_NULL_YIELDS_NULL OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET NUMERIC_ROUNDABORT OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET QUOTED_IDENTIFIER OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET RECURSIVE_TRIGGERS OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET  ENABLE_BROKER 
GO
ALTER DATABASE [DauGiaDoCo] SET AUTO_UPDATE_STATISTICS_ASYNC OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET DATE_CORRELATION_OPTIMIZATION OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET TRUSTWORTHY OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET ALLOW_SNAPSHOT_ISOLATION OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET PARAMETERIZATION SIMPLE 
GO
ALTER DATABASE [DauGiaDoCo] SET READ_COMMITTED_SNAPSHOT OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET HONOR_BROKER_PRIORITY OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET RECOVERY SIMPLE 
GO
ALTER DATABASE [DauGiaDoCo] SET  MULTI_USER 
GO
ALTER DATABASE [DauGiaDoCo] SET PAGE_VERIFY CHECKSUM  
GO
ALTER DATABASE [DauGiaDoCo] SET DB_CHAINING OFF 
GO
ALTER DATABASE [DauGiaDoCo] SET FILESTREAM( NON_TRANSACTED_ACCESS = OFF ) 
GO
ALTER DATABASE [DauGiaDoCo] SET TARGET_RECOVERY_TIME = 60 SECONDS 
GO
ALTER DATABASE [DauGiaDoCo] SET DELAYED_DURABILITY = DISABLED 
GO
ALTER DATABASE [DauGiaDoCo] SET ACCELERATED_DATABASE_RECOVERY = OFF  
GO
ALTER DATABASE [DauGiaDoCo] SET QUERY_STORE = ON
GO
ALTER DATABASE [DauGiaDoCo] SET QUERY_STORE (OPERATION_MODE = READ_WRITE, CLEANUP_POLICY = (STALE_QUERY_THRESHOLD_DAYS = 30), DATA_FLUSH_INTERVAL_SECONDS = 900, INTERVAL_LENGTH_MINUTES = 60, MAX_STORAGE_SIZE_MB = 1000, QUERY_CAPTURE_MODE = AUTO, SIZE_BASED_CLEANUP_MODE = AUTO, MAX_PLANS_PER_QUERY = 200, WAIT_STATS_CAPTURE_MODE = ON)
GO
USE [DauGiaDoCo]
GO
/****** Object:  User [daugia]    Script Date: 12/31/2026 11:59:32 AM ******/
CREATE USER [daugia] FOR LOGIN [daugia] WITH DEFAULT_SCHEMA=[dbo]
GO
ALTER ROLE [db_owner] ADD MEMBER [daugia]
GO
/****** Object:  Table [dbo].[DangKy]    Script Date: 12/31/2026 11:59:32 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[DangKy](
	[MaDK] [int] IDENTITY(1,1) NOT NULL,
	[MaND] [int] NOT NULL,
	[MaPhien] [int] NOT NULL,
	[ThoiDiem] [datetime2](0) NOT NULL,
	[TienCoc] [decimal](18, 0) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[MaDK] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[DanhGia]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[DanhGia](
	[MaDG] [int] IDENTITY(1,1) NOT NULL,
	[MaDH] [int] NOT NULL,
	[MaNguoiDG] [int] NOT NULL,
	[SoSao] [tinyint] NOT NULL,
	[NoiDung] [nvarchar](1000) NULL,
PRIMARY KEY CLUSTERED 
(
	[MaDG] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[DanhMuc]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[DanhMuc](
	[MaDM] [int] IDENTITY(1,1) NOT NULL,
	[TenDM] [nvarchar](100) NOT NULL,
	[MoTa] [nvarchar](500) NULL,
	[MaCha] [int] NULL,
PRIMARY KEY CLUSTERED 
(
	[MaDM] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[DonHang]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[DonHang](
	[MaDH] [int] IDENTITY(1,1) NOT NULL,
	[MaKQ] [int] NOT NULL,
	[MaNguoiMua] [int] NOT NULL,
	[TongTien] [decimal](18, 0) NOT NULL,
	[TrangThai] [varchar](20) NOT NULL,
	[DonViVC] [nvarchar](100) NULL,
	[MaVanDon] [varchar](50) NULL,
	[TaoLuc] [datetime2](0) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[MaDH] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[HinhAnh]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[HinhAnh](
	[MaHA] [int] IDENTITY(1,1) NOT NULL,
	[MaVP] [int] NOT NULL,
	[DuongDan] [varchar](500) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[MaHA] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[KetQua]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[KetQua](
	[MaKQ] [int] IDENTITY(1,1) NOT NULL,
	[MaPhien] [int] NOT NULL,
	[MaNguoiThang] [int] NULL,
	[GiaChot] [decimal](18, 0) NULL,
PRIMARY KEY CLUSTERED 
(
	[MaKQ] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[LuotDatGia]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[LuotDatGia](
	[MaLuot] [int] IDENTITY(1,1) NOT NULL,
	[MaDK] [int] NOT NULL,
	[SoTien] [decimal](18, 0) NOT NULL,
	[ThoiDiem] [datetime2](3) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[MaLuot] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[NguoiDung]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[NguoiDung](
	[MaND] [int] IDENTITY(1,1) NOT NULL,
	[TenDN] [varchar](50) NOT NULL,
	[MatKhau] [varchar](100) NOT NULL,
	[Email] [varchar](100) NOT NULL,
	[HoTen] [nvarchar](100) NOT NULL,
	[SDT] [varchar](15) NOT NULL,
	[DiaChi] [nvarchar](255) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[MaND] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[NhanVien]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[NhanVien](
	[MaNV] [int] IDENTITY(1,1) NOT NULL,
	[HoTen] [nvarchar](100) NOT NULL,
	[TaiKhoan] [varchar](50) NOT NULL,
	[MatKhau] [varchar](100) NOT NULL,
	[ChucVu] [varchar](20) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[MaNV] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[PhienDauGia]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[PhienDauGia](
	[MaPhien] [int] IDENTITY(1,1) NOT NULL,
	[MaVP] [int] NOT NULL,
	[GiaKD] [decimal](18, 0) NOT NULL,
	[GiaHT] [decimal](18, 0) NOT NULL,
	[BatDau] [datetime2](0) NOT NULL,
	[KetThuc] [datetime2](0) NOT NULL,
	[TrangThai] [varchar](20) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[MaPhien] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[ThanhToan]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[ThanhToan](
	[MaTT] [int] IDENTITY(1,1) NOT NULL,
	[SoTien] [decimal](18, 0) NOT NULL,
	[PhuongThuc] [varchar](20) NOT NULL,
	[TrangThai] [varchar](20) NOT NULL,
	[MaDK] [int] NULL,
	[MaDH] [int] NULL,
	[ThoiDiem] [datetime2](0) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[MaTT] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
/****** Object:  Table [dbo].[VatPham]    Script Date: 12/31/2026 11:59:33 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE TABLE [dbo].[VatPham](
	[MaVP] [int] IDENTITY(1,1) NOT NULL,
	[TenVP] [nvarchar](150) NOT NULL,
	[MoTa] [nvarchar](1000) NULL,
	[NienDai] [nvarchar](100) NULL,
	[TinhTrang] [nvarchar](255) NULL,
	[MaDM] [int] NOT NULL,
	[MaNVDuyet] [int] NULL,
	[TrangThai] [varchar](20) NOT NULL,
PRIMARY KEY CLUSTERED 
(
	[MaVP] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
) ON [PRIMARY]
GO
SET IDENTITY_INSERT [dbo].[DangKy] ON 

INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (1, 2, 1, CAST(N'2026-12-30T17:20:57.0000000' AS DateTime2), CAST(2000000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (2, 3, 1, CAST(N'2026-12-30T17:20:57.0000000' AS DateTime2), CAST(2000000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (3, 1, 2, CAST(N'2026-12-19T19:20:57.0000000' AS DateTime2), CAST(1200000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (4, 2, 2, CAST(N'2026-12-19T19:20:57.0000000' AS DateTime2), CAST(1200000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (5, 2, 3, CAST(N'2026-12-24T19:20:57.0000000' AS DateTime2), CAST(500000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (6, 1, 5, CAST(N'2026-12-27T19:20:57.0000000' AS DateTime2), CAST(800000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (7, 1, 6, CAST(N'2026-12-30T15:20:57.0000000' AS DateTime2), CAST(1800000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (8, 3, 6, CAST(N'2026-12-30T16:20:57.0000000' AS DateTime2), CAST(1800000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (9, 2, 7, CAST(N'2026-12-30T15:20:57.0000000' AS DateTime2), CAST(1500000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (10, 1, 8, CAST(N'2026-12-30T17:20:57.0000000' AS DateTime2), CAST(900000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (11, 1, 9, CAST(N'2026-12-30T18:20:57.0000000' AS DateTime2), CAST(3500000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (12, 1, 11, CAST(N'2026-12-28T19:20:57.0000000' AS DateTime2), CAST(1400000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (13, 2, 11, CAST(N'2026-12-28T19:20:57.0000000' AS DateTime2), CAST(1400000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (14, 3, 12, CAST(N'2026-12-26T19:20:57.0000000' AS DateTime2), CAST(1100000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (15, 1, 10, CAST(N'2026-12-30T20:18:04.0000000' AS DateTime2), CAST(2500000 AS Decimal(18, 0)))
INSERT [dbo].[DangKy] ([MaDK], [MaND], [MaPhien], [ThoiDiem], [TienCoc]) VALUES (16, 1, 1, CAST(N'2026-12-30T20:18:50.0000000' AS DateTime2), CAST(2000000 AS Decimal(18, 0)))
SET IDENTITY_INSERT [dbo].[DangKy] OFF
GO
SET IDENTITY_INSERT [dbo].[DanhGia] ON 

INSERT [dbo].[DanhGia] ([MaDG], [MaDH], [MaNguoiDG], [SoSao], [NoiDung]) VALUES (1, 1, 1, 5, N'Tủ gỗ gụ đúng như mô tả giám định, đóng gói khung gỗ rất chắc chắn và giao đúng hẹn.')
SET IDENTITY_INSERT [dbo].[DanhGia] OFF
GO
SET IDENTITY_INSERT [dbo].[DanhMuc] ON 

INSERT [dbo].[DanhMuc] ([MaDM], [TenDM], [MoTa], [MaCha]) VALUES (1, N'Gốm sứ', N'Đồ gốm, đồ sứ cổ', NULL)
INSERT [dbo].[DanhMuc] ([MaDM], [TenDM], [MoTa], [MaCha]) VALUES (2, N'Đồ gỗ', N'Nội thất, điêu khắc gỗ quý', NULL)
INSERT [dbo].[DanhMuc] ([MaDM], [TenDM], [MoTa], [MaCha]) VALUES (3, N'Tranh cổ', N'Tranh sơn mài, thủy mặc, lụa cổ', NULL)
INSERT [dbo].[DanhMuc] ([MaDM], [TenDM], [MoTa], [MaCha]) VALUES (4, N'Đồ đồng', N'Lư hương, đỉnh đồng, tượng đồng cổ', NULL)
INSERT [dbo].[DanhMuc] ([MaDM], [TenDM], [MoTa], [MaCha]) VALUES (5, N'Bình gốm', N'Danh mục con của Gốm sứ', 1)
INSERT [dbo].[DanhMuc] ([MaDM], [TenDM], [MoTa], [MaCha]) VALUES (6, N'Trang sức & Ngọc cổ', N'Trâm cài, ngọc bội, trang sức cung đình', NULL)
INSERT [dbo].[DanhMuc] ([MaDM], [TenDM], [MoTa], [MaCha]) VALUES (7, N'Đồng hồ & Cơ khí cổ', N'Đồng hồ quả lắc, đồng hồ bỏ túi châu Âu', NULL)
INSERT [dbo].[DanhMuc] ([MaDM], [TenDM], [MoTa], [MaCha]) VALUES (8, N'Sách & Ấn phẩm cổ', N'Sắc phong, bản thảo, ấn triện cổ', NULL)
INSERT [dbo].[DanhMuc] ([MaDM], [TenDM], [MoTa], [MaCha]) VALUES (9, N'Sứ men rạn', N'Danh mục con của Gốm sứ', 1)
INSERT [dbo].[DanhMuc] ([MaDM], [TenDM], [MoTa], [MaCha]) VALUES (10, N'Tranh thủy mặc', N'Danh mục con của Tranh cổ', 3)
SET IDENTITY_INSERT [dbo].[DanhMuc] OFF
GO
SET IDENTITY_INSERT [dbo].[DonHang] ON 

INSERT [dbo].[DonHang] ([MaDH], [MaKQ], [MaNguoiMua], [TongTien], [TrangThai], [DonViVC], [MaVanDon], [TaoLuc]) VALUES (1, 1, 1, CAST(15500000 AS Decimal(18, 0)), N'HOAN_TAT', N'Giao Hàng Nhanh', N'GHN000001', CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[DonHang] ([MaDH], [MaKQ], [MaNguoiMua], [TongTien], [TrangThai], [DonViVC], [MaVanDon], [TaoLuc]) VALUES (2, 2, 2, CAST(6000000 AS Decimal(18, 0)), N'DA_THANH_TOAN', NULL, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[DonHang] ([MaDH], [MaKQ], [MaNguoiMua], [TongTien], [TrangThai], [DonViVC], [MaVanDon], [TaoLuc]) VALUES (3, 4, 2, CAST(16500000 AS Decimal(18, 0)), N'CHO_THANH_TOAN', NULL, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[DonHang] ([MaDH], [MaKQ], [MaNguoiMua], [TongTien], [TrangThai], [DonViVC], [MaVanDon], [TaoLuc]) VALUES (4, 5, 3, CAST(13000000 AS Decimal(18, 0)), N'DA_DONG_GOI', NULL, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[DonHang] ([MaDH], [MaKQ], [MaNguoiMua], [TongTien], [TrangThai], [DonViVC], [MaVanDon], [TaoLuc]) VALUES (5, 6, 3, CAST(21500000 AS Decimal(18, 0)), N'CHO_THANH_TOAN', NULL, NULL, CAST(N'2026-12-30T21:20:57.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[DonHang] OFF
GO
SET IDENTITY_INSERT [dbo].[HinhAnh] ON 

INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (1, 1, N'/img/binh-gom-hoa-lam.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (2, 1, N'/img/1.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (3, 2, N'/img/tranh-son-mai-pho-co.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (4, 2, N'/img/2.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (5, 2, N'/img/3.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (6, 3, N'/img/tu-go-gu.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (7, 4, N'/img/dia-su-men-ngoc.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (8, 5, N'/img/lu-huong-dong.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (9, 6, N'/img/tuong-go-di-lac.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (14, 9, N'/img/8.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (15, 10, N'/img/9.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (16, 10, N'/img/lu-huong-dong.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (19, 12, N'/img/11.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (22, 14, N'/img/13.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (24, 16, N'/img/3.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (25, 17, N'/img/1.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (26, 18, N'/img/9.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (27, 13, N'/img/12.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (28, 13, N'/img/14.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (29, 11, N'/img/10.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (30, 11, N'/img/15.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (31, 7, N'/img/4.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (32, 7, N'/img/5.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (33, 8, N'/img/6.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (34, 8, N'/img/7.jpg')
INSERT [dbo].[HinhAnh] ([MaHA], [MaVP], [DuongDan]) VALUES (35, 15, N'/img/16.jpg')
SET IDENTITY_INSERT [dbo].[HinhAnh] OFF
GO
SET IDENTITY_INSERT [dbo].[KetQua] ON 

INSERT [dbo].[KetQua] ([MaKQ], [MaPhien], [MaNguoiThang], [GiaChot]) VALUES (1, 2, 1, CAST(15500000 AS Decimal(18, 0)))
INSERT [dbo].[KetQua] ([MaKQ], [MaPhien], [MaNguoiThang], [GiaChot]) VALUES (2, 3, 2, CAST(6000000 AS Decimal(18, 0)))
INSERT [dbo].[KetQua] ([MaKQ], [MaPhien], [MaNguoiThang], [GiaChot]) VALUES (3, 4, NULL, NULL)
INSERT [dbo].[KetQua] ([MaKQ], [MaPhien], [MaNguoiThang], [GiaChot]) VALUES (4, 11, 2, CAST(16500000 AS Decimal(18, 0)))
INSERT [dbo].[KetQua] ([MaKQ], [MaPhien], [MaNguoiThang], [GiaChot]) VALUES (5, 12, 3, CAST(13000000 AS Decimal(18, 0)))
INSERT [dbo].[KetQua] ([MaKQ], [MaPhien], [MaNguoiThang], [GiaChot]) VALUES (6, 6, 3, CAST(21500000 AS Decimal(18, 0)))
SET IDENTITY_INSERT [dbo].[KetQua] OFF
GO
SET IDENTITY_INSERT [dbo].[LuotDatGia] ON 

INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (1, 1, CAST(21000000 AS Decimal(18, 0)), CAST(N'2026-12-30T18:50:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (2, 2, CAST(22000000 AS Decimal(18, 0)), CAST(N'2026-12-30T19:00:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (3, 3, CAST(13000000 AS Decimal(18, 0)), CAST(N'2026-12-21T02:00:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (4, 4, CAST(14000000 AS Decimal(18, 0)), CAST(N'2026-12-21T03:40:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (5, 3, CAST(15500000 AS Decimal(18, 0)), CAST(N'2026-12-21T05:20:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (6, 5, CAST(6000000 AS Decimal(18, 0)), CAST(N'2026-12-26T07:00:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (7, 7, CAST(19500000 AS Decimal(18, 0)), CAST(N'2026-12-30T17:50:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (8, 8, CAST(21500000 AS Decimal(18, 0)), CAST(N'2026-12-30T18:35:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (9, 9, CAST(17500000 AS Decimal(18, 0)), CAST(N'2026-12-30T18:20:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (10, 10, CAST(10500000 AS Decimal(18, 0)), CAST(N'2026-12-30T19:05:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (11, 12, CAST(15500000 AS Decimal(18, 0)), CAST(N'2026-12-30T02:40:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (12, 13, CAST(16500000 AS Decimal(18, 0)), CAST(N'2026-12-30T04:20:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (13, 14, CAST(13000000 AS Decimal(18, 0)), CAST(N'2026-12-27T08:00:57.0000000' AS DateTime2))
INSERT [dbo].[LuotDatGia] ([MaLuot], [MaDK], [SoTien], [ThoiDiem]) VALUES (14, 16, CAST(22500000 AS Decimal(18, 0)), CAST(N'2026-12-30T20:19:27.7800000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[LuotDatGia] OFF
GO
SET IDENTITY_INSERT [dbo].[NguoiDung] ON 

INSERT [dbo].[NguoiDung] ([MaND], [TenDN], [MatKhau], [Email], [HoTen], [SDT], [DiaChi]) VALUES (1, N'an', N'$2a$10$XcElTN3HG6w.9fr1qEkDrewkgoSUV2fT0OADI5UR1BpFXnuFeRksy', N'an@demo.vn', N'Nguyễn Văn An', N'0900000001', N'Hà Nội')
INSERT [dbo].[NguoiDung] ([MaND], [TenDN], [MatKhau], [Email], [HoTen], [SDT], [DiaChi]) VALUES (2, N'minh', N'$2a$10$XcElTN3HG6w.9fr1qEkDrewkgoSUV2fT0OADI5UR1BpFXnuFeRksy', N'minh@demo.vn', N'Trần Quang Minh', N'0900000002', N'Đà Nẵng')
INSERT [dbo].[NguoiDung] ([MaND], [TenDN], [MatKhau], [Email], [HoTen], [SDT], [DiaChi]) VALUES (3, N'hoa', N'$2a$10$XcElTN3HG6w.9fr1qEkDrewkgoSUV2fT0OADI5UR1BpFXnuFeRksy', N'hoa@demo.vn', N'Lê Thị Hoa', N'0900000003', N'TP. Hồ Chí Minh')
INSERT [dbo].[NguoiDung] ([MaND], [TenDN], [MatKhau], [Email], [HoTen], [SDT], [DiaChi]) VALUES (4, N'customer', N'$2a$10$h4tr76QsAlOcuQh.Njn7feSjRfKzm4FK9m.HKoaR/Wl0IKl68/sEu', N'thulinh@gmail.com', N'Bùi Thu Linh', N'0123456789', N'Hải Phòng')
SET IDENTITY_INSERT [dbo].[NguoiDung] OFF
GO
SET IDENTITY_INSERT [dbo].[NhanVien] ON 

INSERT [dbo].[NhanVien] ([MaNV], [HoTen], [TaiKhoan], [MatKhau], [ChucVu]) VALUES (1, N'Trần Quản Trị', N'admin', N'$2a$10$XcElTN3HG6w.9fr1qEkDrewkgoSUV2fT0OADI5UR1BpFXnuFeRksy', N'QUAN_TRI')
INSERT [dbo].[NhanVien] ([MaNV], [HoTen], [TaiKhoan], [MatKhau], [ChucVu]) VALUES (2, N'Lê Văn Duyệt', N'duyet', N'$2a$10$XcElTN3HG6w.9fr1qEkDrewkgoSUV2fT0OADI5UR1BpFXnuFeRksy', N'DUYET')
INSERT [dbo].[NhanVien] ([MaNV], [HoTen], [TaiKhoan], [MatKhau], [ChucVu]) VALUES (3, N'Phạm Giám Định', N'giamdinh', N'$2a$10$XcElTN3HG6w.9fr1qEkDrewkgoSUV2fT0OADI5UR1BpFXnuFeRksy', N'GIAM_DINH')
INSERT [dbo].[NhanVien] ([MaNV], [HoTen], [TaiKhoan], [MatKhau], [ChucVu]) VALUES (4, N'Vũ Đóng Gói', N'donggoi', N'$2a$10$XcElTN3HG6w.9fr1qEkDrewkgoSUV2fT0OADI5UR1BpFXnuFeRksy', N'DONG_GOI')
INSERT [dbo].[NhanVien] ([MaNV], [HoTen], [TaiKhoan], [MatKhau], [ChucVu]) VALUES (5, N'Đỗ Vận Chuyển', N'vanchuyen', N'$2a$10$XcElTN3HG6w.9fr1qEkDrewkgoSUV2fT0OADI5UR1BpFXnuFeRksy', N'VAN_CHUYEN')
INSERT [dbo].[NhanVien] ([MaNV], [HoTen], [TaiKhoan], [MatKhau], [ChucVu]) VALUES (6, N'Ngô Chăm Sóc', N'cskh', N'$2a$10$XcElTN3HG6w.9fr1qEkDrewkgoSUV2fT0OADI5UR1BpFXnuFeRksy', N'CSKH')
SET IDENTITY_INSERT [dbo].[NhanVien] OFF
GO
SET IDENTITY_INSERT [dbo].[PhienDauGia] ON 

INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (1, 2, CAST(20000000 AS Decimal(18, 0)), CAST(22500000 AS Decimal(18, 0)), CAST(N'2026-12-30T18:20:57.0000000' AS DateTime2), CAST(N'2027-01-29T19:20:57.0000000' AS DateTime2), N'DANG_DIEN_RA')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (2, 3, CAST(12000000 AS Decimal(18, 0)), CAST(15500000 AS Decimal(18, 0)), CAST(N'2026-12-20T19:20:57.0000000' AS DateTime2), CAST(N'2026-12-21T19:20:57.0000000' AS DateTime2), N'DA_KET_THUC')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (3, 4, CAST(5000000 AS Decimal(18, 0)), CAST(6000000 AS Decimal(18, 0)), CAST(N'2026-12-25T19:20:57.0000000' AS DateTime2), CAST(N'2026-12-26T19:20:57.0000000' AS DateTime2), N'DA_KET_THUC')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (4, 5, CAST(3000000 AS Decimal(18, 0)), CAST(3000000 AS Decimal(18, 0)), CAST(N'2026-12-27T19:20:57.0000000' AS DateTime2), CAST(N'2026-12-28T19:20:57.0000000' AS DateTime2), N'DA_KET_THUC')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (5, 6, CAST(8000000 AS Decimal(18, 0)), CAST(8000000 AS Decimal(18, 0)), CAST(N'2026-12-28T19:20:57.0000000' AS DateTime2), CAST(N'2027-01-04T19:20:57.0000000' AS DateTime2), N'DA_HUY')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (6, 10, CAST(18000000 AS Decimal(18, 0)), CAST(21500000 AS Decimal(18, 0)), CAST(N'2026-12-30T16:20:57.0000000' AS DateTime2), CAST(N'2026-12-30T21:20:57.0000000' AS DateTime2), N'DA_KET_THUC')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (7, 11, CAST(15000000 AS Decimal(18, 0)), CAST(17500000 AS Decimal(18, 0)), CAST(N'2026-12-30T14:20:57.0000000' AS DateTime2), CAST(N'2027-01-01T19:20:57.0000000' AS DateTime2), N'DA_HUY')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (8, 12, CAST(9000000 AS Decimal(18, 0)), CAST(10500000 AS Decimal(18, 0)), CAST(N'2026-12-30T17:20:57.0000000' AS DateTime2), CAST(N'2027-01-04T19:20:57.0000000' AS DateTime2), N'DANG_DIEN_RA')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (9, 13, CAST(35000000 AS Decimal(18, 0)), CAST(35000000 AS Decimal(18, 0)), CAST(N'2026-12-30T22:20:57.0000000' AS DateTime2), CAST(N'2027-01-03T19:20:57.0000000' AS DateTime2), N'DA_HUY')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (10, 14, CAST(25000000 AS Decimal(18, 0)), CAST(25000000 AS Decimal(18, 0)), CAST(N'2026-12-31T19:20:57.0000000' AS DateTime2), CAST(N'2027-01-06T19:20:57.0000000' AS DateTime2), N'CHUA_DIEN_RA')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (11, 17, CAST(14000000 AS Decimal(18, 0)), CAST(16500000 AS Decimal(18, 0)), CAST(N'2026-12-28T19:20:57.0000000' AS DateTime2), CAST(N'2026-12-30T07:20:57.0000000' AS DateTime2), N'DA_KET_THUC')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (12, 18, CAST(11000000 AS Decimal(18, 0)), CAST(13000000 AS Decimal(18, 0)), CAST(N'2026-12-26T19:20:57.0000000' AS DateTime2), CAST(N'2026-12-27T19:20:57.0000000' AS DateTime2), N'DA_KET_THUC')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (13, 13, CAST(100000000 AS Decimal(18, 0)), CAST(100000000 AS Decimal(18, 0)), CAST(N'2027-02-25T21:21:00.0000000' AS DateTime2), CAST(N'2027-03-18T21:28:00.0000000' AS DateTime2), N'CHUA_DIEN_RA')
INSERT [dbo].[PhienDauGia] ([MaPhien], [MaVP], [GiaKD], [GiaHT], [BatDau], [KetThuc], [TrangThai]) VALUES (14, 11, CAST(17000000 AS Decimal(18, 0)), CAST(17000000 AS Decimal(18, 0)), CAST(N'2026-12-30T21:33:00.0000000' AS DateTime2), CAST(N'2027-04-28T14:19:00.0000000' AS DateTime2), N'DANG_DIEN_RA')
SET IDENTITY_INSERT [dbo].[PhienDauGia] OFF
GO
SET IDENTITY_INSERT [dbo].[ThanhToan] ON 

INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (1, CAST(2000000 AS Decimal(18, 0)), N'THE', N'THANH_CONG', 1, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (2, CAST(2000000 AS Decimal(18, 0)), N'THE', N'THANH_CONG', 2, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (3, CAST(1200000 AS Decimal(18, 0)), N'THE', N'THANH_CONG', 3, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (4, CAST(1200000 AS Decimal(18, 0)), N'THE', N'DA_HOAN', 4, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (5, CAST(500000 AS Decimal(18, 0)), N'THE', N'THANH_CONG', 5, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (6, CAST(800000 AS Decimal(18, 0)), N'THE', N'DA_HOAN', 6, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (7, CAST(1800000 AS Decimal(18, 0)), N'THE', N'DA_HOAN', 7, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (8, CAST(1800000 AS Decimal(18, 0)), N'VI_DIEN_TU', N'THANH_CONG', 8, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (9, CAST(1500000 AS Decimal(18, 0)), N'CHUYEN_KHOAN', N'DA_HOAN', 9, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (10, CAST(900000 AS Decimal(18, 0)), N'THE', N'THANH_CONG', 10, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (11, CAST(3500000 AS Decimal(18, 0)), N'CHUYEN_KHOAN', N'DA_HOAN', 11, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (12, CAST(1400000 AS Decimal(18, 0)), N'THE', N'DA_HOAN', 12, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (13, CAST(1400000 AS Decimal(18, 0)), N'THE', N'THANH_CONG', 13, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (14, CAST(1100000 AS Decimal(18, 0)), N'CHUYEN_KHOAN', N'THANH_CONG', 14, NULL, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (15, CAST(14300000 AS Decimal(18, 0)), N'CHUYEN_KHOAN', N'THANH_CONG', NULL, 1, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (16, CAST(5500000 AS Decimal(18, 0)), N'CHUYEN_KHOAN', N'THANH_CONG', NULL, 2, CAST(N'2026-12-30T19:20:57.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (17, CAST(2500000 AS Decimal(18, 0)), N'THE', N'THANH_CONG', 15, NULL, CAST(N'2026-12-30T20:18:04.0000000' AS DateTime2))
INSERT [dbo].[ThanhToan] ([MaTT], [SoTien], [PhuongThuc], [TrangThai], [MaDK], [MaDH], [ThoiDiem]) VALUES (18, CAST(2000000 AS Decimal(18, 0)), N'VI_DIEN_TU', N'THANH_CONG', 16, NULL, CAST(N'2026-12-30T20:18:50.0000000' AS DateTime2))
SET IDENTITY_INSERT [dbo].[ThanhToan] OFF
GO
SET IDENTITY_INSERT [dbo].[VatPham] ON 

INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (1, N'Bình gốm hoa lam', N'Bình vẽ hoa sen men lam cổ điển', N'Thế kỷ 18', N'Tốt', 5, NULL, N'CHO_DUYET')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (2, N'Tranh sơn mài phố cổ', N'Tác phẩm sơn mài nhiều lớp miêu tả phố cổ Hà Nội xưa', N'Đầu thế kỷ 20', N'Khá', 3, 2, N'DANG_DAU_GIA')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (3, N'Tủ gỗ gụ', N'Tủ chè gỗ gụ chạm khắc tứ quý tinh xảo', N'Thế kỷ 19', N'Tốt', 2, 2, N'DA_BAN')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (4, N'Đĩa sứ men ngọc', N'Đĩa sứ men ngọc thời Lê Trung Hưng', N'Thế kỷ 17', N'Sứt nhẹ', 1, 2, N'DA_BAN')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (5, N'Lư hương đồng', N'Lư hương đồng hun giả cổ dáng tròn ba chân', N'Thế kỷ 19', N'Tốt', 4, 2, N'SAN_SANG')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (6, N'Tượng gỗ Di Lặc', N'Tượng gỗ hương nguyên khối đục tay', N'Đầu thế kỷ 20', N'Tốt', 2, 2, N'SAN_SANG')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (7, N'Ấm tử sa Nghi Hưng khắc thơ', N'Ấm trà đất nung tử sa khắc thư pháp cổ', N'Cuối thế kỷ 19', N'Nguyên vẹn', 5, NULL, N'CHO_DUYET')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (8, N'Đồng hồ quả lắc ODO Pháp 8 gông', N'Thùng gỗ sồi nguyên bản, máy đồng chạy chuẩn giờ', N'Thập niên 1930', N'Hoạt động tốt', 7, NULL, N'CHO_DUYET')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (9, N'Ngọc bội Phỉ Thúy chạm rồng', N'Ngọc tự nhiên lên nước trong, chạm lọng song long', N'Đầu thế kỷ 20', N'Xuất sắc', 6, NULL, N'CHO_DUYET')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (10, N'Đỉnh đồng tam sự khảm ngũ sắc', N'Khảm vàng bạc tinh xảo trên nền đồng đỏ cổ', N'Thế kỷ 19', N'Tốt', 4, 2, N'DA_BAN')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (11, N'Bình hút lộc men rạn đắp nổi', N'Men rạn cổ Bát Tràng đắp nổi rồng chầu mặt nguyệt', N'Thế kỷ 18', N'Tốt', 9, 2, N'DANG_DAU_GIA')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (12, N'Tranh thủy mặc Tùng Hạc Diên Niên', N'Tranh giấy xuyến chỉ bồi lụa, triện tác giả rõ nét', N'Đầu thế kỷ 20', N'Khá', 10, 2, N'DANG_DAU_GIA')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (13, N'Sập gỗ trắc khảm ốc xà cừ', N'Gỗ trắc ta vân đẹp, khảm ốc bảy màu tích cổ', N'Thế kỷ 19', N'Nguyên bản', 2, 2, N'DANG_DAU_GIA')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (14, N'Đồng hồ bỏ túi Omega vàng 18K', N'Vỏ vàng đúc 18K Thụy Sĩ, mặt men sứ còn nguyên vẹn', N'Năm 1925', N'Xuất sắc', 7, 2, N'DANG_DAU_GIA')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (15, N'Chiếc trâm vàng nạm ngọc trai cổ', N'Trâm cài tóc chế tác thủ công triều Nguyễn', N'Thế kỷ 19', N'Tốt', 6, 2, N'SAN_SANG')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (16, N'Bộ sắc phong triều Nguyễn đóng triện', N'Giấy dó rồng mây còn nguyên dấu triện son đỏ', N'Năm 1885', N'Bảo quản tốt', 8, 2, N'SAN_SANG')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (17, N'Choé sứ Chu Đậu vẽ vàng kim', N'Choé lớn men ngà họa tiết hoa cúc dây vẽ vàng', N'Thế kỷ 17', N'Tốt', 1, 2, N'DA_BAN')
INSERT [dbo].[VatPham] ([MaVP], [TenVP], [MoTa], [NienDai], [TinhTrang], [MaDM], [MaNVDuyet], [TrangThai]) VALUES (18, N'Tượng đồng Quan Công trấn ải', N'Đúc thủ công nguyên khối, nước đồng trầm ấm', N'Thế kỷ 19', N'Xuất sắc', 4, 2, N'DA_BAN')
SET IDENTITY_INSERT [dbo].[VatPham] OFF
GO
/****** Object:  Index [UQ_DK]    Script Date: 12/31/2026 11:59:33 AM ******/
ALTER TABLE [dbo].[DangKy] ADD  CONSTRAINT [UQ_DK] UNIQUE NONCLUSTERED 
(
	[MaND] ASC,
	[MaPhien] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UQ__DanhGia__272586606B3CA358]    Script Date: 12/31/2026 11:59:33 AM ******/
ALTER TABLE [dbo].[DanhGia] ADD UNIQUE NONCLUSTERED 
(
	[MaDH] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ__DanhMuc__4CF9655965D3E8B9]    Script Date: 12/31/2026 11:59:33 AM ******/
ALTER TABLE [dbo].[DanhMuc] ADD UNIQUE NONCLUSTERED 
(
	[TenDM] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UQ__DonHang__2725CF104A971AE4]    Script Date: 12/31/2026 11:59:33 AM ******/
ALTER TABLE [dbo].[DonHang] ADD UNIQUE NONCLUSTERED 
(
	[MaKQ] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UQ_DH_Mua]    Script Date: 12/31/2026 11:59:33 AM ******/
ALTER TABLE [dbo].[DonHang] ADD  CONSTRAINT [UQ_DH_Mua] UNIQUE NONCLUSTERED 
(
	[MaDH] ASC,
	[MaNguoiMua] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UQ__KetQua__2660BFEE15339D49]    Script Date: 12/31/2026 11:59:33 AM ******/
ALTER TABLE [dbo].[KetQua] ADD UNIQUE NONCLUSTERED 
(
	[MaPhien] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UQ_KQ_Thang]    Script Date: 12/31/2026 11:59:33 AM ******/
ALTER TABLE [dbo].[KetQua] ADD  CONSTRAINT [UQ_KQ_Thang] UNIQUE NONCLUSTERED 
(
	[MaKQ] ASC,
	[MaNguoiThang] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ__NguoiDun__4CF965586F82AE6B]    Script Date: 12/31/2026 11:59:33 AM ******/
ALTER TABLE [dbo].[NguoiDung] ADD UNIQUE NONCLUSTERED 
(
	[TenDN] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ__NguoiDun__A9D10534B0F9842C]    Script Date: 12/31/2026 11:59:33 AM ******/
ALTER TABLE [dbo].[NguoiDung] ADD UNIQUE NONCLUSTERED 
(
	[Email] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
SET ANSI_PADDING ON
GO
/****** Object:  Index [UQ__NhanVien__D5B8C7F0AACF613C]    Script Date: 12/31/2026 11:59:33 AM ******/
ALTER TABLE [dbo].[NhanVien] ADD UNIQUE NONCLUSTERED 
(
	[TaiKhoan] ASC
)WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UX_Phien_Mo]    Script Date: 12/31/2026 11:59:33 AM ******/
CREATE UNIQUE NONCLUSTERED INDEX [UX_Phien_Mo] ON [dbo].[PhienDauGia]
(
	[MaVP] ASC
)
WHERE ([TrangThai] IN ('CHUA_DIEN_RA', 'DANG_DIEN_RA'))
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UX_TT_DH_ThanhCong]    Script Date: 12/31/2026 11:59:34 AM ******/
CREATE UNIQUE NONCLUSTERED INDEX [UX_TT_DH_ThanhCong] ON [dbo].[ThanhToan]
(
	[MaDH] ASC
)
WHERE ([MaDH] IS NOT NULL AND [TrangThai]='THANH_CONG')
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
/****** Object:  Index [UX_TT_DK_ThanhCong]    Script Date: 12/31/2026 11:59:34 AM ******/
CREATE UNIQUE NONCLUSTERED INDEX [UX_TT_DK_ThanhCong] ON [dbo].[ThanhToan]
(
	[MaDK] ASC
)
WHERE ([MaDK] IS NOT NULL AND [TrangThai]='THANH_CONG')
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, SORT_IN_TEMPDB = OFF, IGNORE_DUP_KEY = OFF, DROP_EXISTING = OFF, ONLINE = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON, OPTIMIZE_FOR_SEQUENTIAL_KEY = OFF) ON [PRIMARY]
GO
ALTER TABLE [dbo].[DangKy] ADD  DEFAULT (sysdatetime()) FOR [ThoiDiem]
GO
ALTER TABLE [dbo].[DonHang] ADD  DEFAULT ('CHO_THANH_TOAN') FOR [TrangThai]
GO
ALTER TABLE [dbo].[DonHang] ADD  CONSTRAINT [DF_DH_TaoLuc]  DEFAULT (sysdatetime()) FOR [TaoLuc]
GO
ALTER TABLE [dbo].[LuotDatGia] ADD  DEFAULT (sysdatetime()) FOR [ThoiDiem]
GO
ALTER TABLE [dbo].[PhienDauGia] ADD  DEFAULT ('CHUA_DIEN_RA') FOR [TrangThai]
GO
ALTER TABLE [dbo].[ThanhToan] ADD  DEFAULT (sysdatetime()) FOR [ThoiDiem]
GO
ALTER TABLE [dbo].[VatPham] ADD  DEFAULT ('CHO_DUYET') FOR [TrangThai]
GO
ALTER TABLE [dbo].[DangKy]  WITH CHECK ADD FOREIGN KEY([MaND])
REFERENCES [dbo].[NguoiDung] ([MaND])
GO
ALTER TABLE [dbo].[DangKy]  WITH CHECK ADD FOREIGN KEY([MaPhien])
REFERENCES [dbo].[PhienDauGia] ([MaPhien])
GO
ALTER TABLE [dbo].[DanhGia]  WITH CHECK ADD  CONSTRAINT [FK_DG_DH] FOREIGN KEY([MaDH], [MaNguoiDG])
REFERENCES [dbo].[DonHang] ([MaDH], [MaNguoiMua])
GO
ALTER TABLE [dbo].[DanhGia] CHECK CONSTRAINT [FK_DG_DH]
GO
ALTER TABLE [dbo].[DanhMuc]  WITH CHECK ADD FOREIGN KEY([MaCha])
REFERENCES [dbo].[DanhMuc] ([MaDM])
GO
ALTER TABLE [dbo].[DonHang]  WITH CHECK ADD  CONSTRAINT [FK_DH_KQ] FOREIGN KEY([MaKQ], [MaNguoiMua])
REFERENCES [dbo].[KetQua] ([MaKQ], [MaNguoiThang])
GO
ALTER TABLE [dbo].[DonHang] CHECK CONSTRAINT [FK_DH_KQ]
GO
ALTER TABLE [dbo].[HinhAnh]  WITH CHECK ADD FOREIGN KEY([MaVP])
REFERENCES [dbo].[VatPham] ([MaVP])
GO
ALTER TABLE [dbo].[KetQua]  WITH CHECK ADD FOREIGN KEY([MaNguoiThang])
REFERENCES [dbo].[NguoiDung] ([MaND])
GO
ALTER TABLE [dbo].[KetQua]  WITH CHECK ADD FOREIGN KEY([MaPhien])
REFERENCES [dbo].[PhienDauGia] ([MaPhien])
GO
ALTER TABLE [dbo].[LuotDatGia]  WITH CHECK ADD FOREIGN KEY([MaDK])
REFERENCES [dbo].[DangKy] ([MaDK])
GO
ALTER TABLE [dbo].[PhienDauGia]  WITH CHECK ADD FOREIGN KEY([MaVP])
REFERENCES [dbo].[VatPham] ([MaVP])
GO
ALTER TABLE [dbo].[ThanhToan]  WITH CHECK ADD FOREIGN KEY([MaDH])
REFERENCES [dbo].[DonHang] ([MaDH])
GO
ALTER TABLE [dbo].[ThanhToan]  WITH CHECK ADD FOREIGN KEY([MaDK])
REFERENCES [dbo].[DangKy] ([MaDK])
GO
ALTER TABLE [dbo].[VatPham]  WITH CHECK ADD FOREIGN KEY([MaDM])
REFERENCES [dbo].[DanhMuc] ([MaDM])
GO
ALTER TABLE [dbo].[VatPham]  WITH CHECK ADD FOREIGN KEY([MaNVDuyet])
REFERENCES [dbo].[NhanVien] ([MaNV])
GO
ALTER TABLE [dbo].[DangKy]  WITH CHECK ADD CHECK  (([TienCoc]>(0)))
GO
ALTER TABLE [dbo].[DanhGia]  WITH CHECK ADD CHECK  (([SoSao]>=(1) AND [SoSao]<=(5)))
GO
ALTER TABLE [dbo].[DanhMuc]  WITH CHECK ADD  CONSTRAINT [CK_DM_Cha] CHECK  (([MaCha] IS NULL OR [MaCha]<>[MaDM]))
GO
ALTER TABLE [dbo].[DanhMuc] CHECK CONSTRAINT [CK_DM_Cha]
GO
ALTER TABLE [dbo].[DonHang]  WITH CHECK ADD CHECK  (([TongTien]>(0)))
GO
ALTER TABLE [dbo].[DonHang]  WITH CHECK ADD  CONSTRAINT [CK_DH_TrangThai] CHECK  (([TrangThai]='DA_HUY' OR [TrangThai]='HOAN_TAT' OR [TrangThai]='DANG_GIAO' OR [TrangThai]='DA_DONG_GOI' OR [TrangThai]='DA_THANH_TOAN' OR [TrangThai]='CHO_THANH_TOAN'))
GO
ALTER TABLE [dbo].[DonHang] CHECK CONSTRAINT [CK_DH_TrangThai]
GO
ALTER TABLE [dbo].[DonHang]  WITH CHECK ADD  CONSTRAINT [CK_DH_VC] CHECK  ((NOT ([TrangThai]='HOAN_TAT' OR [TrangThai]='DANG_GIAO') OR [DonViVC] IS NOT NULL AND [MaVanDon] IS NOT NULL))
GO
ALTER TABLE [dbo].[DonHang] CHECK CONSTRAINT [CK_DH_VC]
GO
ALTER TABLE [dbo].[KetQua]  WITH CHECK ADD  CONSTRAINT [CK_KQ] CHECK  (([MaNguoiThang] IS NULL AND [GiaChot] IS NULL OR [MaNguoiThang] IS NOT NULL AND [GiaChot] IS NOT NULL))
GO
ALTER TABLE [dbo].[KetQua] CHECK CONSTRAINT [CK_KQ]
GO
ALTER TABLE [dbo].[LuotDatGia]  WITH CHECK ADD CHECK  (([SoTien]>(0)))
GO
ALTER TABLE [dbo].[NhanVien]  WITH CHECK ADD CHECK  (([ChucVu]='CSKH' OR [ChucVu]='VAN_CHUYEN' OR [ChucVu]='DONG_GOI' OR [ChucVu]='GIAM_DINH' OR [ChucVu]='DUYET' OR [ChucVu]='QUAN_TRI'))
GO
ALTER TABLE [dbo].[PhienDauGia]  WITH CHECK ADD CHECK  (([GiaKD]>(0)))
GO
ALTER TABLE [dbo].[PhienDauGia]  WITH CHECK ADD CHECK  (([TrangThai]='DA_HUY' OR [TrangThai]='DA_KET_THUC' OR [TrangThai]='DANG_DIEN_RA' OR [TrangThai]='CHUA_DIEN_RA'))
GO
ALTER TABLE [dbo].[PhienDauGia]  WITH CHECK ADD  CONSTRAINT [CK_Phien_Gia] CHECK  (([GiaHT]>=[GiaKD]))
GO
ALTER TABLE [dbo].[PhienDauGia] CHECK CONSTRAINT [CK_Phien_Gia]
GO
ALTER TABLE [dbo].[PhienDauGia]  WITH CHECK ADD  CONSTRAINT [CK_Phien_Gio] CHECK  (([KetThuc]>[BatDau]))
GO
ALTER TABLE [dbo].[PhienDauGia] CHECK CONSTRAINT [CK_Phien_Gio]
GO
ALTER TABLE [dbo].[ThanhToan]  WITH CHECK ADD CHECK  (([PhuongThuc]='VI_DIEN_TU' OR [PhuongThuc]='THE' OR [PhuongThuc]='CHUYEN_KHOAN'))
GO
ALTER TABLE [dbo].[ThanhToan]  WITH CHECK ADD CHECK  (([SoTien]>(0)))
GO
ALTER TABLE [dbo].[ThanhToan]  WITH CHECK ADD CHECK  (([TrangThai]='DA_HOAN' OR [TrangThai]='THAT_BAI' OR [TrangThai]='THANH_CONG' OR [TrangThai]='CHO_XU_LY'))
GO
ALTER TABLE [dbo].[ThanhToan]  WITH CHECK ADD  CONSTRAINT [CK_TT_MotMuc] CHECK  (([MaDK] IS NULL AND [MaDH] IS NOT NULL OR [MaDK] IS NOT NULL AND [MaDH] IS NULL))
GO
ALTER TABLE [dbo].[ThanhToan] CHECK CONSTRAINT [CK_TT_MotMuc]
GO
ALTER TABLE [dbo].[VatPham]  WITH CHECK ADD CHECK  (([TrangThai]='DA_BAN' OR [TrangThai]='DANG_DAU_GIA' OR [TrangThai]='SAN_SANG' OR [TrangThai]='CHO_DUYET'))
GO
ALTER TABLE [dbo].[VatPham]  WITH CHECK ADD  CONSTRAINT [CK_VP_Duyet] CHECK  (([TrangThai]='CHO_DUYET' AND [MaNVDuyet] IS NULL OR [TrangThai]<>'CHO_DUYET' AND [MaNVDuyet] IS NOT NULL))
GO
ALTER TABLE [dbo].[VatPham] CHECK CONSTRAINT [CK_VP_Duyet]
GO
/****** Object:  StoredProcedure [dbo].[usp_CapNhatPhien]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_CapNhatPhien] AS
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
/****** Object:  StoredProcedure [dbo].[usp_ChotPhien]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_ChotPhien] @phien INT AS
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
/****** Object:  StoredProcedure [dbo].[usp_DangKy]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_DangKy] @nd INT, @phien INT, @pt VARCHAR(20) AS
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
/****** Object:  StoredProcedure [dbo].[usp_DatGia]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_DatGia] @nd INT, @phien INT, @tien DECIMAL(18,0) AS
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
/****** Object:  StoredProcedure [dbo].[usp_DongGoi]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_DongGoi] @nv INT, @dh INT AS
BEGIN
  SET NOCOUNT ON;
  IF NOT EXISTS (SELECT 1 FROM NhanVien WHERE MaNV = @nv AND ChucVu = 'DONG_GOI')
    THROW 50060, N'Chỉ Nhân viên đóng gói được thực hiện', 1;
  UPDATE DonHang SET TrangThai = 'DA_DONG_GOI' WHERE MaDH = @dh AND TrangThai = 'DA_THANH_TOAN';
  IF @@ROWCOUNT = 0 THROW 50061, N'Đơn chưa thanh toán hoặc đã đóng gói', 1;
END
GO
/****** Object:  StoredProcedure [dbo].[usp_DuyetVatPham]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO

/* ===== THỦ TỤC NGHIỆP VỤ ===== */
CREATE PROCEDURE [dbo].[usp_DuyetVatPham] @vp INT, @nv INT AS
BEGIN
  SET NOCOUNT ON;
  IF NOT EXISTS (SELECT 1 FROM NhanVien WHERE MaNV = @nv AND ChucVu = 'DUYET')
    THROW 50001, N'Chỉ Người duyệt vật phẩm được duyệt', 1;
  UPDATE VatPham SET TrangThai = 'SAN_SANG', MaNVDuyet = @nv
    WHERE MaVP = @vp AND TrangThai = 'CHO_DUYET';
  IF @@ROWCOUNT = 0 THROW 50002, N'Vật phẩm không ở trạng thái Chờ duyệt', 1;
END
GO
/****** Object:  StoredProcedure [dbo].[usp_GiaoHang]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_GiaoHang] @nv INT, @dh INT, @dv NVARCHAR(100), @mvd VARCHAR(50) AS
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
/****** Object:  StoredProcedure [dbo].[usp_HuyDonQuaHan]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_HuyDonQuaHan] @gio INT = 48 AS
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
/****** Object:  StoredProcedure [dbo].[usp_HuyPhien]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_HuyPhien] @phien INT AS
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
/****** Object:  StoredProcedure [dbo].[usp_NhanHang]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_NhanHang] @nd INT, @dh INT AS
BEGIN
  SET NOCOUNT ON;
  UPDATE DonHang SET TrangThai = 'HOAN_TAT'
    WHERE MaDH = @dh AND MaNguoiMua = @nd AND TrangThai = 'DANG_GIAO';
  IF @@ROWCOUNT = 0 THROW 50065, N'Đơn không phải của bạn hoặc chưa giao', 1;
END
GO
/****** Object:  StoredProcedure [dbo].[usp_TaoPhien]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_TaoPhien] @vp INT, @gia DECIMAL(18,0), @bd DATETIME2(0), @kt DATETIME2(0) AS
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
/****** Object:  StoredProcedure [dbo].[usp_ThanhToanDon]    Script Date: 12/31/2026 11:59:34 AM ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE PROCEDURE [dbo].[usp_ThanhToanDon] @nd INT, @dh INT, @pt VARCHAR(20) AS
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
USE [master]
GO
ALTER DATABASE [DauGiaDoCo] SET  READ_WRITE 
GO
