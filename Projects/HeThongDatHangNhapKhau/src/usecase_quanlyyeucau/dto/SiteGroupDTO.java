package usecase_quanlyyeucau.dto;

import usecase_quanlyyeucau.entity.ChiTietYeuCau;
import usecase_quanlyyeucau.entity.Site;
import java.util.List;

public class SiteGroupDTO {
    
    private Site site;
    private List<ChiTietYeuCau> chiTietList;

    // Constructors
    public SiteGroupDTO() {}

    public SiteGroupDTO(Site site, List<ChiTietYeuCau> chiTietList) {
        this.site = site;
        this.chiTietList = chiTietList;
    }

    // Getters & Setters
    public Site getSite() {
        return site;
    }

    public void setSite(Site site) {
        this.site = site;
    }

    public List<ChiTietYeuCau> getChiTietList() {
        return chiTietList;
    }

    public void setChiTietList(List<ChiTietYeuCau> chiTietList) {
        this.chiTietList = chiTietList;
    }
}