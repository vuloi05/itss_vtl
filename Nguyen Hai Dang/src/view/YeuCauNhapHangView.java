package view;

import controller.YeuCauNhapHangController;
import dto.LocSiteResult;
import dto.SiteGroupDTO;
import entity.ChiTietYeuCau;
import entity.Site;
import entity.YeuCauNhapHang;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class YeuCauNhapHangView extends JFrame {

    private YeuCauNhapHangController controller;
    
    private JTextArea txtChiTiet;
    private JTable tableKetQua;
    private DefaultTableModel tableModel;
    
    private Long currentYeuCauId;
    private LocSiteResult currentResult;

    private JComboBox<String> comboYeuCau; 
    public YeuCauNhapHangView() {
        initComponents();
        setTitle("Hệ Thống Xử Lý Yêu Cầu Nhập Hàng - UC003");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // ================== TOP PANEL ==================
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnDanhSach = new JButton("📋 Danh sách Yêu cầu");
        btnDanhSach.addActionListener(e -> hienThiDSYeuCau());
        topPanel.add(btnDanhSach);
        add(topPanel, BorderLayout.NORTH);

        // ================== SPLIT PANE ==================
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);

        // Bên trái: Chi tiết yêu cầu
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Chi tiết Yêu cầu"));

        // ComboBox chọn yêu cầu
        JPanel selectPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectPanel.add(new JLabel("Chọn Yêu cầu: "));
        comboYeuCau = new JComboBox<>();
        comboYeuCau.addActionListener(e -> {
            String selected = (String) comboYeuCau.getSelectedItem();
            if (selected != null && selected.contains("ID:")) {
                try {
                    String idStr = selected.split("\\|")[0].replace("ID:", "").trim();
                    currentYeuCauId = Long.parseLong(idStr);
                    hienThiChiTietForm(currentYeuCauId);
                } catch (Exception ex) {
                    // ignore
                }
            }
        });
        selectPanel.add(comboYeuCau);

        leftPanel.add(selectPanel, BorderLayout.NORTH);

        txtChiTiet = new JTextArea();
        txtChiTiet.setEditable(false);
        leftPanel.add(new JScrollPane(txtChiTiet), BorderLayout.CENTER);

        // Bên phải: Kết quả lọc
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Kết quả Lọc & Phân nhóm Site"));

        String[] columns = {"Mã Site", "Tên Site", "Quốc Gia", "Mã Hàng", "Số Lượng", "Đơn Vị"};
        tableModel = new DefaultTableModel(columns, 0);
        tableKetQua = new JTable(tableModel);
        rightPanel.add(new JScrollPane(tableKetQua), BorderLayout.CENTER);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        splitPane.setDividerLocation(450);

        add(splitPane, BorderLayout.CENTER);

        // ================== BUTTON PANEL ==================
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton btnLoc = new JButton("🔍 Lọc và Phân nhóm Site");
        btnLoc.addActionListener(e -> locVaPhanNhomSite());
        
        JButton btnXacNhan = new JButton("✅ Xác nhận & Gửi yêu cầu");
        btnXacNhan.addActionListener(e -> xacNhanGuiYeuCau());

        buttonPanel.add(btnLoc);
        buttonPanel.add(btnXacNhan);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void setController(YeuCauNhapHangController controller) {
        this.controller = controller;
    }
    
    public void capNhatDanhSachYeuCau(List<YeuCauNhapHang> danhSach) {
        comboYeuCau.removeAllItems();
        for (YeuCauNhapHang yc : danhSach) {
            String item = "ID: " + yc.getId() + " | Mã YC: " + yc.getMaYeuCau() 
                        + " | Trạng thái: " + yc.getTrangThai();
            comboYeuCau.addItem(item);
        }
        if (!danhSach.isEmpty()) {
            comboYeuCau.setSelectedIndex(0);  // Chọn cái đầu tiên
        }
    }



    // ================== HIỂN THỊ ==================

    public void hienThiDSYeuCau() {
        if (controller != null) {
            controller.hienThiDSYeuCau();
        }
    }
    
    public void hienThiDanhSachYeuCau(List<YeuCauNhapHang> danhSach) {
        capNhatDanhSachYeuCau(danhSach);   // Cập nhật ComboBox
        // Hiển thị text như cũ
        StringBuilder sb = new StringBuilder("=== DANH SÁCH YÊU CẦU CHỜ XỬ LÝ ===\n\n");
        for (YeuCauNhapHang yc : danhSach) {
            sb.append("ID: ").append(yc.getId())
              .append(" | Mã YC: ").append(yc.getMaYeuCau())
              .append(" | Trạng thái: ").append(yc.getTrangThai()).append("\n");
        }
        txtChiTiet.setText(sb.toString());
    }

    public void hienThiChiTietForm(Long yeuCauId) {
        this.currentYeuCauId = yeuCauId;
        
        // Gọi Controller để lấy chi tiết đầy đủ
        if (controller != null) {
            controller.hienThiChiTiet(yeuCauId);
        } else {
            txtChiTiet.setText("Đang xem chi tiết yêu cầu ID: " + yeuCauId + "\n\n"
                    + "Vui lòng nhấn nút 'Lọc và Phân nhóm Site' để tiếp tục...");
        }
    }
    
    public void hienThiChiTietDayDu(YeuCauNhapHang yeuCau) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== CHI TIẾT YÊU CẦU ===\n\n");
        sb.append("Mã Yêu Cầu: ").append(yeuCau.getMaYeuCau()).append("\n");
        sb.append("Trạng Thái: ").append(yeuCau.getTrangThai()).append("\n\n");
        sb.append("DANH SÁCH MẶT HÀNG:\n");
        sb.append("--------------------------------------------------\n");

        for (ChiTietYeuCau ct : yeuCau.getChiTietYeuCaus()) {
            sb.append("• Mã hàng: ").append(ct.getMaHang())
              .append(" | Số lượng: ").append(ct.getSoLuong())
              .append(" ").append(ct.getDonVi())
              .append(" | Ngày mong muốn: ").append(ct.getNgayMongMuon())
              .append("\n");
        }

        txtChiTiet.setText(sb.toString());
    }

    public void hienThiKetQuaLocSite(LocSiteResult result) {
        this.currentResult = result;
        tableModel.setRowCount(0); // Xóa bảng cũ

        for (SiteGroupDTO group : result.getSiteGroups()) {
            Site site = group.getSite();
            for (ChiTietYeuCau ct : group.getChiTietList()) {
                tableModel.addRow(new Object[]{
                    site.getMaSite(),
                    site.getTenSite(),
                    site.getQuocGia(),
                    ct.getMaHang(),
                    ct.getSoLuong(),
                    ct.getDonVi()
                });
            }
        }
    }

    public void hienThiLoiPopup(String message) {
        JOptionPane.showMessageDialog(this, message, "LỖI", JOptionPane.ERROR_MESSAGE);
    }

    public void hienThiThanhCong(String message) {
        JOptionPane.showMessageDialog(this, message, "THÀNH CÔNG", JOptionPane.INFORMATION_MESSAGE);
    }

    private void locVaPhanNhomSite() {
        if (currentYeuCauId == null) {
            hienThiLoiPopup("Vui lòng chọn một yêu cầu trước!");
            return;
        }
        if (controller != null) {
            controller.locVaPhanNhomSite(currentYeuCauId);
        }
    }

    private void xacNhanGuiYeuCau() {
        if (currentResult == null) {
            hienThiLoiPopup("Vui lòng thực hiện lọc Site trước khi xác nhận!");
            return;
        }
        if (controller != null) {
            controller.xacNhanGuiYeuCau(currentYeuCauId, currentResult);
        }
    }
}