package controller;

import database.ConnectDB;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import model.User;

public class UserController {
    
    // New: PBKDF2 hashing with salt. Stored format: pbkdf2$<iter>$<saltBase64>$<hashBase64>
    private static final int PBKDF2_ITER = 65536;
    private static final int PBKDF2_KEYLEN = 256; // bits

    private String hashPassword(String password) {
        try {
            byte[] salt = new byte[16];
            SecureRandom sr = new SecureRandom();
            sr.nextBytes(salt);
            byte[] hash = pbkdf2(password.toCharArray(), salt, PBKDF2_ITER, PBKDF2_KEYLEN);
            return String.format("pbkdf2$%d$%s$%s", PBKDF2_ITER, Base64.getEncoder().encodeToString(salt), Base64.getEncoder().encodeToString(hash));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLen) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLen);
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        return skf.generateSecret(spec).getEncoded();
    }

    private String sha256Hex(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) { throw new RuntimeException(e); }
    }

    private boolean verifyPasswordAndNeedsUpgrade(String password, String stored) {
        try {
            if (stored == null) return false;
            if (stored.startsWith("pbkdf2$")) {
                String[] parts = stored.split("\\$", 4);
                if (parts.length != 4) return false;
                int iter = Integer.parseInt(parts[1]);
                byte[] salt = Base64.getDecoder().decode(parts[2]);
                byte[] hash = Base64.getDecoder().decode(parts[3]);
                byte[] calc = pbkdf2(password.toCharArray(), salt, iter, hash.length * 8);
                return MessageDigest.isEqual(calc, hash);
            }
            // legacy: stored SHA-256 hex
            if (stored.matches("[0-9a-fA-F]{64}")) {
                if (sha256Hex(password).equalsIgnoreCase(stored)) return true; // upgrade afterwards
            }
            // plain-text (legacy)
            if (password.equals(stored)) return true; // upgrade afterwards
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
    
    public User login(String username, String password) {

        String sql = "SELECT ID, TenDangNhap, HoTen, VaiTro, MatKhau " +
                     "FROM Users WHERE TenDangNhap = ?";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String storedPassword = rs.getString("MatKhau");
                    boolean ok = verifyPasswordAndNeedsUpgrade(password, storedPassword);
                    if (ok) {
                        // If legacy format (plain or old sha256), upgrade to PBKDF2
                        if (storedPassword == null || !storedPassword.startsWith("pbkdf2$")) {
                            updatePasswordToHashed(username, password);
                        }
                        return new User(
                            rs.getInt("ID"),
                            rs.getString("TenDangNhap"),
                            rs.getString("HoTen"),
                            rs.getString("VaiTro")
                        );
                    }
                }
            }

        } catch (Exception e) { 
            e.printStackTrace(); 
        }

        return null;
    }
    
    // kiểm tra tên đăng nhập đã tồn tại chưa
    public boolean isUsernameExist(String username) {

        String sql = "SELECT COUNT(*) FROM Users WHERE TenDangNhap = ?";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Method to update plain text password to hashed
    private void updatePasswordToHashed(String username, String plainPassword) {
        String hashed = hashPassword(plainPassword);
        String sql = "UPDATE Users SET MatKhau = ? WHERE TenDangNhap = ?";
        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hashed);
            ps.setString(2, username);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // đăng ký tài khoản mới (mặc định là CUSTOMER)
    public boolean registerUser(String username, String password, String fullName) {

        String sql = "INSERT INTO Users (TenDangNhap, MatKhau, HoTen, VaiTro) " +
                     "VALUES (?, ?, ?, 'CUSTOMER')";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, hashPassword(password)); // Mã hóa mật khẩu trước khi lưu

            // họ tên có tiếng Việt
            ps.setNString(3, fullName);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // lấy danh sách người dùng là khách hàng
    public List<User> getCustomers() {

        List<User> list = new ArrayList<>();

        String sql = "SELECT * FROM Users WHERE VaiTro = 'CUSTOMER'";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                User u = new User();

                u.setId(rs.getInt("ID"));
                u.setTenDangNhap(rs.getString("TenDangNhap"));
                u.setHoTen(rs.getNString("HoTen"));
                u.setVaiTro(rs.getString("VaiTro"));

                list.add(u);
            }

        } catch (Exception e) { 
            e.printStackTrace(); 
        }

        return list;
    }

    // xóa khách hàng (kèm theo lịch sử đặt)
    public boolean deleteCustomer(int userId) {

        String sqlBook = "DELETE FROM Bookings WHERE UserID = ?";
        String sqlUser = "DELETE FROM Users WHERE ID = ?";

        Connection conn = null;

        try {
            conn = ConnectDB.getConnection();
            conn.setAutoCommit(false);
            // dùng transaction để tránh xóa nửa chừng

            try (PreparedStatement ps1 = conn.prepareStatement(sqlBook)) {
                ps1.setInt(1, userId);
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = conn.prepareStatement(sqlUser)) {
                ps2.setInt(1, userId);
                ps2.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {

            try { 
                if (conn != null) conn.rollback(); 
            } catch (SQLException ex) {}

            e.printStackTrace();
            return false;

        } finally {

            try { 
                if (conn != null) conn.close(); 
            } catch (SQLException ex) {}
        }
    }
}
