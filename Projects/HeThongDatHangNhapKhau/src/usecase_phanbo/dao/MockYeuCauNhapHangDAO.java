package usecase_phanbo.dao;

import usecase_phanbo.entity.MatHang;
import usecase_phanbo.entity.YeuCauNhapHang;
import shared.database.SharedDataStore;
import shared.entity.SharedYeuCau;
import shared.entity.SharedChiTietYeuCau;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MockYeuCauNhapHangDAO implements IYeuCauNhapHangDAO {
    @Override
    public List<YeuCauNhapHang> findByTrangThai(String trangThai) {
        List<YeuCauNhapHang> result = new ArrayList<>();
        List<SharedYeuCau> sharedList = SharedDataStore.getInstance().getAllYeuCau();
        
        for (SharedYeuCau syc : sharedList) {
            if (trangThai.equals(syc.getTrangThai())) {
                List<MatHang> matHangs = new ArrayList<>();
                for (SharedChiTietYeuCau sct : syc.getChiTietList()) {
                                        java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.add(java.util.Calendar.DAY_OF_MONTH, 30);
                    matHangs.add(new MatHang(sct.getMaSanPham(), sct.getTenSanPham(), sct.getSoLuong(), "Cái", cal.getTime()));
                }
                YeuCauNhapHang yc = new YeuCauNhapHang(syc.getMaYeuCau(), new Date(), syc.getTrangThai(), matHangs);
                result.add(yc);
            }
        }
        return result;
    }

    @Override
    public YeuCauNhapHang findById(String yeuCauID) {
        List<SharedYeuCau> sharedList = SharedDataStore.getInstance().getAllYeuCau();
        for (SharedYeuCau syc : sharedList) {
            if (syc.getMaYeuCau().equals(yeuCauID)) {
                List<MatHang> matHangs = new ArrayList<>();
                for (SharedChiTietYeuCau sct : syc.getChiTietList()) {
                                        java.util.Calendar cal = java.util.Calendar.getInstance();
                    cal.add(java.util.Calendar.DAY_OF_MONTH, 30);
                    matHangs.add(new MatHang(sct.getMaSanPham(), sct.getTenSanPham(), sct.getSoLuong(), "Cái", cal.getTime()));
                }
                return new YeuCauNhapHang(syc.getMaYeuCau(), new Date(), syc.getTrangThai(), matHangs);
            }
        }
        return null;
    }

    @Override
    public void updateTrangThai(String yeuCauID, String trangThaiMoi) {
        SharedDataStore.getInstance().updateYeuCauStatus(yeuCauID, trangThaiMoi);
    }
}