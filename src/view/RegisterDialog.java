package view;

import controller.UserController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class RegisterDialog extends JDialog {

    // Các ô nhập liệu
    private JTextField txtUser, txtName;
    private JPasswordField txtPass, txtConfirmPass;

    // Controller xử lý đăng ký
    private UserController userController;

    public RegisterDialog(Frame parent) {

        // true = dialog dạng modal (không cho click ra ngoài)
        super(parent, "Đăng Ký Tài Khoản", true);

        userController = new UserController();
        setupUI();
    }

    private void setupUI() {

        setSize(400, 350);
        setLocationRelativeTo(getParent());
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ===== TIÊU ĐỀ =====
        JLabel lblTitle = new JLabel("TẠO TÀI KHOẢN KHÁCH HÀNG");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(0, 86, 179));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(lblTitle, gbc);

        // ===== FORM NHẬP =====
        gbc.gridwidth = 1;

        addInput(new JLabel("Họ và Tên:"), txtName = new JTextField(15), gbc, 1);
        addInput(new JLabel("Tên đăng nhập:"), txtUser = new JTextField(15), gbc, 2);
        addInput(new JLabel("Mật khẩu:"), txtPass = new JPasswordField(15), gbc, 3);
        addInput(new JLabel("Nhập lại MK:"), txtConfirmPass = new JPasswordField(15), gbc, 4);

        // ===== NÚT BẤM =====
        JPanel btnPanel = new JPanel();

        JButton btnReg = new JButton("Đăng Ký");
        JButton btnCancel = new JButton("Hủy Bỏ");

        btnReg.setBackground(new Color(40, 167, 69));
        btnReg.setForeground(Color.BLACK);

        btnPanel.add(btnReg);
        btnPanel.add(btnCancel);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        add(btnPanel, gbc);

        // ===== SỰ KIỆN =====
        btnCancel.addActionListener(e -> dispose()); // đóng dialog
        btnReg.addActionListener(this::handleRegister);
    }

    // Hàm nhỏ để add label + ô nhập cho gọn
    private void addInput(JLabel lbl, JComponent field,
                          GridBagConstraints gbc, int y) {

        gbc.gridx = 0;
        gbc.gridy = y;
        add(lbl, gbc);

        gbc.gridx = 1;
        add(field, gbc);
    }

    private void handleRegister(ActionEvent e) {

        String name = txtName.getText().trim();
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        String confirm = new String(txtConfirmPass.getPassword());

        // 1. Kiểm tra dữ liệu cơ bản
        if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng điền đầy đủ thông tin!");
            return;
        }

        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this,
                    "Mật khẩu xác nhận không khớp!",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Kiểm tra trùng tên đăng nhập
        if (userController.isUsernameExist(user)) {
            JOptionPane.showMessageDialog(this,
                    "Tên đăng nhập này đã tồn tại!",
                    "Lỗi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 3. Gọi controller để lưu xuống DB
        boolean success = userController.registerUser(user, pass, name);

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Đăng ký thành công! Vui lòng đăng nhập.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Lỗi hệ thống! Không thể đăng ký.");
        }
    }
}
