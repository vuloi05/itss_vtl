
import controller.YeuCauNhapHangController;
import dao.DanhMucHangSiteDAOImpl;
import dao.SiteDAOImpl;
import dao.YeuCauNhapHangDAOImpl;
import entity.ChiTietYeuCau;
import entity.YeuCauNhapHang;
import service.YeuCauNhapHangService;
import view.YeuCauNhapHangView;

import javax.swing.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        
        // 1. Khởi tạo DAO
        YeuCauNhapHangDAOImpl yeuCauDAO = new YeuCauNhapHangDAOImpl();
        SiteDAOImpl siteDAO = new SiteDAOImpl();
        DanhMucHangSiteDAOImpl danhMucDAO = new DanhMucHangSiteDAOImpl();

        // 2. Khởi tạo Service
        YeuCauNhapHangService service = new YeuCauNhapHangService(yeuCauDAO, siteDAO, danhMucDAO);

        // 3. Khởi tạo View & Controller
        YeuCauNhapHangView view = new YeuCauNhapHangView();
        YeuCauNhapHangController controller = new YeuCauNhapHangController(service, view);
        view.setController(controller);

        // ================== TẠO DỮ LIỆU GIẢ LẬP ==================
        createSampleData(yeuCauDAO);

        // Chạy giao diện
        SwingUtilities.invokeLater(() -> {
            view.setVisible(true);
            controller.hienThiDSYeuCau();   // Load danh sách ngay khi mở
        });
    }

    private static void createSampleData(YeuCauNhapHangDAOImpl yeuCauDAO) {
        YeuCauNhapHang yc1 = new YeuCauNhapHang("YC20250604001", "CHO_XU_LY");
        
        List<ChiTietYeuCau> chiTiets = new ArrayList<>();
        chiTiets.add(new ChiTietYeuCau("MH001", 100, "Cái", LocalDate.of(2025, 6, 20)));
        chiTiets.add(new ChiTietYeuCau("MH002", 50, "Hộp", LocalDate.of(2025, 6, 25)));
        
        yc1.setChiTietYeuCaus(chiTiets);
        
        yeuCauDAO.save(yc1);   // Lưu vào DAO
        
        System.out.println("Đã tạo dữ liệu mẫu: " + yc1.getMaYeuCau());
    }
}