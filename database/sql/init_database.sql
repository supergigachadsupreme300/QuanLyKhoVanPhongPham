SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;
DROP DATABASE IF EXISTS quan_ly_kho;
CREATE DATABASE quan_ly_kho CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE quan_ly_kho;

-- PHAN 1: TAO BANG

CREATE TABLE DanhMuc (
    MaDM  VARCHAR(20)  PRIMARY KEY,
    TenDM VARCHAR(100)
);

CREATE TABLE KeHang (
    MaKe         VARCHAR(20)  PRIMARY KEY,
    TenKe        VARCHAR(100),
    SucChuaToiDa INT
);

CREATE TABLE NhaCC (
    MaNCC     VARCHAR(20)  PRIMARY KEY,
    TenNCC    VARCHAR(100),
    DiaChi    VARCHAR(255),
    Sdt       VARCHAR(15),
    TrangThai VARCHAR(50)  DEFAULT 'Hoat dong'      -- 'Hoat dong' / 'Ngung hop tac' (xoa mem)
);

CREATE TABLE NhanVien (
    MaNV  VARCHAR(20)  PRIMARY KEY,
    HoTen VARCHAR(100),
    Sdt   VARCHAR(15)
);

CREATE TABLE VaiTro (
    MaVT  VARCHAR(20)  PRIMARY KEY,
    TenVT VARCHAR(100) NOT NULL UNIQUE,             -- Admin, Quan ly kho, Nhan vien kho
    MoTa  VARCHAR(255),
    Quyen VARCHAR(500)
);

CREATE TABLE TaiKhoan (
    MaTK        VARCHAR(20)  PRIMARY KEY,
    TenDangNhap VARCHAR(50)  NOT NULL UNIQUE,
    MatKhau     VARCHAR(255) NOT NULL,              -- luu ma bam, khong luu mat khau that
    TrangThai   VARCHAR(50)  DEFAULT 'Hoat dong',   -- 'Hoat dong' / 'Bi khoa'
    MaVT        VARCHAR(20)  NOT NULL,
    MaNV        VARCHAR(20)  NOT NULL UNIQUE,
    FOREIGN KEY (MaVT) REFERENCES VaiTro(MaVT),
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)
);

CREATE TABLE SanPham (
    MaSP       VARCHAR(20)   PRIMARY KEY,
    TenSP      VARCHAR(100),
    DonViTinh  VARCHAR(20),
    SLTonKho   INT           DEFAULT 0,
    SLToiThieu INT           DEFAULT 10,
    GiaBan     DECIMAL(18,2),
    TrangThai  VARCHAR(50)   DEFAULT 'Dang kinh doanh',  -- 'Dang kinh doanh' / 'Ngung kinh doanh' (xoa mem)
    MaDM       VARCHAR(20)   NOT NULL,
    MaNCC      VARCHAR(20),
    MaKe       VARCHAR(20),
    CONSTRAINT chk_sp_tonkho   CHECK (SLTonKho >= 0),
    CONSTRAINT chk_sp_toithieu CHECK (SLToiThieu >= 0),
    CONSTRAINT chk_sp_giaban   CHECK (GiaBan > 0),
    FOREIGN KEY (MaDM)  REFERENCES DanhMuc(MaDM),
    FOREIGN KEY (MaNCC) REFERENCES NhaCC(MaNCC),
    FOREIGN KEY (MaKe)  REFERENCES KeHang(MaKe)
);

CREATE TABLE KhachHang (
    MaKH   VARCHAR(20)  PRIMARY KEY,
    TenKH  VARCHAR(100),
    Sdt    VARCHAR(15),
    DiaChi VARCHAR(255)
);

CREATE TABLE PhieuNhapKho (
    MaPN      VARCHAR(20)  PRIMARY KEY,
    NgayNhap  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    TrangThai VARCHAR(50)  DEFAULT 'Hoan thanh',    -- 'Hoan thanh' / 'Huy'
    GhiChu    VARCHAR(255),
    MaNV      VARCHAR(20)  NOT NULL,
    MaNCC     VARCHAR(20)  NOT NULL,
    FOREIGN KEY (MaNV)  REFERENCES NhanVien(MaNV),
    FOREIGN KEY (MaNCC) REFERENCES NhaCC(MaNCC)
);

