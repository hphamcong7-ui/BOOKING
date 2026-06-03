package view;

import controller.UserController;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginFrame extends JFrame {

    // Màu, font dùng chung cho giao diện
    // Khai báo
    private final Color COLOR_PRIMARY = new Color(0, 86, 179);
    private final Color COLOR_BG = new Color(240, 242, 245);
    private final Color COLOR_SURFACE = Color.WHITE;

    private final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    private final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);

    // Ô nhập tài khoản và mật khẩu
    private JTextField txtUser;
    private JPasswordField txtPass;

    // Controller xử lý đăng nhập
    private final UserController userController;

    public LoginFrame() {

        // Khởi tạo controller
        userController = new UserController();

        // Set giao diện theo hệ điều hành 
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        setupUI();
    }

    private void setupUI() {

        setTitle("Đăng Nhập - BlueHome Rental");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // canh giữa màn hình
        setResizable(false);

        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout());

        // ===== HEADER =====
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        headerPanel.setBackground(COLOR_PRIMARY);

        JLabel lblLogo = new JLabel("BlueHome Rental System");
        lblLogo.setFont(FONT_TITLE);
        lblLogo.setForeground(Color.WHITE);

        headerPanel.add(lblLogo);

        // ===== FORM NHẬP =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(COLOR_BG);
        formPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblWelcome = new JLabel("Vui lòng đăng nhập");
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblWelcome.setForeground(Color.GRAY);
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(lblWelcome, gbc);

        // Label tài khoản
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        JLabel lblUser = new JLabel("Tài khoản:");
        lblUser.setFont(FONT_BOLD);
        formPanel.add(lblUser, gbc);

        gbc.gridx = 1;
        txtUser = new JTextField(15);
        txtUser.setFont(FONT_NORMAL);
        txtUser.setPreferredSize(new Dimension(200, 35));
        formPanel.add(txtUser, gbc);

        // Label mật khẩu
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(FONT_BOLD);
        formPanel.add(lblPass, gbc);

        gbc.gridx = 1;
        txtPass = new JPasswordField(15);
        txtPass.setFont(FONT_NORMAL);
        txtPass.setPreferredSize(new Dimension(200, 35));
        formPanel.add(txtPass, gbc);

        // ===== PHẦN NÚT =====
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(COLOR_BG);
        bottomPanel.setBorder(new EmptyBorder(0, 40, 30, 40));

        JButton btnLogin = new JButton("ĐĂNG NHẬP");
        btnLogin.setBackground(COLOR_PRIMARY);
        btnLogin.setForeground(Color.BLACK); // chữ đen cho dễ nhìn
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setPreferredSize(new Dimension(100, 45));

        // Phần đăng ký
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        registerPanel.setBackground(COLOR_BG);

        JLabel lblAsk = new JLabel("Chưa có tài khoản?");
        lblAsk.setFont(FONT_NORMAL);

        JButton btnRegister = new JButton("Đăng ký ngay");
        btnRegister.setFont(FONT_BOLD);
        btnRegister.setBorderPainted(false);
        btnRegister.setContentAreaFilled(false);
        btnRegister.setForeground(COLOR_PRIMARY);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));

        registerPanel.add(lblAsk);
        registerPanel.add(btnRegister);

        bottomPanel.add(btnLogin, BorderLayout.NORTH);
        bottomPanel.add(registerPanel, BorderLayout.SOUTH);

        // ===== EVENT =====
        btnLogin.addActionListener(e -> handleLogin());
        btnRegister.addActionListener(e -> new RegisterDialog(this).setVisible(true));

        // Nhấn Enter để login 
        KeyAdapter enterKey = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    handleLogin();
            }
        };
        txtUser.addKeyListener(enterKey);
        txtPass.addKeyListener(enterKey);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void handleLogin() {

        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        User u = userController.login(user, pass);

        if (u != null) {
            JOptionPane.showMessageDialog(this,
                    "Đăng nhập thành công!\nXin chào " + u.getHoTen());

            new MainApp(u).setVisible(true);
            this.dispose(); // đóng màn login
        } else {
            JOptionPane.showMessageDialog(this,
                    "Sai tên đăng nhập hoặc mật khẩu!",
                    "Lỗi Đăng Nhập",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new LoginFrame().setVisible(true)
        );
    }
}
