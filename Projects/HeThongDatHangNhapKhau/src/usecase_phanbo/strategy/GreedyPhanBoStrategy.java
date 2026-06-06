package usecase_phanbo.strategy;

import usecase_phanbo.dao.IThongTinKhoDAO;
import usecase_phanbo.dao.IThongTinSiteDAO;
import usecase_phanbo.entity.KetQuaPhanBo;
import usecase_phanbo.entity.MatHang;
import usecase_phanbo.entity.ThongTinKho;
import usecase_phanbo.entity.ThongTinSite;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class GreedyPhanBoStrategy implements IPhanBoStrategy {

    @Override
    public List<KetQuaPhanBo> tinhPhanBo(MatHang matHang, IThongTinKhoDAO khoDAO, IThongTinSiteDAO siteDAO) {
        List<KetQuaPhanBo> ketQuaList = new ArrayList<>();
        int soLuongYeuCau = matHang.getSoLuongYeuCau();
        Date ngayMongMuon = matHang.getNgayNhanMongMuon();

        // Bước 1: Lấy DS site có tồn kho
        List<ThongTinKho> dsTonKho = khoDAO.findByMaHang(matHang.getMaHang());
        List<String> dsMaSite = new ArrayList<>();
        for (ThongTinKho ttk : dsTonKho) {
            dsMaSite.add(ttk.getMaSite());
        }
        List<ThongTinSite> dsSite = siteDAO.findByDSSiteID(dsMaSite);

        // Bước 2: Lọc Site kịp deadline bằng Tàu
        List<SiteVoiTonKho> dsSiteTau = locSiteKipDeadlineBangTau(dsTonKho, dsSite, ngayMongMuon);
        sapXepTheoSLKhoGiamDan(dsSiteTau);

        int slDaPhanBo = 0;
        slDaPhanBo = chonSiteItNhatDuSL(dsSiteTau, soLuongYeuCau, slDaPhanBo, matHang, "Tàu", ketQuaList);

        int slConThieu = tinhSLConThieu(soLuongYeuCau, slDaPhanBo);

        // Nếu chưa đủ -> Lọc Site kịp deadline bằng Hàng Không
        if (slConThieu > 0) {
            List<SiteVoiTonKho> dsSiteHK = locSiteKipDeadlineBangHangKhong(dsTonKho, dsSite, ngayMongMuon, dsSiteTau);
            sapXepTheoSLKhoGiamDan(dsSiteHK);
            slDaPhanBo = chonSiteItNhatDuSL(dsSiteHK, soLuongYeuCau, slDaPhanBo, matHang, "Hàng không", ketQuaList);
            slConThieu = tinhSLConThieu(soLuongYeuCau, slDaPhanBo);
        }

        // Nếu vẫn thiếu -> Tạo cảnh báo thiếu hàng
        if (slConThieu > 0) {
            KetQuaPhanBo canhBao = KetQuaPhanBo.taoKetQuaThieuHang(
                    matHang.getMaHang(), matHang.getTenHang(), slConThieu);
            ketQuaList.add(canhBao);
        }

        return ketQuaList;
    }

    private List<SiteVoiTonKho> locSiteKipDeadlineBangTau(List<ThongTinKho> dsTonKho,
                                                          List<ThongTinSite> dsSite,
                                                          Date ngayMongMuon) {
        List<SiteVoiTonKho> result = new ArrayList<>();
        Date homNay = new Date();

        for (ThongTinKho ttk : dsTonKho) {
            ThongTinSite site = timSite(dsSite, ttk.getMaSite());
            if (site != null) {
                Date ngayGiaoDuKien = addDays(homNay, site.getSoNgayGiaoTau());
                if (!ngayGiaoDuKien.after(ngayMongMuon)) {
                    result.add(new SiteVoiTonKho(site, ttk, "Tàu", ngayGiaoDuKien));
                }
            }
        }
        return result;
    }

    private List<SiteVoiTonKho> locSiteKipDeadlineBangHangKhong(List<ThongTinKho> dsTonKho,
                                                                List<ThongTinSite> dsSite,
                                                                Date ngayMongMuon,
                                                                List<SiteVoiTonKho> daDungTau) {
        List<SiteVoiTonKho> result = new ArrayList<>();
        Date homNay = new Date();

        List<String> daSuDung = new ArrayList<>();
        for (SiteVoiTonKho s : daDungTau) {
            daSuDung.add(s.getSite().getMaSite());
        }

        for (ThongTinKho ttk : dsTonKho) {
            if (daSuDung.contains(ttk.getMaSite())) continue;
            
            ThongTinSite site = timSite(dsSite, ttk.getMaSite());
            if (site != null) {
                Date ngayGiaoDuKien = addDays(homNay, site.getSoNgayGiaoHangKhong());
                if (!ngayGiaoDuKien.after(ngayMongMuon)) {
                    result.add(new SiteVoiTonKho(site, ttk, "Hàng không", ngayGiaoDuKien));
                }
            }
        }
        return result;
    }

    private void sapXepTheoSLKhoGiamDan(List<SiteVoiTonKho> dsSite) {
        Collections.sort(dsSite, new Comparator<SiteVoiTonKho>() {
            @Override
            public int compare(SiteVoiTonKho a, SiteVoiTonKho b) {
                return Integer.compare(b.getTonKho().getSoLuongTonKho(), a.getTonKho().getSoLuongTonKho());
            }
        });
    }

    private int chonSiteItNhatDuSL(List<SiteVoiTonKho> dsSite, int soLuongYeuCau,
                                   int slDaPhanBo, MatHang matHang,
                                   String phuongTien, List<KetQuaPhanBo> ketQuaList) {
        for (SiteVoiTonKho svtk : dsSite) {
            if (slDaPhanBo >= soLuongYeuCau) break;

            int slConThieu = soLuongYeuCau - slDaPhanBo;
            int slLayTuSiteNay = Math.min(svtk.getTonKho().getSoLuongTonKho(), slConThieu);

            KetQuaPhanBo kq = KetQuaPhanBo.taoKetQua(
                    matHang.getMaHang(),
                    matHang.getTenHang(),
                    svtk.getSite().getMaSite(),
                    svtk.getSite().getTenSite(),
                    svtk.getTonKho().getSoLuongTonKho(),
                    slLayTuSiteNay,
                    phuongTien,
                    svtk.getNgayGiaoDuKien()
            );
            ketQuaList.add(kq);
            slDaPhanBo += slLayTuSiteNay;
        }
        return slDaPhanBo;
    }

    private int tinhSLConThieu(int soLuongYeuCau, int slDaPhanBo) {
        return Math.max(0, soLuongYeuCau - slDaPhanBo);
    }

    private ThongTinSite timSite(List<ThongTinSite> dsSite, String maSite) {
        for (ThongTinSite site : dsSite) {
            if (site.getMaSite().equals(maSite)) {
                return site;
            }
        }
        return null;
    }

    private Date addDays(Date date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_MONTH, days);
        return cal.getTime();
    }

    static class SiteVoiTonKho {
        private ThongTinSite site;
        private ThongTinKho tonKho;
        private String phuongTien;
        private Date ngayGiaoDuKien;

        SiteVoiTonKho(ThongTinSite site, ThongTinKho tonKho, String phuongTien, Date ngayGiaoDuKien) {
            this.site = site;
            this.tonKho = tonKho;
            this.phuongTien = phuongTien;
            this.ngayGiaoDuKien = ngayGiaoDuKien;
        }

        public ThongTinSite getSite() { return site; }
        public ThongTinKho getTonKho() { return tonKho; }
        public String getPhuongTien() { return phuongTien; }
        public Date getNgayGiaoDuKien() { return ngayGiaoDuKien; }
    }
}
