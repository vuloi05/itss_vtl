package shared.database;

import shared.entity.*;
import java.util.ArrayList;
import java.util.List;

public class SharedDataStore {
    private static SharedDataStore instance;

    private List<SharedYeuCau> yeuCauList = new ArrayList<>();
    private List<SharedDonHang> donHangList = new ArrayList<>();

    private SharedDataStore() {
        initInitialData();
    }

    public static synchronized SharedDataStore getInstance() {
        if (instance == null) {
            instance = new SharedDataStore();
        }
        return instance;
    }

    private void initInitialData() {
        // Có thể thêm dữ liệu mẫu ban đầu ở đây nếu muốn hệ thống có data khi vừa bật
    }

    // ---- API Yêu Cầu Nhập Hàng ----
    public List<SharedYeuCau> getAllYeuCau() {
        return new ArrayList<>(yeuCauList);
    }

    public void addYeuCau(SharedYeuCau yc) {
        this.yeuCauList.add(yc);
    }

    public void updateYeuCauStatus(String maYeuCau, String newStatus) {
        for (SharedYeuCau yc : yeuCauList) {
            if (yc.getMaYeuCau().equals(maYeuCau)) {
                yc.setTrangThai(newStatus);
                break;
            }
        }
    }

    // ---- API Đơn Đặt Hàng ----
    public List<SharedDonHang> getAllDonHang() {
        return new ArrayList<>(donHangList);
    }

    public void addDonHang(SharedDonHang dh) {
        this.donHangList.add(dh);
    }

    public void updateDonHangStatus(String maDonHang, String newStatus) {
        for (SharedDonHang dh : donHangList) {
            if (dh.getId().equals(maDonHang)) {
                dh.setTrangThai(newStatus);
                break;
            }
        }
    }
}
