package usecase_quanlyyeucau.controller;

import usecase_quanlyyeucau.entity.YeuCauNhapHang;
import usecase_quanlyyeucau.service.YeuCauNhapHangService;
import usecase_quanlyyeucau.view.YeuCauNhapHangView;
import usecase_quanlyyeucau.dto.LocSiteResult;

import java.util.List;
import javax.swing.*;


public class YeuCauNhapHangController {

    private final YeuCauNhapHangService yeuCauService;
    private final YeuCauNhapHangView view;

    public YeuCauNhapHangController(YeuCauNhapHangService yeuCauService, YeuCauNhapHangView view) {
        this.yeuCauService = yeuCauService;
        this.view = view;
    }
    
    public void startSwingGUI() {
        SwingUtilities.invokeLater(() -> {
            YeuCauNhapHangView view = new YeuCauNhapHangView();
            // Truyền controller vào view nếu cần 2-way communication
            // view.setController(this); 
            view.setVisible(true);
            
            // Tự động load danh sách khi mở
            hienThiDSYeuCau();
        });
    }

    /**
     * Hiển thị danh sách yêu cầu chờ xử lý (Bước 1-2)
     */
    public void hienThiDSYeuCau() {
        List<YeuCauNhapHang> danhSach = yeuCauService.layDSYeuCauChuaXuLy();
        if (view != null) {
            view.hienThiDanhSachYeuCau(danhSach);   // ← Sửa thành dòng này
        }
    }

    /**
     * Hiển thị chi tiết yêu cầu (bao gồm danh sách mặt hàng)
     */
    public void hienThiChiTiet(Long yeuCauId) {
        if (view != null) {
            // Lấy chi tiết từ Service
            YeuCauNhapHang yeuCau = yeuCauService.getChiTietYeuCau(yeuCauId);
            
            if (yeuCau != null) {
                view.hienThiChiTietDayDu(yeuCau);
            } else {
                view.hienThiLoiPopup("Không tìm thấy yêu cầu với ID: " + yeuCauId);
            }
        }
    }
    
    /**
     * Xem chi tiết một yêu cầu (Bước 3-4)
     */
    public void xemChiTiet(Long id) {
        // Service sẽ xử lý logic lấy chi tiết, View chỉ hiển thị
        view.hienThiChiTietForm(id);
    }

    /**
     * UC003 - Lọc và phân nhóm Site (Bước 5-8)
     */
    public LocSiteResult locVaPhanNhomSite(Long yeuCauId) {
        try {
            LocSiteResult result = yeuCauService.locVaPhanNhomSite(yeuCauId);
            view.hienThiKetQuaLocSite(result);
            return result;
        } catch (Exception e) {
            view.hienThiLoiPopup("Lỗi khi lọc Site: " + e.getMessage());
            return null;
        }
    }

    /**
     * UC003 - Xác nhận và gửi yêu cầu (Bước 9-10)
     */
    public void xacNhanGuiYeuCau(Long yeuCauId, LocSiteResult result) {
        try {
            yeuCauService.xacNhanGuiYeuCau(yeuCauId, result);
            view.hienThiThanhCong("Đã lọc Site và gửi yêu cầu kiểm tra kho thành công!");
            hienThiDSYeuCau();
        } catch (Exception e) {
            view.hienThiLoiPopup("Xác nhận thất bại: " + e.getMessage());
        }
    }
}