package usecase_lapyeucau.view;

import usecase_lapyeucau.controller.LapYeuCauNhapHang;
import usecase_lapyeucau.entity.DonHangNhap;
import usecase_lapyeucau.entity.NguoiDung;
import usecase_lapyeucau.entity.SanPham;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Boundary: GiaoDienLapYeuCauNhapHang - Swing version.
 * Giao diện 4: Soạn yêu cầu nhập hàng.
 * Popup GD5: Xác nhận trước khi lưu.
 */
public class GiaoDienLapYeuCauNhapHang extends JPanel {

    private static final Color CLR_HEADER  = new Color(26, 26, 46);
    private static final Color CLR_PRIMARY = new Color(41, 98, 255);
    private static final Color CLR_BG      = new Color(245, 247, 250);
    private static final Color CLR_CARD    = Color.WHITE;
    private static final Color CLR_ACCENT  = new Color(0, 168, 107);
    private static final Color CLR_DANGER  = new Color(229, 57, 53);
    private static final Color CLR_MUTED   = new Color(108, 117, 125);
    private static final Color CLR_INFO_BG = new Color(232, 244, 253);
    private static final Color CLR_INFO_FG = new Color(44, 82, 130);

    private final GiaoDienXemYeuCauNhapHang parentView;
    private final LapYeuCauNhapHang controller;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));

    // ---- Bên trái: danh mục sản phẩm ----
    private JTextField tfSearch;
    private DefaultTableModel modelSanPham;
    private JTable tblSanPham;

    // ---- Bên phải: đã chọn ----
    private DefaultTableModel modelDaChon;
    private JTable tblDaChon;

    // Dữ liệu sản phẩm hiện tại đang hiển thị
    private List<SanPham> currentSanPhamList = new ArrayList<>();

    // Removed duplicate parentView declaration
    public GiaoDienLapYeuCauNhapHang(GiaoDienXemYeuCauNhapHang parent) {
        this.parentView = parent;
        this.controller = new LapYeuCauNhapHang();

        setLayout(new BorderLayout(0, 0));
        setBackground(CLR_BG);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(buildHeader(), BorderLayout.NORTH);
        topPanel.add(buildInfoBar(), BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildBottomBar(), BorderLayout.SOUTH);

        loadSanPham("");
    }

    // ---- Header ----
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CLR_HEADER);
        p.setBorder(new EmptyBorder(14, 28, 14, 28));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        JLabel icon = new JLabel("📝");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        JLabel t1 = new JLabel("Tạo yêu cầu nhập hàng");
        t1.setFont(new Font("Segoe UI", Font.BOLD, 17));
        t1.setForeground(Color.WHITE);
        JLabel t2 = new JLabel("Chọn sản phẩm và nhập số lượng cần nhập");
        t2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t2.setForeground(new Color(160, 174, 192));
        titles.add(t1); titles.add(t2);
        left.add(icon); left.add(titles);
        p.add(left, BorderLayout.WEST);
        return p;
    }

    // ---- Thanh thông tin người dùng ----
    private JPanel buildInfoBar() {
        NguoiDung nd = controller.layNguoiDungHienTai();
        String tenND   = nd != null ? nd.getTenNguoiDung() : "N/A";
        String chucVu  = nd != null ? nd.getChucVu() : "";

        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        p.setBackground(CLR_INFO_BG);
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(190, 227, 248)));
        JLabel lbl = new JLabel("👤  Người tạo: " + tenND + "  (" + chucVu + ")      📅  Ngày: " + sdf.format(new Date()));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(CLR_INFO_FG);
        p.add(lbl);
        return p;
    }

    // ---- Body: 2 panel ----
    private JPanel buildBody() {
        JPanel body = new JPanel(new GridLayout(1, 2, 14, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(14, 18, 10, 18));
        body.add(buildLeftPanel());
        body.add(buildRightPanel());
        return body;
    }

    // ---- Panel trái: tìm kiếm + chọn sản phẩm ----
    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(CLR_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            new EmptyBorder(14, 14, 14, 14)));

        JLabel title = new JLabel("📦  Danh mục sản phẩm");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Search
        JPanel searchRow = new JPanel(new BorderLayout(6, 0));
        searchRow.setOpaque(false);
        tfSearch = new JTextField();
        tfSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tfSearch.putClientProperty("JTextField.placeholderText", "Tìm theo mã hoặc tên sản phẩm...");
        tfSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 224)),
            new EmptyBorder(6, 10, 6, 10)));
        tfSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { loadSanPham(tfSearch.getText()); }
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { loadSanPham(tfSearch.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { loadSanPham(tfSearch.getText()); }
        });

        JButton btnClear = GiaoDienXemYeuCauNhapHang.styledBtn("✖", new Color(113, 128, 150), Color.WHITE);
        btnClear.addActionListener(e -> { tfSearch.setText(""); loadSanPham(""); });
        searchRow.add(tfSearch, BorderLayout.CENTER);
        searchRow.add(btnClear, BorderLayout.EAST);

        // Bảng sản phẩm
        String[] cols = {"Mã SP", "Tên sản phẩm", "Đơn giá", ""};
        modelSanPham = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSanPham = new JTable(modelSanPham);
        tblSanPham.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblSanPham.setRowHeight(34);
        tblSanPham.setShowGrid(false);
        tblSanPham.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblSanPham.getTableHeader().setBackground(new Color(248, 250, 252));

        // Cột nút "＋ Chọn"
        tblSanPham.getColumnModel().getColumn(3).setMaxWidth(80);
        tblSanPham.getColumnModel().getColumn(3).setCellRenderer(new ButtonRenderer("＋ Chọn", CLR_ACCENT));
        tblSanPham.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = tblSanPham.rowAtPoint(e.getPoint());
                int col = tblSanPham.columnAtPoint(e.getPoint());
                if (col == 3 && row >= 0 && row < currentSanPhamList.size()) {
                    chonSanPham(currentSanPhamList.get(row));
                }
            }
        });

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblSanPham), BorderLayout.CENTER);
        return panel;
    }

    // ---- Panel phải: đã chọn ----
    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(CLR_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            new EmptyBorder(14, 14, 14, 14)));

        JLabel title = new JLabel("🛒  Sản phẩm đã chọn");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String[] cols = {"Mã SP", "Tên sản phẩm", "Số lượng", "Xóa"};
        modelDaChon = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 2; }
        };
        tblDaChon = new JTable(modelDaChon);
        tblDaChon.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblDaChon.setRowHeight(36);
        tblDaChon.setShowGrid(false);
        tblDaChon.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblDaChon.getTableHeader().setBackground(new Color(248, 250, 252));
        tblDaChon.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(new JTextField()) {
            @Override public boolean stopCellEditing() {
                try { Integer.parseInt((String) getCellEditorValue()); }
                catch (NumberFormatException ex) { return false; }
                return super.stopCellEditing();
            }
        });

        // Cột nút "🗑 Xóa"
        tblDaChon.getColumnModel().getColumn(3).setMaxWidth(70);
        tblDaChon.getColumnModel().getColumn(3).setCellRenderer(new ButtonRenderer("🗑 Xóa", CLR_DANGER));
        tblDaChon.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = tblDaChon.rowAtPoint(e.getPoint());
                int col = tblDaChon.columnAtPoint(e.getPoint());
                if (col == 3 && row >= 0 && row < modelDaChon.getRowCount()) {
                    modelDaChon.removeRow(row);
                }
            }
        });

        JLabel hint = new JLabel("💡 Click vào ô Số lượng để chỉnh sửa");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(CLR_MUTED);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblDaChon), BorderLayout.CENTER);
        panel.add(hint, BorderLayout.SOUTH);
        return panel;
    }

    // ---- Bottom bar ----
    private JPanel buildBottomBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        p.setBackground(CLR_CARD);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));

        JButton btnCancel = GiaoDienXemYeuCauNhapHang.styledBtn("✖  Hủy", new Color(113, 128, 150), Color.WHITE);
        btnCancel.addActionListener(e -> parentView.switchToCard("QL_YEU_CAU"));

        JButton btnSubmit = GiaoDienXemYeuCauNhapHang.styledBtn("✅  Xác nhận tạo", CLR_PRIMARY, Color.WHITE);
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSubmit.addActionListener(e -> xacNhanTao());

        p.add(btnCancel);
        p.add(btnSubmit);
        return p;
    }

    // ---- Logic ----

    private void loadSanPham(String keyword) {
        currentSanPhamList = controller.timKiemSanPham(keyword);
        modelSanPham.setRowCount(0);
        for (SanPham sp : currentSanPhamList) {
            modelSanPham.addRow(new Object[]{
                sp.getMaSanPham(),
                sp.getTenSanPham(),
                nf.format(sp.getGiaNhap()) + "đ",
                "＋ Chọn"
            });
        }
    }

    private void chonSanPham(SanPham sp) {
        // Kiểm tra trùng
        for (int i = 0; i < modelDaChon.getRowCount(); i++) {
            if (modelDaChon.getValueAt(i, 0).equals(sp.getMaSanPham())) {
                JOptionPane.showMessageDialog(this,
                    sp.getTenSanPham() + " đã có trong danh sách.\nHãy chỉnh sửa số lượng trực tiếp.",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        }
        modelDaChon.addRow(new Object[]{sp.getMaSanPham(), sp.getTenSanPham(), 1, "🗑 Xóa"});
    }

    private Map<SanPham, Integer> buildChiTietMap() {
        // Commit bất kỳ cell nào đang edit
        if (tblDaChon.isEditing()) tblDaChon.getCellEditor().stopCellEditing();

        Map<SanPham, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < modelDaChon.getRowCount(); i++) {
            String ma = modelDaChon.getValueAt(i, 0).toString();
            int sl;
            try { sl = Integer.parseInt(modelDaChon.getValueAt(i, 2).toString()); }
            catch (Exception ex) { sl = 0; }
            SanPham sp = controller.layDanhSachSanPham().stream()
                .filter(s -> s.getMaSanPham().equals(ma)).findFirst().orElse(null);
            if (sp != null) map.put(sp, sl);
        }
        return map;
    }

    private void xacNhanTao() {
        Map<SanPham, Integer> chiTiet = buildChiTietMap();
        String loi = controller.validateThongTinDauVao(chiTiet);
        if (loi != null) {
            JOptionPane.showMessageDialog(this, loi, "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        moPopupXacNhan(chiTiet);
    }

    /** Popup GD5: xác nhận + ghi chú. */
    private void moPopupXacNhan(Map<SanPham, Integer> chiTiet) {
        JDialog dlg = new JDialog((java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), "Xác nhận tạo yêu cầu nhập hàng", true);
        dlg.setSize(560, 480);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(20, 24, 12, 24));
        body.setBackground(Color.WHITE);

        JLabel title = new JLabel("✅  Xác nhận Yêu cầu nhập hàng");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setAlignmentX(LEFT_ALIGNMENT);
        body.add(title);
        body.add(Box.createVerticalStrut(10));
        body.add(new JSeparator());
        body.add(Box.createVerticalStrut(10));

        // Bảng tóm tắt
        String[] cols = {"Mã SP", "Tên mặt hàng", "Số lượng"};
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Map.Entry<SanPham, Integer> e : chiTiet.entrySet()) {
            dm.addRow(new Object[]{e.getKey().getMaSanPham(), e.getKey().getTenSanPham(), e.getValue()});
        }
        JTable tbl = new JTable(dm);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.setRowHeight(30);
        JScrollPane sp = new JScrollPane(tbl);
        sp.setPreferredSize(new Dimension(500, 160));
        sp.setAlignmentX(LEFT_ALIGNMENT);
        body.add(sp);
        body.add(Box.createVerticalStrut(12));

        JLabel lblGC = new JLabel("Ghi chú:");
        lblGC.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblGC.setAlignmentX(LEFT_ALIGNMENT);
        body.add(lblGC);
        body.add(Box.createVerticalStrut(4));

        JTextArea taGhiChu = new JTextArea(3, 30);
        taGhiChu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        taGhiChu.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 224)),
            new EmptyBorder(6, 8, 6, 8)));
        JScrollPane spGC = new JScrollPane(taGhiChu);
        spGC.setAlignmentX(LEFT_ALIGNMENT);
        body.add(spGC);

        // Nút
        JButton btnHuy = GiaoDienXemYeuCauNhapHang.styledBtn("Quay lại", new Color(113, 128, 150), Color.WHITE);
        btnHuy.addActionListener(e -> dlg.dispose());

        JButton btnXacNhan = GiaoDienXemYeuCauNhapHang.styledBtn("✅  Xác nhận", CLR_ACCENT, Color.WHITE);
        btnXacNhan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnXacNhan.addActionListener(e -> {
            DonHangNhap donHang = controller.submitTaoYeuCau(chiTiet, taGhiChu.getText().trim());
            if (donHang != null) {
                dlg.dispose();
                JOptionPane.showMessageDialog(this,
                    "✅ Tạo yêu cầu nhập hàng thành công!\n\n" +
                    "ID: " + donHang.getId() + "\n" +
                    "Tổng sản phẩm: " + donHang.getTongSoLuong() + "\n" +
                    "Trạng thái: " + donHang.getTrangThai(),
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
                parentView.loadData();
                parentView.switchToCard("QL_YEU_CAU");
            } else {
                JOptionPane.showMessageDialog(this, "Có lỗi xảy ra khi tạo yêu cầu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnRow.setBackground(Color.WHITE);
        btnRow.add(btnHuy);
        btnRow.add(btnXacNhan);

        dlg.add(body, BorderLayout.CENTER);
        dlg.add(btnRow, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ---- Inner class: ButtonRenderer ----
    static class ButtonRenderer extends DefaultTableCellRenderer {
        private final Color bg;
        ButtonRenderer(String text, Color bg) {
            this.bg = bg;
            setText(text);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setOpaque(true);
        }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            JButton btn = new JButton(getText());
            btn.setBackground(bg);
            btn.setForeground(Color.WHITE);
            btn.setFont(getFont());
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            return btn;
        }
    }
}
