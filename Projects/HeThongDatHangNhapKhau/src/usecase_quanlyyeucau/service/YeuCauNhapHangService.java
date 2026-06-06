package usecase_quanlyyeucau.service;

import usecase_quanlyyeucau.dao.DanhMucHangSiteDAO;
import usecase_quanlyyeucau.dao.SiteDAO;
import usecase_quanlyyeucau.dao.YeuCauNhapHangDAO;
import usecase_quanlyyeucau.entity.ChiTietYeuCau;
import usecase_quanlyyeucau.entity.Site;
import usecase_quanlyyeucau.entity.YeuCauNhapHang;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import usecase_quanlyyeucau.dto.LocSiteResult;           // Sẽ tạo sau
import usecase_quanlyyeucau.dto.SiteGroupDTO;           // Sẽ tạo sau

public class YeuCauNhapHangService {

    private final YeuCauNhapHangDAO yeuCauNhapHangDAO;
    private final SiteDAO siteDAO;
    private final DanhMucHangSiteDAO danhMucHangSiteDAO;

    // Constructor Injection
    public YeuCauNhapHangService(YeuCauNhapHangDAO yeuCauNhapHangDAO, 
                                 SiteDAO siteDAO, 
                                 DanhMucHangSiteDAO danhMucHangSiteDAO) {
        this.yeuCauNhapHangDAO = yeuCauNhapHangDAO;
        this.siteDAO = siteDAO;
        this.danhMucHangSiteDAO = danhMucHangSiteDAO;
    }

    /**
     * UC003 - Bước 2: Lấy danh sách yêu cầu chờ xử lý
     */
    public List<YeuCauNhapHang> layDSYeuCauChuaXuLy() {
        return yeuCauNhapHangDAO.findByTrangThai("CHO_XU_LY");
    }
    
    public YeuCauNhapHang getChiTietYeuCau(Long id) {
        return yeuCauNhapHangDAO.findById(id).orElse(null);
    }

    /**
     * UC003 - Bước 4,5,6,7: Lọc và phân nhóm Site theo mặt hàng
     */
    public LocSiteResult locVaPhanNhomSite(Long yeuCauId) {
        // Lấy yêu cầu
        YeuCauNhapHang yeuCau = yeuCauNhapHangDAO.findById(yeuCauId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu với id: " + yeuCauId));

        List<ChiTietYeuCau> chiTiets = yeuCau.getChiTietYeuCaus();
        
        // Lấy danh sách mã hàng cần tìm
        List<String> maHangs = new ArrayList<>();
        for (ChiTietYeuCau ct : chiTiets) {
            maHangs.add(ct.getMaHang());
        }

        // Tìm các Site có ít nhất một mặt hàng
        List<Site> cacSite = siteDAO.findSitesByMaHangs(maHangs);

        List<SiteGroupDTO> siteGroups = new ArrayList<>();
        Set<String> maHangDaCoSite = new HashSet<>();

        // Với mỗi Site, lọc ra các mặt hàng mà Site đó cung cấp
        for (Site site : cacSite) {
            List<ChiTietYeuCau> hangCuaSite = new ArrayList<>();

            for (ChiTietYeuCau ct : chiTiets) {
                boolean tonTai = danhMucHangSiteDAO.existsBySiteMaSiteAndMaHang(
                    site.getMaSite(), ct.getMaHang());
                
                if (tonTai) {
                    hangCuaSite.add(ct);
                    maHangDaCoSite.add(ct.getMaHang());
                }
            }

            if (!hangCuaSite.isEmpty()) {
                siteGroups.add(new SiteGroupDTO(site, hangCuaSite));
            }
        }

        // Tìm mặt hàng không có Site nào
        List<String> maHangKhongCoSite = new ArrayList<>();
        for (ChiTietYeuCau ct : chiTiets) {
            if (!maHangDaCoSite.contains(ct.getMaHang())) {
                maHangKhongCoSite.add(ct.getMaHang());
            }
        }

        return new LocSiteResult(yeuCauId, siteGroups, maHangKhongCoSite);
    }

    /**
     * UC003 - Bước 9,10: Xác nhận và gửi yêu cầu
     */
    public void xacNhanGuiYeuCau(Long yeuCauId, LocSiteResult result) {
        if (!result.getMaHangKhongCoSite().isEmpty()) {
            throw new RuntimeException("Có mặt hàng không tìm thấy Site nào: " + result.getMaHangKhongCoSite());
        }

        YeuCauNhapHang yeuCau = yeuCauNhapHangDAO.findById(yeuCauId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy yêu cầu"));

        yeuCau.setTrangThai("CHO_PHAN_BO");
        yeuCauNhapHangDAO.save(yeuCau);

        System.out.println("Đã gửi yêu cầu kiểm tra kho đến " + result.getSiteGroups().size() + " Site.");
    }
}