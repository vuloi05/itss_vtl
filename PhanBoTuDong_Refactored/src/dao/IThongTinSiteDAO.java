package dao;

import entity.ThongTinSite;
import java.util.List;

public interface IThongTinSiteDAO {
    List<ThongTinSite> findByDSSiteID(List<String> dsSiteID);
    ThongTinSite findById(String maSite);
    List<ThongTinSite> findAll();
}
