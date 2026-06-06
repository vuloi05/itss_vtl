package usecase_quanlyyeucau.dao;

public interface DanhMucHangSiteDAO {
    
    boolean existsBySiteMaSiteAndMaHang(String maSite, String maHang);
    
    }