CREATE TABLE ChiTietPhieuNhap (
    MaPN          VARCHAR(20) NOT NULL,
    MaSP          VARCHAR(20) NOT NULL,
    SLTheoChungTu INT         DEFAULT 0,            -- so luong ghi tren giay to cua nha cung cap
    SLThucNhap    INT         DEFAULT 0,            -- so luong dem thuc te (dung de tang ton kho)
    GiaNhap       DECIMAL(18,2),
    PRIMARY KEY (MaPN, MaSP),
    CONSTRAINT chk_ctpn_ct  CHECK (SLTheoChungTu >= 0),
    CONSTRAINT chk_ctpn_tt  CHECK (SLThucNhap >= 0),
    CONSTRAINT chk_ctpn_gia CHECK (GiaNhap >= 0),
    FOREIGN KEY (MaPN) REFERENCES PhieuNhapKho(MaPN),
    FOREIGN KEY (MaSP) REFERENCES SanPham(MaSP)
);

CREATE TABLE PhieuXuatKho (
    MaPX      VARCHAR(20)  PRIMARY KEY,
    NgayXuat  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    TrangThai VARCHAR(50)  DEFAULT 'Hoan thanh',    -- 'Hoan thanh' / 'Huy'
    GhiChu    VARCHAR(255),
    MaNV      VARCHAR(20)  NOT NULL,
    MaKH      VARCHAR(20)  NOT NULL,
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV),
    FOREIGN KEY (MaKH) REFERENCES KhachHang(MaKH)
);

CREATE TABLE ChiTietPhieuXuat (
    MaPX   VARCHAR(20) NOT NULL,
    MaSP   VARCHAR(20) NOT NULL,
    SLXuat INT         NOT NULL,
    GiaBan DECIMAL(18,2),                           -- gia ban luc xuat (lay tu SanPham.GiaBan)
    PRIMARY KEY (MaPX, MaSP),
    CONSTRAINT chk_ctpx_sl CHECK (SLXuat > 0),
    FOREIGN KEY (MaPX) REFERENCES PhieuXuatKho(MaPX),
    FOREIGN KEY (MaSP) REFERENCES SanPham(MaSP)
);

-- ---- Nhom bang KIEM KE (de bai khong yeu cau, co the bo neu thieu thoi gian) ----

CREATE TABLE PhieuKiemKe (
    MaPK      VARCHAR(20)  PRIMARY KEY,
    NgayKiem  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    TrangThai VARCHAR(50)  DEFAULT 'Hoan thanh',
    GhiChu    VARCHAR(255)
);

CREATE TABLE ChiTietPhieuKiem (
    MaPK     VARCHAR(20)  NOT NULL,
    MaSP     VARCHAR(20)  NOT NULL,
    SLSoSach INT          NOT NULL,                 -- so luong tren so sach tai thoi diem kiem
    SLThucTe INT,                                   -- so luong dem thuc te
    LyDo     VARCHAR(255),
    PRIMARY KEY (MaPK, MaSP),
    CONSTRAINT chk_ctpk_ss CHECK (SLSoSach >= 0),
    FOREIGN KEY (MaPK) REFERENCES PhieuKiemKe(MaPK),
    FOREIGN KEY (MaSP) REFERENCES SanPham(MaSP)
);

CREATE TABLE ThamGiaKiemKe (
    MaNV       VARCHAR(20)  NOT NULL,
    MaPK       VARCHAR(20)  NOT NULL,
    VaiTroKiem VARCHAR(100),
    PRIMARY KEY (MaNV, MaPK),
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV),
    FOREIGN KEY (MaPK) REFERENCES PhieuKiemKe(MaPK)
);


-- PHAN 2: DU LIEU MAU DE DEMO

INSERT INTO DanhMuc (MaDM, TenDM) VALUES
('DM01', 'But viet'),
('DM02', 'Giay in'),
('DM03', 'Dung cu van phong'),
('DM04', 'So tap');

