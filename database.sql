CREATE DATABASE QLSinhVien;
GO
USE QLSinhVien;
GO
CREATE TABLE TaiKhoan(TenDN VARCHAR(30) PRIMARY KEY, MatKhau VARCHAR(30) NOT NULL);
CREATE TABLE Khoa(MaKhoa VARCHAR(10) PRIMARY KEY, TenKhoa NVARCHAR(50) NOT NULL);
CREATE TABLE SinhVien(
  MaSV VARCHAR(10) PRIMARY KEY, HoTen NVARCHAR(50) NOT NULL, NgaySinh DATE,
  GioiTinh NVARCHAR(5), DiaChi NVARCHAR(100),
  MaKhoa VARCHAR(10) REFERENCES Khoa(MaKhoa));
CREATE TABLE MonHoc(MaMH VARCHAR(10) PRIMARY KEY, TenMH NVARCHAR(50) NOT NULL, SoTinChi INT);
CREATE TABLE Diem(
  MaSV VARCHAR(10) REFERENCES SinhVien(MaSV) ON DELETE CASCADE,
  MaMH VARCHAR(10) REFERENCES MonHoc(MaMH) ON DELETE CASCADE,
  Diem FLOAT CHECK (Diem BETWEEN 0 AND 10),
  PRIMARY KEY(MaSV, MaMH));
GO
INSERT INTO TaiKhoan VALUES('admin','123456');
INSERT INTO Khoa VALUES('CNTT',N'Công nghệ thông tin'),('KT',N'Kinh tế'),('NN',N'Ngoại ngữ');
INSERT INTO MonHoc VALUES('JAVA',N'Lập trình Java',3),('CSDL',N'Cơ sở dữ liệu',3),('MMT',N'Mạng máy tính',2);
GO
INSERT INTO SinhVien(MaSV, HoTen, NgaySinh, GioiTinh, DiaChi, MaKhoa) VALUES
('2924107135', N'Trịnh Sơn Tùng', '2006-08-18', N'Nam', N'Hoàng Mai, Hà Nội', 'CNTT'),
('3025101635', N'Đỗ Thanh Phong', '2007-10-20', N'Nam', N'Việt Trì, Phú Thọ', 'CNTT'),
('3025102048', N'Lê Khánh Sơn', '2007-05-26', N'Nam', N'Đống Đa, Hà Nội', 'CNTT'),
('3025104096', N'Nguyễn Nam Khánh', '2007-05-25', N'Nam', N'Thanh Trì, Hà Nội', 'CNTT'),
('3025105187', N'Đặng Tuấn Minh', '2007-12-15', N'Nam', N'TP Bắc Ninh, Bắc Ninh', 'CNTT'),
('3025105230', N'Nguyễn Minh Đức', '2007-01-29', N'Nam', N'TP Nam Định, Nam Định', 'CNTT'),
('3025110520', N'Nguyễn Đức Nam', '2007-07-22', N'Nam', N'Nam Từ Liêm, Hà Nội', 'CNTT'),
('3025111412', N'Hoàng Tuấn Hưng', '2006-06-03', N'Nam', N'Hà Đông, Hà Nội', 'CNTT'),
('3025112593', N'Nguyễn Thanh Tùng', '2007-12-23', N'Nam', N'TP Thái Bình, Thái Bình', 'CNTT'),
('3025118422', N'Lã Khôi Nguyên', '2007-09-30', N'Nam', N'Bắc Từ Liêm, Hà Nội', 'CNTT'),
('3025118469', N'Cấn Phú Cường', '2007-05-03', N'Nam', N'Hai Bà Trưng, Hà Nội', 'CNTT'),
('3025119285', N'Nguyễn Tiến Đạt', '2007-12-18', N'Nam', N'Cầu Giấy, Hà Nội', 'CNTT'),
('3025124835', N'Nguyễn Thế Đạt', '2007-01-01', N'Nam', N'TP Vinh, Nghệ An', 'CNTT'),
('3025127453', N'Bùi Quốc Việt', '2007-11-08', N'Nam', N'Long Biên, Hà Nội', 'CNTT'),
('3025129757', N'Nguyễn Duy Khánh', '2007-03-29', N'Nam', N'Thanh Xuân, Hà Nội', 'CNTT'),
('3025131072', N'Nguyễn Trung Kiên', '2007-04-06', N'Nam', N'TP Hải Dương, Hải Dương', 'CNTT');
GO
INSERT INTO Diem(MaSV, MaMH, Diem) VALUES
('2924107135', 'JAVA', 5.5),
('2924107135', 'CSDL', 7.5),
('2924107135', 'MMT', 9.0),
('3025101635', 'JAVA', 9.0),
('3025101635', 'CSDL', 5.5),
('3025101635', 'MMT', 6.5),
('3025102048', 'JAVA', 9.5),
('3025102048', 'CSDL', 9.5),
('3025102048', 'MMT', 9.0),
('3025104096', 'JAVA', 8.0),
('3025104096', 'CSDL', 9.5),
('3025104096', 'MMT', 9.0),
('3025105187', 'JAVA', 8.5),
('3025105187', 'CSDL', 9.5),
('3025105187', 'MMT', 8.5),
('3025105230', 'JAVA', 6.5),
('3025105230', 'CSDL', 5.0),
('3025105230', 'MMT', 9.5),
('3025110520', 'JAVA', 5.5),
('3025110520', 'CSDL', 5.5),
('3025110520', 'MMT', 7.0),
('3025111412', 'JAVA', 5.5),
('3025111412', 'CSDL', 8.5),
('3025111412', 'MMT', 5.0),
('3025112593', 'JAVA', 8.5),
('3025112593', 'CSDL', 7.5),
('3025112593', 'MMT', 6.5),
('3025118422', 'JAVA', 8.0),
('3025118422', 'CSDL', 7.0),
('3025118422', 'MMT', 7.5),
('3025118469', 'JAVA', 7.5),
('3025118469', 'CSDL', 8.0),
('3025118469', 'MMT', 9.0),
('3025119285', 'JAVA', 5.5),
('3025119285', 'CSDL', 7.5),
('3025119285', 'MMT', 5.5),
('3025124835', 'JAVA', 9.0),
('3025124835', 'CSDL', 9.0),
('3025124835', 'MMT', 7.0),
('3025127453', 'JAVA', 7.0),
('3025127453', 'CSDL', 8.5),
('3025127453', 'MMT', 6.0),
('3025129757', 'JAVA', 9.5),
('3025129757', 'CSDL', 7.0),
('3025129757', 'MMT', 5.0),
('3025131072', 'JAVA', 7.5),
('3025131072', 'CSDL', 7.5),
('3025131072', 'MMT', 8.5);
GO
