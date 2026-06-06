package usecase_lapyeucau.view;

import usecase_lapyeucau.controller.DanhSachYeuCauNhap;
import usecase_lapyeucau.entity.DonHangNhap;
import usecase_lapyeucau.entity.SanPham;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Boundary: GiaoDienXemYeuCauNhapHang - Swing version.
 * Giao diện 3: Danh sách Yêu cầu nhập hàng.
 */
public class GiaoDienXemYeuCauNhapHang extends JPanel {

    // ---- Màu sắc ----
    private static final Color CLR_HEADER  = new Color(26, 26, 46);
    private static final Color CLR_PRIMARY = new Color(41, 98, 255);
    private static final Color CLR_BG      = new Color(245, 247, 250);
    private static final Color CLR_CARD    = Color.WHITE;
    private static final Color CLR_TEXT    = new Color(33, 37, 41);
    private static final Color CLR_MUTED   = new Color(108, 117, 125);
    private static final Color CLR_SUCCESS = new Color(0, 200, 83);
    private static final Color CLR_INFO    = new Color(41, 98, 255);

    private final DanhSachYeuCauNhap controller;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));

    private DefaultTableModel tableModel;
    private JTable table;
    private JComboBox<String> cbFilter;
    private JLabel lblCount;

    public GiaoDienXemYeuCauNhapHang() {
        this.controller = new DanhSachYeuCauNhap();
        initUI();
        loadData();
        
        setVisible(true);
    }

    private void initUI() {
        
        
        setMinimumSize(new Dimension(900, 550));
        
        setLayout(new BorderLayout(0, 0));
        setBackground(CLR_BG);

        add(buildHeader(),  BorderLayout.NORTH);
        add(buildCenter(),  BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);
    }

    // ---- Header ----
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(CLR_HEADER);
        p.setBorder(new EmptyBorder(16, 28, 16, 28));

        JLabel icon = new JLabel("📋");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        icon.setForeground(Color.WHITE);
        icon.setBorder(new EmptyBorder(0, 0, 0, 12));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Danh sách Yêu cầu nhập hàng");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Hệ thống đặt hàng nhập khẩu  •  Bộ phận bán hàng");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(160, 174, 192));
        titleBox.add(title);
        titleBox.add(sub);

        JLabel user = new JLabel("👤  Nguyễn Hải Đăng  |  NV Bán hàng");
        user.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        user.setForeground(new Color(144, 205, 244));

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(icon, BorderLayout.WEST);
        left.add(titleBox, BorderLayout.CENTER);

        p.add(left, BorderLayout.WEST);
        p.add(user, BorderLayout.EAST);
        return p;
    }

    // ---- Toolbar + Table ----
    private JPanel buildCenter() {
        JPanel outer = new JPanel(new BorderLayout(0, 12));
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(14, 24, 14, 24));

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setBackground(CLR_CARD);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240)),
            new EmptyBorder(10, 14, 10, 14)));

        toolbar.add(new JLabel("Lọc trạng thái:"));
        cbFilter = new JComboBox<>(new String[]{"Tất cả", "Vừa tạo", "Đang xử lý", "Hoàn thành", "Huỷ"});
        cbFilter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbFilter.addActionListener(e -> filterData((String) cbFilter.getSelectedItem()));
        toolbar.add(cbFilter);

        lblCount = new JLabel("  Tổng: 0 yêu cầu");
        lblCount.setForeground(CLR_MUTED);
        toolbar.add(lblCount);

        // Spacer
        toolbar.add(Box.createHorizontalStrut(300));

        JButton btnRefresh = styledBtn("🔄  Làm mới", new Color(113, 128, 150), Color.WHITE);
        btnRefresh.addActionListener(e -> loadData());
        toolbar.add(btnRefresh);

        JButton btnTao = styledBtn("＋  Tạo yêu cầu nhập hàng", CLR_PRIMARY, Color.WHITE);
        btnTao.addActionListener(e -> moFormTaoYeuCau());
        toolbar.add(btnTao);

        // Table
        String[] cols = {"ID Yêu cầu", "Tạo bởi", "Ngày tạo", "Tên mặt hàng", "Tổng SL", "Tổng tiền (VND)", "Trạng thái"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(CLR_TEXT);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));
        table.setSelectionBackground(new Color(235, 244, 255));
        table.setSelectionForeground(CLR_TEXT);

        // Renderer cho cột Trạng thái (cột 6)
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = new JLabel(val == null ? "" : val.toString(), SwingConstants.CENTER);
                lbl.setOpaque(true);
                String v = val == null ? "" : val.toString();
                if ("Vừa tạo".equals(v)) {
                    lbl.setBackground(new Color(227, 242, 253)); lbl.setForeground(new Color(21, 101, 192));
                } else if ("Hoàn thành".equals(v)) {
                    lbl.setBackground(new Color(232, 245, 233)); lbl.setForeground(new Color(46, 125, 50));
                } else {
                    lbl.setBackground(new Color(255, 243, 224)); lbl.setForeground(new Color(230, 81, 0));
                }
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                if (sel) { lbl.setBackground(lbl.getBackground().darker()); }
                return lbl;
            }
        });

        // Căn phải cột tổng tiền (cột 5)
        DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer();
        rightAlign.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(5).setCellRenderer(rightAlign);

        // Căn giữa cột Tổng SL (cột 4)
        DefaultTableCellRenderer centerAlign = new DefaultTableCellRenderer();
        centerAlign.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(4).setCellRenderer(centerAlign);

        // Double-click để xem chi tiết
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    int row = table.getSelectedRow();
                    String id = tableModel.getValueAt(row, 0).toString();
                    xemChiTiet(id);
                }
            }
        });

        // Xen màu dòng
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                return comp;
            }
        });
        // Re-apply special renderers after default
        table.getColumnModel().getColumn(4).setCellRenderer(centerAlign);
        table.getColumnModel().getColumn(5).setCellRenderer(rightAlign);
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = new JLabel(val == null ? "" : val.toString(), SwingConstants.CENTER);
                lbl.setOpaque(true);
                String v = val == null ? "" : val.toString();
                if ("Vừa tạo".equals(v)) {
                    lbl.setBackground(new Color(227, 242, 253)); lbl.setForeground(new Color(21, 101, 192));
                } else if ("Hoàn thành".equals(v)) {
                    lbl.setBackground(new Color(232, 245, 233)); lbl.setForeground(new Color(46, 125, 50));
                } else {
                    lbl.setBackground(new Color(255, 243, 224)); lbl.setForeground(new Color(230, 81, 0));
                }
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                return lbl;
            }
        });

        // Độ rộng cột
        int[] widths = {130, 150, 140, 240, 90, 150, 100};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        scroll.setBackground(Color.WHITE);

        outer.add(toolbar, BorderLayout.NORTH);
        outer.add(scroll,  BorderLayout.CENTER);
        return outer;
    }

    // ---- Footer ----
    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setBackground(CLR_CARD);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)));
        JLabel hint = new JLabel("💡 Double-click vào một yêu cầu để xem chi tiết");
        hint.setForeground(CLR_MUTED);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        p.add(hint);
        return p;
    }

    // ---- Logic ----
    public void loadData() {
        List<DonHangNhap> list = controller.loadDanhSachYeuCau();
        refreshTable(list);
    }

    private void filterData(String trangThai) {
        List<DonHangNhap> list = controller.filterByTrangThai(trangThai);
        refreshTable(list);
    }

    private void refreshTable(List<DonHangNhap> list) {
        tableModel.setRowCount(0);
        for (DonHangNhap d : list) {
            tableModel.addRow(new Object[]{
                d.getId(),
                d.getTaoBoi(),
                d.getNgayTao() != null ? sdf.format(d.getNgayTao()) : "",
                d.getTomTatMatHang(),
                d.getTongSoLuong(),
                nf.format(d.getTongTien()),
                d.getTrangThai()
            });
        }
        lblCount.setText("  Tổng: " + list.size() + " yêu cầu");
    }

    public void switchToCard(String cardName) {
        java.awt.Container wrapper = this.getParent();
        if (wrapper != null) {
            java.awt.Container mainPanel = wrapper.getParent();
            if (mainPanel != null && mainPanel.getLayout() instanceof java.awt.CardLayout) {
                java.awt.CardLayout cl = (java.awt.CardLayout) mainPanel.getLayout();
                cl.show(mainPanel, cardName);
            }
        }
    }

    private void moFormTaoYeuCau() {
        switchToCard("LAP_YEU_CAU");
    }

    private void xemChiTiet(String id) {
        DonHangNhap d = controller.loadDanhSachYeuCau().stream()
                .filter(x -> x.getId().equals(id)).findFirst().orElse(null);
        if (d == null) return;

        JDialog dlg = new JDialog((java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), "Chi tiết: " + d.getId(), true);


        dlg.setLayout(new BorderLayout(0, 0));

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(20, 24, 20, 24));
        body.setBackground(Color.WHITE);

        JLabel title = new JLabel("📋  Chi tiết Yêu cầu nhập hàng");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setAlignmentX(LEFT_ALIGNMENT);
        body.add(title);
        body.add(Box.createVerticalStrut(12));
        body.add(new JSeparator());
        body.add(Box.createVerticalStrut(12));

        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 8));
        grid.setOpaque(false);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        addGridRow(grid, "ID:", d.getId());
        addGridRow(grid, "Tạo bởi:", d.getTaoBoi());
        addGridRow(grid, "Ngày tạo:", d.getNgayTao() != null ? sdf.format(d.getNgayTao()) : "");
        addGridRow(grid, "Trạng thái:", d.getTrangThai());
        addGridRow(grid, "Tổng tiền:", nf.format(d.getTongTien()) + " VND");
        if (d.getGhiChu() != null && !d.getGhiChu().trim().isEmpty())
            addGridRow(grid, "Ghi chú:", d.getGhiChu());
        body.add(grid);
        body.add(Box.createVerticalStrut(14));

        JLabel lblSP = new JLabel("Danh sách sản phẩm:");
        lblSP.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSP.setAlignmentX(LEFT_ALIGNMENT);
        body.add(lblSP);
        body.add(Box.createVerticalStrut(6));

        String[] cols = {"Mã SP", "Tên sản phẩm", "Số lượng", "Đơn giá"};
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Map.Entry<SanPham, Integer> e : d.getChiTiet().entrySet()) {
            dm.addRow(new Object[]{
                e.getKey().getMaSanPham(),
                e.getKey().getTenSanPham(),
                e.getValue(),
                nf.format(e.getKey().getGiaNhap()) + " VND"
            });
        }
        JTable tbl = new JTable(dm);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl.setRowHeight(30);
        JScrollPane sp = new JScrollPane(tbl);
        sp.setAlignmentX(LEFT_ALIGNMENT);
        sp.setPreferredSize(new Dimension(540, 160));
        body.add(sp);

        JButton btnClose = styledBtn("Đóng", new Color(113, 128, 150), Color.WHITE);
        btnClose.addActionListener(e -> dlg.dispose());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(btnClose);

        dlg.add(new JScrollPane(body), BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ---- Helpers ----
    private void addGridRow(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(CLR_MUTED);
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(lbl);
        panel.add(val);
    }

    static JButton styledBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }
}
