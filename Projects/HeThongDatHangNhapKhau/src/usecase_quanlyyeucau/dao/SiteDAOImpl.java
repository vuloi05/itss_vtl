package usecase_quanlyyeucau.dao;

import usecase_quanlyyeucau.entity.Site;
import java.util.ArrayList;
import java.util.List;

public class SiteDAOImpl implements SiteDAO {
    
    private final List<Site> sites = new ArrayList<>();

    public SiteDAOImpl() {
        initMockData();
    }

    private void initMockData() {
        sites.add(new Site("S01", "Site Nhật Bản", "Japan"));
        sites.add(new Site("S02", "Site Hàn Quốc", "Korea"));
        sites.add(new Site("S03", "Site Trung Quốc", "China"));
        sites.add(new Site("S04", "Site Đài Loan", "Taiwan"));
        sites.add(new Site("S05", "Site Singapore", "Singapore"));
        sites.add(new Site("S06", "Site Malaysia", "Malaysia"));
        sites.add(new Site("S07", "Site Thái Lan", "Thailand"));
    }

    @Override
    public List<Site> findSitesByMaHangs(List<String> maHangs) {
        // Hiện tại trả về tất cả Site (có thể lọc sau)
        return new ArrayList<>(sites);
    }

    @Override
    public Site findByMaSite(String maSite) {
        return sites.stream()
                .filter(s -> s.getMaSite().equals(maSite))
                .findFirst()
                .orElse(null);
    }

    // Getter để test
    public List<Site> getAllSites() {
        return new ArrayList<>(sites);
    }
}