INSERT INTO KeHang (MaKe, TenKe, SucChuaToiDa) VALUES
('K01', 'Ke A - But va dung cu', 1000),
('K02', 'Ke B - Giay in', 300),
('K03', 'Ke C - So tap', 500);

INSERT INTO NhaCC (MaNCC, TenNCC, DiaChi, Sdt, TrangThai) VALUES
('NCC01', 'Cong ty CP Thien Long', '90 Duong Tay Thanh, Quan Tan Phu, TP.HCM', '0281234567', 'Hoat dong'),
('NCC02', 'Cong ty CP Hong Ha', '25 Ly Thuong Kiet, Quan Hoan Kiem, Ha Noi', '0241234567', 'Hoat dong'),
('NCC03', 'Cong ty TNHH Giay Double A', '12 Nguyen Van Linh, Quan 7, TP.HCM', '0287654321', 'Hoat dong'),
('NCC04', 'Cong ty TNHH Van phong pham Minh Phat', '45 Tran Hung Dao, Quan 5, TP.HCM', '0289998888', 'Ngung hop tac');

INSERT INTO NhanVien (MaNV, HoTen, Sdt) VALUES
('NV01', 'Nguyen Van An', '0901000001'),
('NV02', 'Tran Thi Binh', '0901000002'),
('NV03', 'Le Van Cuong', '0901000003'),
('NV04', 'Pham Thi Dung', '0901000004');

INSERT INTO VaiTro (MaVT, TenVT, MoTa, Quyen) VALUES
('VT01', 'Admin', 'Quan ly tai khoan, nhan vien va phan quyen', 'tongquan,taikhoan,nhanvien,vaitro'),
('VT02', 'Quan ly kho', 'Quan ly san pham, nha cung cap, phieu nhap va thong ke', 'tongquan,sanpham,nhacungcap,thongke'),
('VT03', 'Nhan vien kho', 'Xem hang hoa, lap phieu nhap va phieu xuat', 'tongquan,nhanvienkho');

-- Mat khau demo cua ca 3 tai khoan la: 123456
-- Dang dung ma bam SHA-256. Neu code backend dung kieu bam khac (vd bcrypt)
-- thi chi can thay chuoi MatKhau cho khop.
INSERT INTO TaiKhoan (MaTK, TenDangNhap, MatKhau, TrangThai, MaVT, MaNV) VALUES
('TK01', 'admin',    SHA2('123456', 256), 'Hoat dong', 'VT01', 'NV01'),
('TK02', 'quanly',   SHA2('123456', 256), 'Hoat dong', 'VT02', 'NV02'),
('TK03', 'nhanvien', SHA2('123456', 256), 'Hoat dong', 'VT03', 'NV03');

-- SLTonKho da tinh san = tong nhap - tong xuat o cac phieu mau ben duoi
INSERT INTO SanPham (MaSP, TenSP, DonViTinh, SLTonKho, SLToiThieu, GiaBan, TrangThai, MaDM, MaNCC, MaKe) VALUES
('SP01', 'But bi Thien Long TL-027',   'Cay',    150, 20, 5000.00,  'Dang kinh doanh', 'DM01', 'NCC01', 'K01'),
('SP02', 'But gel 0.5mm',              'Cay',     80, 20, 8000.00,  'Dang kinh doanh', 'DM01', 'NCC01', 'K01'),
('SP03', 'Giay A4 Double A 70gsm',     'Ream',    70, 20, 75000.00, 'Dang kinh doanh', 'DM02', 'NCC03', 'K02'),
('SP04', 'Giay A5 70gsm',              'Ream',    35, 40, 40000.00, 'Dang kinh doanh', 'DM02', 'NCC03', 'K02'),
('SP05', 'Tap hoc sinh 96 trang',      'Quyen',  120, 30, 9000.00,  'Dang kinh doanh', 'DM04', 'NCC02', 'K03'),
('SP06', 'So lo xo A5',                'Quyen',   50, 15, 22000.00, 'Dang kinh doanh', 'DM04', 'NCC02', 'K03'),
('SP07', 'Kep giay',                   'Hop',     40, 10, 6000.00,  'Dang kinh doanh', 'DM03', 'NCC01', 'K01'),
('SP08', 'Bam kim so 10',              'Cai',     30, 10, 18000.00, 'Dang kinh doanh', 'DM03', 'NCC01', 'K01');

