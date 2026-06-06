package usecase_quanlyyeucau.entity;

import java.time.LocalDate;

public class ChiTietYeuCau {
    
    private Long id;
    private String maHang;
    private int soLuong;
    private String donVi;
    private LocalDate ngayMongMuon;

    private YeuCauNhapHang yeuCauNhapHang;   // Quan hệ ngược

    // Constructors
    public ChiTietYeuCau() {}

    public ChiTietYeuCau(String maHang, int soLuong, String donVi, LocalDate ngayMongMuon) {
        this.maHang = maHang;
        this.soLuong = soLuong;
        this.donVi = donVi;
        this.ngayMongMuon = ngayMongMuon;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMaHang() { return maHang; }
    public void setMaHang(String maHang) { this.maHang = maHang; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

    public String getDonVi() { return donVi; }
    public void setDonVi(String donVi) { this.donVi = donVi; }

    public LocalDate getNgayMongMuon() { return ngayMongMuon; }
    public void setNgayMongMuon(LocalDate ngayMongMuon) { this.ngayMongMuon = ngayMongMuon; }

    public YeuCauNhapHang getYeuCauNhapHang() { return yeuCauNhapHang; }
    public void setYeuCauNhapHang(YeuCauNhapHang yeuCauNhapHang) {
        this.yeuCauNhapHang = yeuCauNhapHang;
    }
}