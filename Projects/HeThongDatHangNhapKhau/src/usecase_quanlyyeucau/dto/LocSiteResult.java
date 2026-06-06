package usecase_quanlyyeucau.dto;

import usecase_quanlyyeucau.entity.Site;
import java.util.List;

public class LocSiteResult {
    
    private Long yeuCauId;
    private List<SiteGroupDTO> siteGroups;
    private List<String> maHangKhongCoSite;

    // Constructors
    public LocSiteResult() {}

    public LocSiteResult(Long yeuCauId, List<SiteGroupDTO> siteGroups, List<String> maHangKhongCoSite) {
        this.yeuCauId = yeuCauId;
        this.siteGroups = siteGroups;
        this.maHangKhongCoSite = maHangKhongCoSite;
    }

    // Getters & Setters
    public Long getYeuCauId() {
        return yeuCauId;
    }

    public void setYeuCauId(Long yeuCauId) {
        this.yeuCauId = yeuCauId;
    }

    public List<SiteGroupDTO> getSiteGroups() {
        return siteGroups;
    }

    public void setSiteGroups(List<SiteGroupDTO> siteGroups) {
        this.siteGroups = siteGroups;
    }

    public List<String> getMaHangKhongCoSite() {
        return maHangKhongCoSite;
    }

    public void setMaHangKhongCoSite(List<String> maHangKhongCoSite) {
        this.maHangKhongCoSite = maHangKhongCoSite;
    }
}