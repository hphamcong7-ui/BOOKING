package view;

import controller.BookingController;
import controller.PropertyController;
import controller.StatsController;
import controller.UserController;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.sql.Date;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.*;
import static javax.swing.SwingConstants.CENTER;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Property;
import model.User;
import utils.InputValidator;

public class MainApp extends JFrame {

    // --- HỆ MÀU CHUẨN ---
    private final Color COLOR_PRIMARY = new Color(0, 102, 204);
    private final Color COLOR_SUCCESS = new Color(34, 177, 76);
    private final Color COLOR_DANGER  = new Color(220, 53, 69);
    private final Color COLOR_WARNING = new Color(255, 193, 7);
    private final Color COLOR_BG      = new Color(245, 248, 250);
    private final Color COLOR_SURFACE = Color.WHITE;

    // --- FONTS ---
    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);

    // --- CONTROLLERS ---
    private final User currentUser;
    private final PropertyController propController;
    private final BookingController bookingController;
    private final StatsController statsController;
    private final UserController userController;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    // --- COMPONENTS ---
    private JTextField txtTen, txtDiaChi, txtGia, txtDienTich, txtLinkAnh;
    private JLabel lblImagePreview;
    private JTable tblAdmin;
    private DefaultTableModel modelAdmin;
    private JTextField txtSearch;
    private JTextField txtSearchAdmin;
    private JPanel pnlProductGrid, pnlTracking;
    private final JLabel lblTotalRevenue = new JLabel("---");
    private JScrollPane scrollAdminTable;
    private boolean isAdminTableVisible = false;

    public MainApp(User user) {
        this.currentUser = user;
        this.statsController = new StatsController();
        this.propController = new PropertyController();
        this.bookingController = new BookingController();
        this.userController = new UserController();

        setupMainFrame();
        initTabs();

        if ("CUSTOMER".equalsIgnoreCase(currentUser.getVaiTro())) {
            loadDataCustomer();
        } else {
            loadDataAdmin();
            updateRevenue();
        }
        startRentalTracking();
    }

    private void setupMainFrame() {
        setTitle("Hệ Thống Quản Lý BlueHome");
        setSize(1300, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_PRIMARY);
        headerPanel.setPreferredSize(new Dimension(getWidth(), 70));
        headerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblLogo = new JLabel("BlueHome");
        lblLogo.setFont(FONT_TITLE);
        lblLogo.setForeground(Color.WHITE);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 8));
        userPanel.setOpaque(false);

        JLabel lblUser = new JLabel( currentUser.getHoTen() + " (" + currentUser.getVaiTro() + ")");
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(FONT_BOLD);

        JButton btnLogout = new StyledButton("Đăng xuất", COLOR_DANGER, Color.WHITE);
        btnLogout.setPreferredSize(new Dimension(100, 30));
        btnLogout.addActionListener(e -> {
            scheduler.shutdownNow();
            new LoginFrame().setVisible(true);
            this.dispose();
        });

        userPanel.add(lblUser);
        userPanel.add(btnLogout);
        headerPanel.add(lblLogo, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);
    }

    private void initTabs() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(FONT_BOLD);
        tabbedPane.setBackground(COLOR_SURFACE);
        tabbedPane.setFocusable(false);
        tabbedPane.setBorder(new EmptyBorder(10, 10, 10, 10));

        if ("ADMIN".equalsIgnoreCase(currentUser.getVaiTro())) {
            tabbedPane.addTab(" QUẢN LÝ NHÀ ", createAdminPanel());
            tabbedPane.addTab(" KHÁCH HÀNG ", createCustomerManagerPanel());
            tabbedPane.addTab(" DUYỆT ĐƠN ", createBookingApprovalPanel());
            tabbedPane.addTab(" THEO DÕI ", createTrackingPanel());
            tabbedPane.addTab(" THỐNG KÊ ", createStatsPanel());
        } else {
            tabbedPane.addTab(" TÌM & THUÊ ", createCustomerShopeePanel());
            tabbedPane.addTab(" ĐANG THUÊ ", createTrackingPanel());
            tabbedPane.addTab(" LỊCH SỬ ", createHistoryPanel());
        }
        add(tabbedPane, BorderLayout.CENTER);
    }

    // --- 1. ADMIN PANEL ---
    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(COLOR_SURFACE);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1), new EmptyBorder(20, 20, 20, 20)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5); gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblLogo = new JLabel("BLUE HOME MANAGER");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLogo.setForeground(COLOR_PRIMARY);
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; 
        gbc.fill = GridBagConstraints.CENTER; inputPanel.add(lblLogo, gbc);
        
        JSeparator sep = new JSeparator();
        gbc.gridy = 1; gbc.fill = GridBagConstraints.HORIZONTAL; inputPanel.add(sep, gbc);

        gbc.gridwidth = 1;
        JLabel lblSearch = new JLabel("Tìm kiếm nhà:"); lblSearch.setFont(FONT_NORMAL);
        txtSearchAdmin = new JTextField(20); styleTextField(txtSearchAdmin);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; inputPanel.add(lblSearch, gbc);
        gbc.gridx = 1; gbc.weightx = 1; inputPanel.add(txtSearchAdmin, gbc);

        txtTen = new JTextField(20); txtDiaChi = new JTextField(20);
        txtGia = new JTextField(20); txtDienTich = new JTextField(20); txtLinkAnh = new JTextField();

        styleTextField(txtTen); styleTextField(txtDiaChi); styleTextField(txtGia); styleTextField(txtDienTich);

        addFormRow(inputPanel, "Tên nhà:", txtTen, gbc, 3);
        addFormRow(inputPanel, "Địa chỉ:", txtDiaChi, gbc, 4);
        addFormRow(inputPanel, "Giá (VNĐ/ngày):", txtGia, gbc, 5);
        addFormRow(inputPanel, "Diện tích:", txtDienTich, gbc, 6);

        JLabel lblTitleImg = new JLabel("Hình ảnh mô tả:"); lblTitleImg.setFont(FONT_NORMAL);
        JButton btnChonAnh = new StyledButton("Tải ảnh lên", COLOR_PRIMARY, Color.WHITE);
        lblImagePreview = new JLabel("Chưa chọn ảnh", SwingConstants.CENTER);
        lblImagePreview.setPreferredSize(new Dimension(220, 150));
        lblImagePreview.setBorder(new LineBorder(Color.LIGHT_GRAY, 1));
        lblImagePreview.setOpaque(true); lblImagePreview.setBackground(new Color(245, 245, 245));

        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0; inputPanel.add(lblTitleImg, gbc);
        gbc.gridx = 1; gbc.weightx = 1; inputPanel.add(btnChonAnh, gbc);
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 40, 10, 40); inputPanel.add(lblImagePreview, gbc);

        JPanel btnPanel = new JPanel(new GridLayout(1, 7, 10, 0));
        btnPanel.setOpaque(false);
        JButton btnON = new StyledButton("ON", COLOR_SUCCESS, Color.WHITE);
        JButton btnAdd = new StyledButton("Thêm", COLOR_SUCCESS, Color.WHITE);
        JButton btnEdit = new StyledButton("Sửa", COLOR_WARNING, Color.WHITE);
        JButton btnDel = new StyledButton("Xóa", COLOR_DANGER, Color.WHITE);
        JButton btnReset = new StyledButton("Trả Phòng", COLOR_PRIMARY, Color.WHITE); 
        JButton btnSearch = new StyledButton("Tìm Kiếm", new Color(102, 51, 153), Color.WHITE);
        JButton btnRef = new StyledButton("Mới", Color.GRAY, Color.WHITE);
        JButton btnExportXML = new StyledButton("Xuất XML", new Color(0, 123, 255), Color.WHITE);
        JButton btnImportXML = new StyledButton("Nhập XML", new Color(40, 167, 69), Color.WHITE);

