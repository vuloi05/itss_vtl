package dao;

public interface DanhMucHangSiteDAO {
    
    boolean existsBySiteMaSiteAndMaHang(String maSite, String maHang);
    
    }