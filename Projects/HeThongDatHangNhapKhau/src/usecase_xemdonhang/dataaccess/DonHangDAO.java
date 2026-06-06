package usecase_xemdonhang.dataaccess;

import java.util.ArrayList;
import java.util.List;
import java.util.Date;

import usecase_xemdonhang.domainmodel.DonHang;
import usecase_xemdonhang.domainmodel.Site;
import shared.database.SharedDataStore;
import shared.entity.SharedDonHang;

public class DonHangDAO implements IDonHangDAO {

    public DonHangDAO() {}

    @Override
    public List<DonHang> findAll(int page, int pageSize) {
        List<DonHang> dsDonHang = new ArrayList<>();
        List<SharedDonHang> sharedList = SharedDataStore.getInstance().getAllDonHang();
        
        for (SharedDonHang sdh : sharedList) {
            String status = sdh.getTrangThai();
            if ("CHO_NHAP_KHO".equals(status)) status = "DANG_XU_LY";
            else if ("DA_GUI".equals(status)) status = "CHO_NHAP_KHO";
            
            DonHang dh = new DonHang(
                sdh.getId(), sdh.getMaSite(), sdh.getTenSite(), sdh.getChiTietList().size(), 
                "Tàu", sdh.getNgayTao(), new Date(), status
            );
            dsDonHang.add(dh);
        }
        return dsDonHang;
    }

    @Override
    public DonHang findByCode(String maDonHang) {
        List<DonHang> list = findAll(1, 100);
        for (DonHang dh : list) {
            if (dh.getMaDonHang().equals(maDonHang)) return dh;
        }
        return null;
    }
    
    @Override
    public List<DonHang> findByFilters(String keyword, String trangThai, String phuongTienVT) {
        return findAll(1, 100);
    }

    @Override
    public int countAll() {
        return findAll(1, 100).size();
    }

    @Override
    public Site findSiteByCode(String maSite) {
        return new Site(maSite, "Site " + maSite, 30, 5);
    }
}