package usecase_quanlyyeucau.dao;

import usecase_quanlyyeucau.entity.YeuCauNhapHang;
import shared.database.SharedDataStore;
import shared.entity.SharedYeuCau;
import shared.entity.SharedChiTietYeuCau;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class YeuCauNhapHangDAOImpl implements YeuCauNhapHangDAO {
    
    public YeuCauNhapHangDAOImpl() {
    }

    private usecase_quanlyyeucau.entity.ChiTietYeuCau createChiTiet(String maHang, int soLuong, String donVi) {
        usecase_quanlyyeucau.entity.ChiTietYeuCau ct = new usecase_quanlyyeucau.entity.ChiTietYeuCau();
        ct.setMaHang(maHang);
        ct.setSoLuong(soLuong);
        ct.setDonVi(donVi);
        return ct;
    }

    @Override
    public List<YeuCauNhapHang> findByTrangThai(String trangThai) {
        List<YeuCauNhapHang> result = new ArrayList<>();
        List<SharedYeuCau> sharedList = SharedDataStore.getInstance().getAllYeuCau();
        long fakeId = 1L;
        for (SharedYeuCau syc : sharedList) {
            if (syc.getTrangThai().equals(trangThai)) {
                YeuCauNhapHang yc = new YeuCauNhapHang(syc.getMaYeuCau(), syc.getTrangThai());
                yc.setId(fakeId++); // just for UI purpose
                List<usecase_quanlyyeucau.entity.ChiTietYeuCau> chiTietList = new ArrayList<>();
                for (SharedChiTietYeuCau sct : syc.getChiTietList()) {
                    chiTietList.add(createChiTiet(sct.getMaSanPham(), sct.getSoLuong(), "Cái"));
                }
                yc.setChiTietYeuCaus(chiTietList);
                result.add(yc);
            }
        }
        return result;
    }

    @Override
    public Optional<YeuCauNhapHang> findById(Long id) {
        // Find by fake id? Actually the controller uses findById after getting the list
        // Let's just fetch all and find by UI ID
        List<YeuCauNhapHang> all = findByTrangThai("CHO_XU_LY");
        for (YeuCauNhapHang yc : all) {
            if (yc.getId().equals(id)) return Optional.of(yc);
        }
        return Optional.empty();
    }

    @Override
    public YeuCauNhapHang save(YeuCauNhapHang yeuCau) {
        // Update status in SharedDataStore
        SharedDataStore.getInstance().updateYeuCauStatus(yeuCau.getMaYeuCau(), yeuCau.getTrangThai());
        return yeuCau;
    }
}