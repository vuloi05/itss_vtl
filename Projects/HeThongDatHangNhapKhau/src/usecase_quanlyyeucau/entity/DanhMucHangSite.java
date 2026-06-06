package usecase_quanlyyeucau.entity;

public class DanhMucHangSite {
    
    private Long id;
    private Site site;
    private String maHang;

    // Constructors
    public DanhMucHangSite() {}
    
    public DanhMucHangSite(Site site, String maHang) {
        this.site = site;
        this.maHang = maHang;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Site getSite() { return site; }
    public void setSite(Site site) { this.site = site; }

    public String getMaHang() { return maHang; }
    public void setMaHang(String maHang) { this.maHang = maHang; }
}