package usecase_quanlyyeucau.entity;

import java.util.ArrayList;
import java.util.List;

public class YeuCauNhapHang {
    
    private Long id;
    private String maYeuCau;
    private String trangThai;           // CHO_XU_LY, DA_XU_LY, LOI
    private List<ChiTietYeuCau> chiTietYeuCaus = new ArrayList<>();

    // Constructors
    public YeuCauNhapHang() {}
    
    public YeuCauNhapHang(String maYeuCau, String trangThai) {
        this.maYeuCau = maYeuCau;
        this.trangThai = trangThai;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMaYeuCau() { return maYeuCau; }
    public void setMaYeuCau(String maYeuCau) { this.maYeuCau = maYeuCau; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public List<ChiTietYeuCau> getChiTietYeuCaus() { return chiTietYeuCaus; }
    public void setChiTietYeuCaus(List<ChiTietYeuCau> chiTietYeuCaus) {
        this.chiTietYeuCaus = chiTietYeuCaus;
    }
}