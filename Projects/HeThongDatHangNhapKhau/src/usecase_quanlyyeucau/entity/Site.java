package usecase_quanlyyeucau.entity;

public class Site {
    
    private String maSite;
    private String tenSite;
    private String quocGia;

    // Constructors
    public Site() {}
    
    public Site(String maSite, String tenSite, String quocGia) {
        this.maSite = maSite;
        this.tenSite = tenSite;
        this.quocGia = quocGia;
    }

    // Getters & Setters
    public String getMaSite() { return maSite; }
    public void setMaSite(String maSite) { this.maSite = maSite; }

    public String getTenSite() { return tenSite; }
    public void setTenSite(String tenSite) { this.tenSite = tenSite; }

    public String getQuocGia() { return quocGia; }
    public void setQuocGia(String quocGia) { this.quocGia = quocGia; }
}