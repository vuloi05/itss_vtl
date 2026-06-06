package shared.entity;

import java.util.ArrayList;
import java.util.List;

public class SharedYeuCau {
    private String id; // ID nội bộ hoặc Timestamp
    private String maYeuCau; // Mã yêu cầu (VD: YC20250606001)
    private String trangThai; // CHO_XU_LY, DA_LOC_SITE, CHO_PHAN_BO, DA_PHAN_BO
    private String nguoiTao;
    private String ghiChu;
    private List<SharedChiTietYeuCau> chiTietList = new ArrayList<>();

    public SharedYeuCau() {}

    public SharedYeuCau(String id, String maYeuCau, String trangThai) {
        this.id = id;
        this.maYeuCau = maYeuCau;
        this.trangThai = trangThai;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMaYeuCau() { return maYeuCau; }
    public void setMaYeuCau(String maYeuCau) { this.maYeuCau = maYeuCau; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(String nguoiTao) { this.nguoiTao = nguoiTao; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public List<SharedChiTietYeuCau> getChiTietList() { return chiTietList; }
    public void setChiTietList(List<SharedChiTietYeuCau> chiTietList) { this.chiTietList = chiTietList; }

    public void addChiTiet(SharedChiTietYeuCau ct) {
        this.chiTietList.add(ct);
    }
}
