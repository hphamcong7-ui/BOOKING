package utils;

import java.awt.Color;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

public class InputValidator {

    private static final Color ERROR_COLOR = new Color(255, 230, 230);
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(".*(\\b(union|select|insert|delete|update|drop|create|alter|exec|execute)\\b).*", Pattern.CASE_INSENSITIVE);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Kiểm tra ô nhập có bị trống không
    public static boolean isEmpty(JTextField txt, String fieldName) {
        if (txt.getText().trim().isEmpty()) {
            showError(txt, "Vui lòng nhập " + fieldName + "!");
            return true;
        }
        reset(txt);
        return false;
    }

    // Kiểm tra số dương (giá, diện tích,...)
    public static boolean isPositiveNumber(JTextField txt, String fieldName) {
        try {
            double value = Double.parseDouble(txt.getText().trim());
            if (value <= 0) {
                showError(txt, fieldName + " phải lớn hơn 0!");
                return false;
            }
            reset(txt);
            return true;
        } catch (NumberFormatException e) {
            showError(txt, fieldName + " phải là số hợp lệ!");
            return false;
        }
    }

    // Kiểm tra chống SQL Injection
    public static boolean isSafeInput(JTextField txt, String fieldName) {
        String input = txt.getText().trim();
        if (SQL_INJECTION_PATTERN.matcher(input).matches()) {
            showError(txt, fieldName + " chứa ký tự không hợp lệ!");
            return false;
        }
        reset(txt);
        return true;
    }

    // Kiểm tra email hợp lệ
    public static boolean isValidEmail(JTextField txt, String fieldName) {
        String email = txt.getText().trim();
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showError(txt, fieldName + " không hợp lệ!");
            return false;
        }
        reset(txt);
        return true;
    }

    // Kiểm tra độ dài mật khẩu
    public static boolean isValidPassword(JTextField txt, String fieldName, int minLength) {
        String password = txt.getText().trim();
        if (password.length() < minLength) {
            showError(txt, fieldName + " phải có ít nhất " + minLength + " ký tự!");
            return false;
        }
        reset(txt);
        return true;
    }

    // --- helper ---
    private static void showError(JTextField txt, String message) {
        JOptionPane.showMessageDialog(null, message, "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        txt.setBackground(ERROR_COLOR);
        txt.requestFocus();
    }

    private static void reset(JTextField txt) {
        txt.setBackground(Color.WHITE);
    }
}
