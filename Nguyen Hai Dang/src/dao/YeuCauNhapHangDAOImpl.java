package dao;

import entity.YeuCauNhapHang;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class YeuCauNhapHangDAOImpl implements YeuCauNhapHangDAO {
    
    private final HashMap<Long, YeuCauNhapHang> data = new HashMap<>();
    private Long currentId = 1L;

    public YeuCauNhapHangDAOImpl() {
        initMockData();
    }

    private void initMockData() {
        // Yêu cầu 1 - Đủ hàng
        YeuCauNhapHang yc1 = new YeuCauNhapHang("YC20250604001", "CHO_XU_LY");
        yc1.setChiTietYeuCaus(List.of(
            createChiTiet("MH001", 500, "Cái"),
            createChiTiet("MH002", 800, "Cái")
        ));
        save(yc1);

        // Yêu cầu 2 - Có mặt hàng thiếu
        YeuCauNhapHang yc2 = new YeuCauNhapHang("YC20250604002", "CHO_XU_LY");
        yc2.setChiTietYeuCaus(List.of(
            createChiTiet("MH005", 300, "Cái"),
            createChiTiet("MH003", 1500, "Cái")
        ));
        save(yc2);

        // Yêu cầu 3 - Đã xử lý
        YeuCauNhapHang yc3 = new YeuCauNhapHang("YC20250604003", "DA_XU_LY");
        yc3.setChiTietYeuCaus(List.of(createChiTiet("MH001", 200, "Cái")));
        save(yc3);
    }

    private entity.ChiTietYeuCau createChiTiet(String maHang, int soLuong, String donVi) {
        entity.ChiTietYeuCau ct = new entity.ChiTietYeuCau();
        ct.setMaHang(maHang);
        ct.setSoLuong(soLuong);
        ct.setDonVi(donVi);
        return ct;
    }

    @Override
    public List<YeuCauNhapHang> findByTrangThai(String trangThai) {
        List<YeuCauNhapHang> result = new ArrayList<>();
        for (YeuCauNhapHang yc : data.values()) {
            if (yc.getTrangThai().equals(trangThai)) {
                result.add(yc);
            }
        }
        return result;
    }

    @Override
    public Optional<YeuCauNhapHang> findById(Long id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public YeuCauNhapHang save(YeuCauNhapHang yeuCau) {
        if (yeuCau.getId() == null) {
            yeuCau.setId(currentId++);
        }
        data.put(yeuCau.getId(), yeuCau);
        return yeuCau;
    }
}