btnPanel.add(btnON); btnPanel.add(btnAdd); btnPanel.add(btnEdit); btnPanel.add(btnDel); btnPanel.add(btnReset); btnPanel.add(btnSearch); btnPanel.add(btnRef); btnPanel.add(btnExportXML); btnPanel.add(btnImportXML);
gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
gbc.insets = new Insets(20, 5, 5, 5); inputPanel.add(btnPanel, gbc);

String[] cols = {"ID", "Tên Nhà", "Địa Chỉ", "Giá Thuê", "Diện Tích", "Trạng Thái", "Link Ảnh"};
        modelAdmin = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        tblAdmin = new JTable(modelAdmin); styleTable(tblAdmin);
        tblAdmin.getColumnModel().getColumn(6).setMinWidth(0); tblAdmin.getColumnModel().getColumn(6).setMaxWidth(0);

        scrollAdminTable = new JScrollPane(tblAdmin);
        scrollAdminTable.setVisible(false);

        tblAdmin.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = tblAdmin.getSelectedRow();
                if (row >= 0) {
                    txtTen.setText(safeStr(tblAdmin.getValueAt(row, 1)));
                    txtDiaChi.setText(safeStr(tblAdmin.getValueAt(row, 2)));
                    txtGia.setText(safeStr(tblAdmin.getValueAt(row, 3)).replaceAll("[,.]", ""));
                    txtDienTich.setText(safeStr(tblAdmin.getValueAt(row, 4)));
                    String link = safeStr(tblAdmin.getValueAt(row, 6)); txtLinkAnh.setText(link);
                    loadImageSafe(lblImagePreview, link, 220, 150);
                }
            }
        });

        btnChonAnh.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if(fc.showOpenDialog(MainApp.this) == JFileChooser.APPROVE_OPTION) {
                String path = fc.getSelectedFile().getAbsolutePath(); txtLinkAnh.setText(path);
                loadImageSafe(lblImagePreview, path, 220, 150);
            }
        });

        btnRef.addActionListener(e -> { clearForm(); loadDataAdmin(); });
        
        btnON.addActionListener(e -> {
            isAdminTableVisible = !isAdminTableVisible;
            scrollAdminTable.setVisible(isAdminTableVisible);
            panel.revalidate();
            panel.repaint();
            if(isAdminTableVisible) {
                loadDataAdmin();
                btnON.setBackground(new Color(200, 50, 50));
                btnON.setText("OFF");
            } else {
                btnON.setBackground(COLOR_SUCCESS);
                btnON.setText("ON");
            }
        });
        
        btnAdd.addActionListener(e -> {
            if(InputValidator.isEmpty(txtTen, "Tên nhà")) return;
            try {
                Property p = new Property(txtTen.getText(), "", txtDiaChi.getText(),
                        Double.parseDouble(txtGia.getText()), Double.parseDouble(txtDienTich.getText()), txtLinkAnh.getText());
                if(propController.addProperty(p)) { JOptionPane.showMessageDialog(this, "Thêm thành công!"); loadDataAdmin(); clearForm(); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Giá/Diện tích lỗi!"); }
        });

        btnEdit.addActionListener(e -> {
            int row = tblAdmin.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Vui lòng chọn nhà cần sửa!"); return; }
            try {
                int id = Integer.parseInt(tblAdmin.getValueAt(row, 0).toString());
                Property p = new Property(); p.setId(id);
                p.setTenNha(txtTen.getText()); p.setDiaChi(txtDiaChi.getText());
                p.setGiaThue(Double.parseDouble(txtGia.getText().replaceAll("[^0-9]", "")));
                p.setDienTich(Double.parseDouble(txtDienTich.getText())); p.setLinkAnh(txtLinkAnh.getText()); p.setMoTa("");
                if (propController.updateProperty(p)) { JOptionPane.showMessageDialog(this, "Cập nhật thành công!"); loadDataAdmin(); clearForm(); }
                else { JOptionPane.showMessageDialog(this, "Lỗi cập nhật!"); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi dữ liệu: " + ex.getMessage()); }
        });

        btnDel.addActionListener(e -> {
            int row = tblAdmin.getSelectedRow(); if (row == -1) return;
            int id = Integer.parseInt(tblAdmin.getValueAt(row, 0).toString());
            if (JOptionPane.showConfirmDialog(this, "Xóa nhà này?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
                if(propController.deleteProperty(id)) { loadDataAdmin(); clearForm(); }
        });

        btnReset.addActionListener(e -> {
            int row = tblAdmin.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Chọn nhà cần trả phòng!"); return; }
            if (JOptionPane.showConfirmDialog(this, "Đặt lại trạng thái nhà thành 'Còn trống'?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                int id = Integer.parseInt(tblAdmin.getValueAt(row, 0).toString());
                if (propController.updateStatus(id, "Còn trống")) { JOptionPane.showMessageDialog(this, "Thành công!"); loadDataAdmin(); }
            }
        });

        btnSearch.addActionListener(e -> {
            String keyword = txtSearchAdmin.getText().trim();
            if (keyword.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa tìm kiếm!");
                return;
            }
            searchAdminProperties(keyword);
            isAdminTableVisible = true;
            scrollAdminTable.setVisible(true);
            btnON.setBackground(new Color(200, 50, 50));
            btnON.setText("OFF");
            panel.revalidate();
            panel.repaint();
        });

        txtSearchAdmin.addActionListener(e -> btnSearch.doClick());

        btnExportXML.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File("properties.xml"));
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    List<Property> properties = propController.searchPropertiesAdvanced("", 0);
                    propController.exportToXML(properties, fileChooser.getSelectedFile().getAbsolutePath());
                    JOptionPane.showMessageDialog(this, "Xuất XML thành công!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi xuất XML: " + ex.getMessage());
                }
            }
        });

        btnImportXML.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    List<Property> properties = propController.importFromXML(fileChooser.getSelectedFile().getAbsolutePath());
                    for (Property p : properties) {
                        propController.addProperty(p);
                    }
                    loadDataAdmin();
                    JOptionPane.showMessageDialog(this, "Nhập XML thành công!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Lỗi nhập XML: " + ex.getMessage());
                }
            }
        });

        panel.add(inputPanel, BorderLayout.WEST);
        panel.add(scrollAdminTable, BorderLayout.CENTER);
        return panel;
    }

    private void searchAdminProperties(String keyword) {
		// TODO Auto-generated method stub
		
	}

	// --- 2. CUSTOMER - TÌM & THUÊ NHÀ ---
    private JPanel createCustomerShopeePanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setOpaque(false); mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER)); searchPanel.setOpaque(false);
        txtSearch = new JTextField(30); styleTextField(txtSearch); txtSearch.setPreferredSize(new Dimension(300, 35));
        JButton btnSearch = new StyledButton("Tìm Kiếm", COLOR_PRIMARY, Color.WHITE); btnSearch.setPreferredSize(new Dimension(120, 35));
        searchPanel.add(txtSearch); searchPanel.add(btnSearch);
        pnlProductGrid = new JPanel(new GridLayout(0, 4, 15, 15)); pnlProductGrid.setBackground(COLOR_BG);
        JScrollPane scroll = new JScrollPane(pnlProductGrid); scroll.getVerticalScrollBar().setUnitIncrement(16); scroll.setBorder(null);
        btnSearch.addActionListener(e -> loadDataCustomer()); txtSearch.addActionListener(e -> loadDataCustomer());
        mainPanel.add(searchPanel, BorderLayout.NORTH); mainPanel.add(scroll, BorderLayout.CENTER);
        return mainPanel;
    }

    // --- 3. BOOKING APPROVAL  ---
    private JPanel createBookingApprovalPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false); panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Khách Hàng", "Tên Nhà", "Ngày Thuê", "Tổng Tiền", "Trạng Thái", "PropID"}, 0);
        JTable table = new JTable(model); styleTable(table);
        table.getColumnModel().getColumn(6).setMinWidth(0); table.getColumnModel().getColumn(6).setMaxWidth(0);

        JButton btnApprove = new StyledButton("DUYỆT ĐƠN & TẠO HỢP ĐỒNG", COLOR_SUCCESS, Color.WHITE);
        btnApprove.setPreferredSize(new Dimension(300, 45)); btnApprove.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JPanel bottomPanel = new JPanel(); bottomPanel.setOpaque(false); bottomPanel.add(btnApprove);

        Runnable reloadTable = () -> {
            model.setRowCount(0);
            for(Object[] r : bookingController.getPendingBookings()) {
                // FIX LỖI HIỂN THỊ: Định dạng lại tiền tệ ở cột số 4 (index 4)
                if(r[4] instanceof Double) {
                    r[4] = String.format("%,.0f VNĐ", (Double)r[4]);
                }
                model.addRow(r);
            }
        };
        reloadTable.run();

        btnApprove.addActionListener(e -> {
            int r = table.getSelectedRow();
            if(r >= 0) {
                int bookingId = Integer.parseInt(table.getValueAt(r, 0).toString());
                String customer = table.getValueAt(r, 1).toString();
                String moneyStr = table.getValueAt(r, 4).toString().replaceAll("[^0-9]", "");
                double total = Double.parseDouble(moneyStr);
                int propId = Integer.parseInt(table.getValueAt(r, 6).toString());
                showContractAndQR(bookingId, customer, total, propId, () -> { reloadTable.run(); loadDataAdmin(); });
            } else { JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn để duyệt!"); }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER); panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    // --- 4. STATS - THỐNG KÊ ---
    private JPanel createStatsPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setOpaque(false); mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        JPanel topPanel = new JPanel(new GridLayout(1, 2, 20, 0)); topPanel.setOpaque(false); topPanel.setPreferredSize(new Dimension(0, 150));

        JPanel cardTotal = new JPanel(new BorderLayout()); cardTotal.setBackground(COLOR_PRIMARY); cardTotal.setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel lblTitleTotal = new JLabel("TỔNG DOANH THU", SwingConstants.CENTER); lblTitleTotal.setForeground(new Color(255, 255, 255, 200)); lblTitleTotal.setFont(FONT_BOLD);
        lblTotalRevenue.setForeground(Color.WHITE); lblTotalRevenue.setFont(new Font("Segoe UI", Font.BOLD, 36)); lblTotalRevenue.setHorizontalAlignment(SwingConstants.CENTER);
        cardTotal.add(lblTitleTotal, BorderLayout.NORTH); cardTotal.add(lblTotalRevenue, BorderLayout.CENTER);

        JPanel cardAction = new JPanel(new GridBagLayout()); cardAction.setBackground(COLOR_SURFACE); cardAction.setBorder(new LineBorder(Color.LIGHT_GRAY, 1));
        
        // --- NÚT EXCEL---
        JButton btnExcel = new StyledButton("Xuất Báo Cáo (CSV)", COLOR_SUCCESS, Color.WHITE);
        btnExcel.setPreferredSize(new Dimension(250, 50));
        btnExcel.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Lưu báo cáo doanh thu");
            fc.setSelectedFile(new File("BaoCaoDoanhThu.csv"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                statsController.exportToExcel(fc.getSelectedFile());
            }
        });
        cardAction.add(btnExcel);

        topPanel.add(cardTotal); topPanel.add(cardAction);

        JTabbedPane tabStats = new JTabbedPane(); tabStats.setFont(FONT_BOLD); tabStats.setBackground(COLOR_SURFACE);
        DefaultTableModel modelMonth = new DefaultTableModel(new String[]{"Thời Gian", "Doanh Thu"}, 0); JTable tblMonth = new JTable(modelMonth); styleTable(tblMonth);
        DefaultTableModel modelProp = new DefaultTableModel(new String[]{"Tên Nhà", "Tổng Doanh Thu"}, 0); JTable tblProp = new JTable(modelProp); styleTable(tblProp);
        tabStats.addTab("THEO THÁNG (Năm Nay)", new JScrollPane(tblMonth)); tabStats.addTab("THEO NHÀ (Top Booking)", new JScrollPane(tblProp));

        Runnable loadStats = () -> {
            lblTotalRevenue.setText(String.format("%,.0f VNĐ", statsController.getTotalRevenue()));
            modelMonth.setRowCount(0); modelProp.setRowCount(0);
            int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
            List<Object[]> listMonth = statsController.getMonthlyRevenue(currentYear);
            if (listMonth.isEmpty()) modelMonth.addRow(new Object[]{"Chưa có dữ liệu", "0"});
            for (Object[] row : listMonth) { row[1] = String.format("%,.0f VNĐ", (double)row[1]); modelMonth.addRow(row); }
            List<Object[]> listProp = statsController.getRevenueByProperty();
            if (listProp.isEmpty()) modelProp.addRow(new Object[]{"Chưa có dữ liệu", "0"});
            for (Object[] row : listProp) { row[1] = String.format("%,.0f VNĐ", (double)row[1]); modelProp.addRow(row); }
        };
        loadStats.run();
        
        mainPanel.add(topPanel, BorderLayout.NORTH); mainPanel.add(tabStats, BorderLayout.CENTER);
        return mainPanel;
    }
    class StyledButton extends JButton {
        public StyledButton(String text, Color bg, Color fg) {
            super(text); setBackground(bg); setForeground(fg);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setFocusPainted(false); setBorderPainted(false); setContentAreaFilled(false); setOpaque(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isPressed()) g2.setColor(getBackground().darker());
            else if (getModel().isRollover()) g2.setColor(getBackground().brighter());
            else g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8); g2.dispose(); super.paintComponent(g);
        }
    }

    class PropertyCard extends JPanel {
        public PropertyCard(Property p) {
            setLayout(new BorderLayout()); setBackground(COLOR_SURFACE);
            setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(230, 230, 230), 1), new EmptyBorder(0, 0, 10, 0)));
            setPreferredSize(new Dimension(240, 320));
            JLabel lblImage = new JLabel(); lblImage.setPreferredSize(new Dimension(240, 160)); lblImage.setOpaque(true);
            lblImage.setBackground(Color.LIGHT_GRAY); lblImage.setHorizontalAlignment(SwingConstants.CENTER);
            loadImageSafe(lblImage, p.getLinkAnh(), 240, 160);
            JPanel info = new JPanel(); info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS)); info.setBackground(COLOR_SURFACE); info.setBorder(new EmptyBorder(10, 10, 5, 10));
            JLabel lblTen = new JLabel(p.getTenNha()); lblTen.setFont(new Font("Segoe UI", Font.BOLD, 15)); lblTen.setForeground(COLOR_PRIMARY);
            JLabel lblGia = new JLabel(String.format("%,.0f đ/ngày", p.getGiaThue())); lblGia.setFont(new Font("Segoe UI", Font.BOLD, 16)); lblGia.setForeground(COLOR_DANGER);
            info.add(lblTen); info.add(Box.createVerticalStrut(5)); info.add(new JLabel("📍 " + p.getDiaChi())); info.add(Box.createVerticalStrut(8)); info.add(lblGia);
            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER)); bottom.setBackground(COLOR_SURFACE);
            if ("Đã được chọn".equals(p.getTrangThai())) {
                JLabel lblStatus = new JLabel("HẾT PHÒNG"); lblStatus.setForeground(Color.GRAY); lblStatus.setFont(FONT_BOLD); bottom.add(lblStatus);
            } else {
                JButton btnDat = new StyledButton("Thuê Ngay", COLOR_PRIMARY, Color.WHITE); btnDat.setPreferredSize(new Dimension(150, 35));
                btnDat.addActionListener(e -> handleBookingAction(p)); bottom.add(btnDat);
            }
            add(lblImage, BorderLayout.NORTH); add(info, BorderLayout.CENTER); add(bottom, BorderLayout.SOUTH);
        }
    }

    // --- XỬ LÝ ĐẶT PHÒNG  ---
    private void handleBookingAction(Property p) {
        JSpinner spinStart = new JSpinner(new SpinnerDateModel()); spinStart.setEditor(new JSpinner.DateEditor(spinStart, "dd/MM/yyyy")); spinStart.setValue(new java.util.Date());
        JSpinner spinEnd = new JSpinner(new SpinnerDateModel()); spinEnd.setEditor(new JSpinner.DateEditor(spinEnd, "dd/MM/yyyy"));
        java.util.Calendar cal = java.util.Calendar.getInstance(); cal.add(java.util.Calendar.DAY_OF_MONTH, 1); spinEnd.setValue(cal.getTime());
        JPanel datePanel = new JPanel(new GridLayout(0, 1, 5, 5)); datePanel.add(new JLabel("Ngày bắt đầu:")); datePanel.add(spinStart); datePanel.add(new JLabel("Ngày kết thúc:")); datePanel.add(spinEnd);
        if (JOptionPane.showConfirmDialog(this, datePanel, "Đặt thuê: " + p.getTenNha(), JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Date sqlD1 = new Date(((java.util.Date) spinStart.getValue()).getTime());
                Date sqlD2 = new Date(((java.util.Date) spinEnd.getValue()).getTime());
                long diff = sqlD2.getTime() - sqlD1.getTime();
                long days = TimeUnit.MILLISECONDS.toDays(diff);
                if (days <= 0) { JOptionPane.showMessageDialog(this, "Ngày kết thúc phải sau ngày bắt đầu!"); return; }
                
                // --- GIÁ x SỐ NGÀY ---
                double total = p.getGiaThue() * days;
                
                String msg = String.format("Thời gian: %d ngày\nĐơn giá: %,.0f VNĐ/ngày\nTổng tiền: %,.0f VNĐ\n\nXác nhận gửi yêu cầu?", days, p.getGiaThue(), total);
                if (JOptionPane.showConfirmDialog(this, msg, "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    if (bookingController.createBooking(currentUser.getId(), p.getId(), sqlD1, sqlD2, total)) JOptionPane.showMessageDialog(this, "Gửi yêu cầu thành công!");
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }
    private void styleTextField(JTextField txt) { txt.setFont(FONT_NORMAL); txt.setBorder(BorderFactory.createCompoundBorder(new LineBorder(Color.LIGHT_GRAY, 1), new EmptyBorder(5, 8, 5, 8))); }
    private void styleTable(JTable table) {
        table.setRowHeight(40); table.setFont(FONT_NORMAL); table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 230, 230)); table.setSelectionBackground(new Color(232, 240, 254)); table.setSelectionForeground(Color.BLACK);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer(); centerRenderer.setHorizontalAlignment(SwingConstants.CENTER); table.setDefaultRenderer(Object.class, centerRenderer);
        JTableHeader header = table.getTableHeader(); header.setPreferredSize(new Dimension(0, 45)); header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(COLOR_PRIMARY); lbl.setForeground(Color.WHITE); lbl.setFont(FONT_BOLD); lbl.setOpaque(true); lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(255, 255, 255, 50))); return lbl;
            }
        });
    }
    private void addFormRow(JPanel p, String label, JComponent comp, GridBagConstraints c, int row) {
        c.gridx = 0; c.gridy = row; c.weightx = 0; JLabel lbl = new JLabel(label); lbl.setFont(FONT_NORMAL); p.add(lbl, c);
        c.gridx = 1; c.weightx = 1; p.add(comp, c);
    }
    private void loadImageSafe(JLabel lbl, String path, int w, int h) {
        SwingWorker<ImageIcon, Void> worker = new SwingWorker<>() {
            @Override protected ImageIcon doInBackground() {
                try { if (path == null || path.trim().isEmpty()) throw new Exception();
                    URL url = path.startsWith("http") ? new URL(path) : new java.io.File(path).toURI().toURL();
                    return new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH));
                } catch (Exception e) {
                    BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB); Graphics2D g2 = img.createGraphics();
                    g2.setColor(Color.LIGHT_GRAY); g2.fillRect(0, 0, w, h); g2.setColor(Color.DARK_GRAY); g2.setFont(new Font("Arial", Font.BOLD, 14));
                    g2.drawString("No Image", (w - g2.getFontMetrics().stringWidth("No Image")) / 2, (h + 10) / 2); g2.dispose();
                    return new ImageIcon(img);
                }
            }
            @Override protected void done() { try { lbl.setIcon(get()); } catch (Exception ignored) {} }
        }; worker.execute();
    }
    private String safeStr(Object o) { return o == null ? "" : o.toString(); }
    private void clearForm() { txtTen.setText(""); txtDiaChi.setText(""); txtGia.setText(""); txtDienTich.setText(""); txtLinkAnh.setText(""); lblImagePreview.setIcon(null); lblImagePreview.setText("Chưa chọn ảnh"); }
    private void loadDataCustomer() { 
        pnlProductGrid.removeAll(); 
        pnlProductGrid.add(new JLabel("Đang tải...", SwingConstants.CENTER));
        pnlProductGrid.revalidate(); pnlProductGrid.repaint();
        
        propController.searchPropertiesAsync(txtSearch.getText(), 0).thenAccept(list -> {
            SwingUtilities.invokeLater(() -> {
                pnlProductGrid.removeAll();
                if(list.isEmpty()) {
                    pnlProductGrid.add(new JLabel("Không tìm thấy nhà nào.", SwingConstants.CENTER));
                } else {
                    for(Property p : list) {
                        pnlProductGrid.add(new PropertyCard(p));
                    }
                }
                pnlProductGrid.revalidate(); pnlProductGrid.repaint();
            });
        }).exceptionally(throwable -> {
            SwingUtilities.invokeLater(() -> {
                pnlProductGrid.removeAll();
                pnlProductGrid.add(new JLabel("Lỗi tải dữ liệu.", SwingConstants.CENTER));
                pnlProductGrid.revalidate(); pnlProductGrid.repaint();
            });
            return null;
        });
    }
    private void loadDataAdmin() { modelAdmin.setRowCount(0); for (Property p : propController.searchPropertiesAdvanced("", 0)) modelAdmin.addRow(new Object[]{ p.getId(), p.getTenNha(), p.getDiaChi(), String.format("%,.0f", p.getGiaThue()), p.getDienTich(), p.getTrangThai(), p.getLinkAnh() }); }
    private void updateRevenue() { new Thread(() -> { try { double total = statsController.getTotalRevenue(); SwingUtilities.invokeLater(() -> lblTotalRevenue.setText(String.format("%,.0f VNĐ", total))); } catch (Exception ignored) {} }).start(); }
    private JScrollPane createTrackingPanel() { pnlTracking = new JPanel(); pnlTracking.setLayout(new BoxLayout(pnlTracking, BoxLayout.Y_AXIS)); pnlTracking.setOpaque(false); JScrollPane scroll = new JScrollPane(pnlTracking); scroll.setBorder(null); scroll.getViewport().setBackground(COLOR_BG); return scroll; }
    private void startRentalTracking() {
        scheduler.scheduleAtFixedRate(() -> SwingUtilities.invokeLater(() -> {
            pnlTracking.removeAll(); List<Object[]> rentals = bookingController.getActiveRentals(); long now = System.currentTimeMillis();
            if(rentals.isEmpty()) pnlTracking.add(new JLabel("Chưa có giao dịch thuê nào.", SwingConstants.CENTER));
            for (Object[] row : rentals) {
                // row: [0]=bookingId, [1]=TenNha, [2]=HoTen, [3]=NgayKetThuc, [4]=UserID, [5]=PropertyID
                int bookingUserId = (Integer) row[4];
                if ("ADMIN".equals(currentUser.getVaiTro()) || bookingUserId == currentUser.getId()) {
                    Date endDate = (Date) row[3];
                    long diff = endDate.getTime() - now; long h = TimeUnit.MILLISECONDS.toHours(diff);
                    JPanel item = new JPanel(new BorderLayout(15, 0)); item.setBackground(COLOR_SURFACE); item.setBorder(new LineBorder(Color.LIGHT_GRAY, 1)); item.setMaximumSize(new Dimension(2000, 60));
                    JLabel lblInfo = new JLabel(" " + safeStr(row[1]) + " | " + safeStr(row[2])); lblInfo.setFont(FONT_BOLD);
                    JLabel lblTime = new JLabel(String.format("Còn: %dh %02dp ", h, TimeUnit.MILLISECONDS.toMinutes(diff) % 60)); lblTime.setFont(new Font("Monospaced", Font.BOLD, 15));
                    lblTime.setForeground(h < 0 ? Color.GRAY : (h < 2 ? COLOR_DANGER : COLOR_SUCCESS));
                    if(h < 0) lblTime.setText(" ĐÃ HẾT HẠN ");

                    JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); rightPanel.setOpaque(false);
                    JButton btnReturn = new StyledButton("Đã trả", COLOR_SUCCESS, Color.WHITE);
                    btnReturn.addActionListener(e -> {
                        int bid = (Integer) row[0];
                        int pid = (Integer) row[5];
                        if (JOptionPane.showConfirmDialog(this, "Xác nhận đã trả nhà?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                            if (bookingController.returnBooking(bid, pid)) {
                                JOptionPane.showMessageDialog(this, "Đã đánh dấu trả nhà.");
                                loadDataAdmin();
                            } else {
                                JOptionPane.showMessageDialog(this, "Không thể xử lý. Vui lòng thử lại.");
                            }
                        }
                    });

                    rightPanel.add(lblTime);
                    rightPanel.add(btnReturn);
                    item.add(lblInfo, BorderLayout.CENTER); item.add(rightPanel, BorderLayout.EAST);
                    pnlTracking.add(item); pnlTracking.add(Box.createVerticalStrut(10));
                }
            } pnlTracking.revalidate(); pnlTracking.repaint();
        }), 0, 1, TimeUnit.SECONDS);
    }
    private JPanel createHistoryPanel() { 
        JPanel p = new JPanel(new BorderLayout(15, 15)); p.setOpaque(false); p.setBorder(new EmptyBorder(20, 20, 20, 20));
        DefaultTableModel m = new DefaultTableModel(new String[]{"Mã Đơn", "Tên Nhà", "Ngày Nhận", "Ngày Trả", "Tổng Tiền", "Trạng Thái"}, 0);
        JTable t = new JTable(m); styleTable(t);
        t.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(table, value, s, f, r, c); setHorizontalAlignment(CENTER); setFont(FONT_BOLD);
                String st = (String)value; setForeground("Đã duyệt".equals(st) ? COLOR_SUCCESS : ("Chờ duyệt".equals(st) ? COLOR_WARNING.darker() : COLOR_DANGER)); return this;
            }
        });
        JButton btn = new StyledButton("Làm mới", COLOR_PRIMARY, Color.WHITE); btn.addActionListener(e -> {
            m.setRowCount(0); for(Object[] r : bookingController.getHistoryByUserId(currentUser.getId())) { r[4] = String.format("%,.0f VNĐ", (Double)r[4]); m.addRow(r); }
        }); btn.doClick();
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false); top.add(new JLabel(" Lịch Sử Giao Dịch"), BorderLayout.WEST); top.add(btn, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH); p.add(new JScrollPane(t), BorderLayout.CENTER); return p;
    }
    private void showContractAndQR(int bId, String c, double t, int pId, Runnable run) {
        JDialog d = new JDialog(this, "Thanh Toán", true); d.setSize(500, 600); d.setLocationRelativeTo(this);
        JTextArea txt = new JTextArea("\n HỢP ĐỒNG THUÊ NHÀ\n\n Mã: " + bId + "\n Khách: " + c + "\n Tổng: " + String.format("%,.0f VNĐ", t));
        JButton btn = new StyledButton("Thanh Toán Ngay", COLOR_PRIMARY, Color.WHITE); btn.setPreferredSize(new Dimension(100, 50));
        btn.addActionListener(e -> { d.dispose(); showQRDialog(bId, t, pId, run); });
        d.add(new JScrollPane(txt), BorderLayout.CENTER); d.add(btn, BorderLayout.SOUTH); d.setVisible(true);
    }
    private void showQRDialog(int bId, double amt, int pId, Runnable run) {
        JDialog d = new JDialog(this, "QR Code", true); d.setSize(400, 500); d.setLocationRelativeTo(this);
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(Color.WHITE);
        JLabel img = new JLabel(); loadImageSafe(img, "qr.jpg", 300, 300); img.setHorizontalAlignment(CENTER);
        JPanel btnP = new JPanel(); JButton ok = new StyledButton("Đã Chuyển Tiền", COLOR_SUCCESS, Color.WHITE);
        ok.addActionListener(e -> { if(bookingController.processBooking(bId, "Đã duyệt", pId)) { JOptionPane.showMessageDialog(d, "Thành công!"); d.dispose(); run.run(); }});
        btnP.add(ok); p.add(new JLabel("Số tiền: " + String.format("%,.0f VNĐ", amt), CENTER), BorderLayout.NORTH); p.add(img, BorderLayout.CENTER); p.add(btnP, BorderLayout.SOUTH);
        d.add(p); d.setVisible(true);
    }
    private JPanel createCustomerManagerPanel() {
        JPanel p = new JPanel(new BorderLayout(15, 15)); p.setOpaque(false); p.setBorder(new EmptyBorder(20, 20, 20, 20));
        DefaultTableModel m = new DefaultTableModel(new String[]{"ID", "User", "Họ Tên"}, 0); JTable t = new JTable(m); styleTable(t);
        JButton del = new StyledButton("Xóa Khách Hàng", COLOR_DANGER, Color.WHITE);
        del.addActionListener(e -> {
            int r = t.getSelectedRow(); if(r==-1) return;
            if(JOptionPane.showConfirmDialog(this, "Xóa khách hàng này và toàn bộ dữ liệu?", "Cảnh báo", JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
                if(userController.deleteCustomer(Integer.parseInt(t.getValueAt(r, 0).toString()))) { JOptionPane.showMessageDialog(this, "Đã xóa!"); del.getActionListeners()[0].actionPerformed(null); }
        });
        // Auto load data trick: reusing listener to reload
        if(del.getActionListeners().length > 0) { m.setRowCount(0); for(User u : userController.getCustomers()) m.addRow(new Object[]{u.getId(), u.getTenDangNhap(), u.getHoTen()}); }
        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT)); bot.setOpaque(false); bot.add(del);
        p.add(new JScrollPane(t), BorderLayout.CENTER); p.add(bot, BorderLayout.SOUTH); return p;
    }

	public Color getCOLOR_PRIMARY() {
		return COLOR_PRIMARY;
	}

	public Color getCOLOR_SUCCESS() {
		return COLOR_SUCCESS;
	}

	public Color getCOLOR_DANGER() {
		return COLOR_DANGER;
	}

	public Color getCOLOR_WARNING() {
		return COLOR_WARNING;
	}

	public Color getCOLOR_BG() {
		return COLOR_BG;
	}

	public Color getCOLOR_SURFACE() {
		return COLOR_SURFACE;
	}

	public Font getFONT_BOLD() {
		return FONT_BOLD;
	}

	public Font getFONT_NORMAL() {
		return FONT_NORMAL;
	}

	public Font getFONT_TITLE() {
		return FONT_TITLE;
	}

	public User getCurrentUser() {
		return currentUser;
	}

	public PropertyController getPropController() {
		return propController;
	}

	public BookingController getBookingController() {
		return bookingController;
	}

	public StatsController getStatsController() {
		return statsController;
	}

	public UserController getUserController() {
		return userController;
	}

	public ScheduledExecutorService getScheduler() {
		return scheduler;
	}

	public JTextField getTxtTen() {
		return txtTen;
	}

	public JTextField getTxtDiaChi() {
		return txtDiaChi;
	}

	public JTextField getTxtGia() {
		return txtGia;
	}

	public JTextField getTxtDienTich() {
		return txtDienTich;
	}

	public JTextField getTxtLinkAnh() {
		return txtLinkAnh;
	}

	public JLabel getLblImagePreview() {
		return lblImagePreview;
	}

	public JTable getTblAdmin() {
		return tblAdmin;
	}

	public DefaultTableModel getModelAdmin() {
		return modelAdmin;
	}

	public JTextField getTxtSearch() {
		return txtSearch;
	}

	public JTextField getTxtSearchAdmin() {
		return txtSearchAdmin;
	}

	public JPanel getPnlProductGrid() {
		return pnlProductGrid;
	}

	public JPanel getPnlTracking() {
		return pnlTracking;
	}

	public JLabel getLblTotalRevenue() {
		return lblTotalRevenue;
	}

	public JScrollPane getScrollAdminTable() {
		return scrollAdminTable;
	}

	public boolean isAdminTableVisible() {
		return isAdminTableVisible;
	}

	public void setTxtTen(JTextField txtTen) {
		this.txtTen = txtTen;
	}

	public void setTxtDiaChi(JTextField txtDiaChi) {
		this.txtDiaChi = txtDiaChi;
	}

	public void setTxtGia(JTextField txtGia) {
		this.txtGia = txtGia;
	}

	public void setTxtDienTich(JTextField txtDienTich) {
		this.txtDienTich = txtDienTich;
	}

	public void setTxtLinkAnh(JTextField txtLinkAnh) {
		this.txtLinkAnh = txtLinkAnh;
	}

	public void setLblImagePreview(JLabel lblImagePreview) {
		this.lblImagePreview = lblImagePreview;
	}

	public void setTblAdmin(JTable tblAdmin) {
		this.tblAdmin = tblAdmin;
	}

	public void setModelAdmin(DefaultTableModel modelAdmin) {
		this.modelAdmin = modelAdmin;
	}

	public void setTxtSearch(JTextField txtSearch) {
		this.txtSearch = txtSearch;
	}

	public void setTxtSearchAdmin(JTextField txtSearchAdmin) {
		this.txtSearchAdmin = txtSearchAdmin;
	}

	public void setPnlProductGrid(JPanel pnlProductGrid) {
		this.pnlProductGrid = pnlProductGrid;
	}

	public void setPnlTracking(JPanel pnlTracking) {
		this.pnlTracking = pnlTracking;
	}

	public void setScrollAdminTable(JScrollPane scrollAdminTable) {
		this.scrollAdminTable = scrollAdminTable;
	}

	public void setAdminTableVisible(boolean isAdminTableVisible) {
		this.isAdminTableVisible = isAdminTableVisible;
	}

	@Override
	public String toString() {
		return "MainApp [COLOR_PRIMARY=" + COLOR_PRIMARY + ", COLOR_SUCCESS=" + COLOR_SUCCESS + ", COLOR_DANGER="
				+ COLOR_DANGER + ", COLOR_WARNING=" + COLOR_WARNING + ", COLOR_BG=" + COLOR_BG + ", COLOR_SURFACE="
				+ COLOR_SURFACE + ", FONT_BOLD=" + FONT_BOLD + ", FONT_NORMAL=" + FONT_NORMAL + ", FONT_TITLE="
				+ FONT_TITLE + ", currentUser=" + currentUser + ", propController=" + propController
				+ ", bookingController=" + bookingController + ", statsController=" + statsController
				+ ", userController=" + userController + ", scheduler=" + scheduler + ", txtTen=" + txtTen
				+ ", txtDiaChi=" + txtDiaChi + ", txtGia=" + txtGia + ", txtDienTich=" + txtDienTich + ", txtLinkAnh="
				+ txtLinkAnh + ", lblImagePreview=" + lblImagePreview + ", tblAdmin=" + tblAdmin + ", modelAdmin="
				+ modelAdmin + ", txtSearch=" + txtSearch + ", txtSearchAdmin=" + txtSearchAdmin + ", pnlProductGrid="
				+ pnlProductGrid + ", pnlTracking=" + pnlTracking + ", lblTotalRevenue=" + lblTotalRevenue
				+ ", scrollAdminTable=" + scrollAdminTable + ", isAdminTableVisible=" + isAdminTableVisible + "]";
	}
}