INSERT INTO KhachHang (MaKH, TenKH, Sdt, DiaChi) VALUES
('KH01', 'Cong ty TNHH ABC',          '0287771111', '10 Le Loi, Quan 1, TP.HCM'),
('KH02', 'Truong THPT Nguyen Trai',   '0287772222', '55 Nguyen Trai, Quan 5, TP.HCM'),
('KH03', 'Cua hang Sach Minh Anh',    '0287773333', '78 Cach Mang Thang 8, Quan 3, TP.HCM');

-- ---- Phieu nhap ----
INSERT INTO PhieuNhapKho (MaPN, NgayNhap, TrangThai, GhiChu, MaNV, MaNCC) VALUES
('PN01', '2026-10-05 09:00:00', 'Hoan thanh', 'Nhap but va dung cu',          'NV03', 'NCC01'),
('PN02', '2026-10-20 14:30:00', 'Hoan thanh', 'Giay A5 giao thieu 5 ream',    'NV03', 'NCC03'),
('PN03', '2026-11-03 10:15:00', 'Hoan thanh', 'Nhap so tap va bam kim',       'NV02', 'NCC02');

INSERT INTO ChiTietPhieuNhap (MaPN, MaSP, SLTheoChungTu, SLThucNhap, GiaNhap) VALUES
('PN01', 'SP01', 200, 200, 3000.00),
('PN01', 'SP02', 100, 100, 5500.00),
('PN01', 'SP07',  50,  50, 3500.00),
('PN02', 'SP03',  80,  80, 62000.00),
('PN02', 'SP04',  45,  40, 30000.00),
('PN03', 'SP05', 150, 150, 6500.00),
('PN03', 'SP06',  60,  60, 15000.00),
('PN03', 'SP08',  30,  30, 12000.00);

-- ---- Phieu xuat ----
INSERT INTO PhieuXuatKho (MaPX, NgayXuat, TrangThai, GhiChu, MaNV, MaKH) VALUES
('PX01', '2026-10-25 08:45:00', 'Hoan thanh', 'Xuat cho cong ty ABC',     'NV03', 'KH01'),
('PX02', '2026-11-08 15:00:00', 'Hoan thanh', 'Xuat cho truong hoc',      'NV03', 'KH02'),
('PX03', '2026-11-15 11:20:00', 'Hoan thanh', 'Xuat cho cua hang sach',   'NV02', 'KH03');

INSERT INTO ChiTietPhieuXuat (MaPX, MaSP, SLXuat, GiaBan) VALUES
('PX01', 'SP01', 50, 5000.00),
('PX01', 'SP03', 10, 75000.00),
('PX02', 'SP05', 30, 9000.00),
('PX02', 'SP02', 20, 8000.00),
('PX02', 'SP06', 10, 22000.00),
('PX03', 'SP04',  5, 40000.00),
('PX03', 'SP07', 10, 6000.00);

-- ---- Kiem ke (tuy chon) ----
INSERT INTO PhieuKiemKe (MaPK, NgayKiem, TrangThai, GhiChu) VALUES
('PK01', '2026-11-18 16:00:00', 'Hoan thanh', 'Kiem ke cuoi thang 11');

INSERT INTO ChiTietPhieuKiem (MaPK, MaSP, SLSoSach, SLThucTe, LyDo) VALUES
('PK01', 'SP01', 150, 148, 'Hao hut, mat 2 cay'),
('PK01', 'SP03',  70,  70, NULL);

INSERT INTO ThamGiaKiemKe (MaNV, MaPK, VaiTroKiem) VALUES
('NV02', 'PK01', 'Truong nhom kiem ke'),
('NV04', 'PK01', 'Nguoi dem hang');

