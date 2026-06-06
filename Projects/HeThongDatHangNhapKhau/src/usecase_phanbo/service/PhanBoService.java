package usecase_phanbo.service;

import usecase_phanbo.dao.IKetQuaPhanBoDAO;
import usecase_phanbo.dao.IThongTinKhoDAO;
import usecase_phanbo.dao.IThongTinSiteDAO;
import usecase_phanbo.dao.IYeuCauNhapHangDAO;
import usecase_phanbo.dao.MockKetQuaPhanBoDAO;
import usecase_phanbo.dao.MockThongTinKhoDAO;
import usecase_phanbo.dao.MockThongTinSiteDAO;
import usecase_phanbo.dao.MockYeuCauNhapHangDAO;
import usecase_phanbo.entity.DonHang;
import usecase_phanbo.entity.KetQuaPhanBo;
import usecase_phanbo.entity.MatHang;
import usecase_phanbo.entity.YeuCauNhapHang;
import usecase_phanbo.strategy.GreedyPhanBoStrategy;
import usecase_phanbo.strategy.IPhanBoStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp xử lý nghiệp vụ chính - Phân bổ tự động.
 * Đã được refactor áp dụng Strategy Pattern và Dependency Inversion Principle.
 */
public class PhanBoService {

    private IYeuCauNhapHangDAO yeuCauDAO;
    private IThongTinKhoDAO thongTinKhoDAO;
    private IThongTinSiteDAO thongTinSiteDAO;
    private IKetQuaPhanBoDAO ketQuaDAO;
    
    private IPhanBoStrategy phanBoStrategy;

    // Default constructor for ease of use in UI
    public PhanBoService() {
        this.yeuCauDAO = new MockYeuCauNhapHangDAO();
        this.thongTinKhoDAO = new MockThongTinKhoDAO();
        this.thongTinSiteDAO = new MockThongTinSiteDAO();
        this.ketQuaDAO = new MockKetQuaPhanBoDAO();
        this.phanBoStrategy = new GreedyPhanBoStrategy();
    }

    // Constructor cho phép inject Dependency (hỗ trợ Unit Test & Strategy mới)
    public PhanBoService(IYeuCauNhapHangDAO yeuCauDAO, IThongTinKhoDAO thongTinKhoDAO,
                         IThongTinSiteDAO thongTinSiteDAO, IKetQuaPhanBoDAO ketQuaDAO,
                         IPhanBoStrategy phanBoStrategy) {
        this.yeuCauDAO = yeuCauDAO;
        this.thongTinKhoDAO = thongTinKhoDAO;
        this.thongTinSiteDAO = thongTinSiteDAO;
        this.ketQuaDAO = ketQuaDAO;
        this.phanBoStrategy = phanBoStrategy;
    }

    public List<YeuCauNhapHang> layDSYCSanSang() {
        return yeuCauDAO.findByTrangThai("CHO_PHAN_BO");
    }

    public YeuCauNhapHang layChiTiet(String yeuCauID) {
        return yeuCauDAO.findById(yeuCauID);
    }

    public List<KetQuaPhanBo> tinhToanPhanBoTuDong(String yeuCauID) {
        YeuCauNhapHang yeuCau = yeuCauDAO.findById(yeuCauID);
        if (yeuCau == null) {
            return new ArrayList<>();
        }

        List<KetQuaPhanBo> tatCaKetQua = new ArrayList<>();
        List<MatHang> dsMatHang = yeuCau.layDSMatHang();

        for (MatHang mh : dsMatHang) {
            // Sử dụng Strategy thay vì hardcode thuật toán Greedy
            List<KetQuaPhanBo> ketQuaChoMH = phanBoStrategy.tinhPhanBo(mh, thongTinKhoDAO, thongTinSiteDAO);
            tatCaKetQua.addAll(ketQuaChoMH);
        }

        return tatCaKetQua;
    }

    public List<DonHang> luuVaTaoDon(List<KetQuaPhanBo> dsKetQua, String yeuCauID) {
        ketQuaDAO.saveAll(dsKetQua);
        yeuCauDAO.updateTrangThai(yeuCauID, "DA_PHAN_BO");
        
        // GRASP Creator/Information Expert
        List<DonHang> dsDonHang = DonHang.taoDuThaoDonHang(dsKetQua);
        
        // Save to SharedDataStore
        for (DonHang dh : dsDonHang) {
            shared.entity.SharedDonHang sdh = new shared.entity.SharedDonHang(
                dh.getMaDonHang(), yeuCauID, dh.getMaSite(), "Site " + dh.getMaSite()
            );
            sdh.setTrangThai("CHO_NHAP_KHO");
            for (KetQuaPhanBo kq : dsKetQua) {
                if (kq.getMaSite().equals(dh.getMaSite())) {
                    sdh.addChiTiet(new shared.entity.SharedChiTietDonHang(kq.getMaHang(), kq.getTenHang(), kq.getSoLuongPhanBo()));
                }
            }
            shared.database.SharedDataStore.getInstance().addDonHang(sdh);
        }

        System.out.println("[PhanBoService] Đã lưu kết quả và tạo " + dsDonHang.size() + " dự thảo đơn hàng.");
        return dsDonHang;
    }
}
