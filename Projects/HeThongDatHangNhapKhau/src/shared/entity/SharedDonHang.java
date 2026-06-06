package shared.entity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SharedDonHang {
    private String id;
    private String maYeuCauGoc;
    private String maSite;
    private String tenSite;
    private Date ngayTao;
    private String trangThai; // CHO_NHAP_KHO, DA_GUI, DANG_XU_LY, v.v.
    private int phuongTienVanTai;
    private List<SharedChiTietDonHang> chiTietList = new ArrayList<>();

    public SharedDonHang() {}

    public SharedDonHang(String id, String maYeuCauGoc, String maSite, String tenSite) {
        this.id = id;
        this.maYeuCauGoc = maYeuCauGoc;
        this.maSite = maSite;
        this.tenSite = tenSite;
        this.ngayTao = new Date();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMaYeuCauGoc() { return maYeuCauGoc; }
    public void setMaYeuCauGoc(String maYeuCauGoc) { this.maYeuCauGoc = maYeuCauGoc; }

    public String getMaSite() { return maSite; }
    public void setMaSite(String maSite) { this.maSite = maSite; }

    public String getTenSite() { return tenSite; }
    public void setTenSite(String tenSite) { this.tenSite = tenSite; }

    public Date getNgayTao() { return ngayTao; }
    public void setNgayTao(Date ngayTao) { this.ngayTao = ngayTao; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public int getPhuongTienVanTai() { return phuongTienVanTai; }
    public void setPhuongTienVanTai(int phuongTienVanTai) { this.phuongTienVanTai = phuongTienVanTai; }

    public List<SharedChiTietDonHang> getChiTietList() { return chiTietList; }
    public void setChiTietList(List<SharedChiTietDonHang> chiTietList) { this.chiTietList = chiTietList; }

    public void addChiTiet(SharedChiTietDonHang ct) {
        this.chiTietList.add(ct);
    }
}
