package usecase_quanlyyeucau.dao;

import usecase_quanlyyeucau.entity.Site;
import java.util.List;

public interface SiteDAO {
    
    List<Site> findSitesByMaHangs(List<String> maHangs);
    
    // Tìm Site theo mã
    Site findByMaSite(String maSite);
}