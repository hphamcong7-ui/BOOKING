package controller;

import database.ConnectDB;
import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.sql.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import model.Property;

public class PropertyController {

    private static final ExecutorService executor = Executors.newCachedThreadPool();

    public boolean addProperty(Property p) {

        String sql = "INSERT INTO Properties (TenNha, MoTa, DiaChi, GiaThue, DienTich, TrangThai, LinkAnh) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, p.getTenNha());
            ps.setNString(2, p.getMoTa());
            ps.setNString(3, p.getDiaChi());
            ps.setDouble(4, p.getGiaThue());
            ps.setDouble(5, p.getDienTich());
            ps.setNString(6, "Còn trống");

            ps.setString(7, p.getLinkAnh());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Property> searchPropertiesAdvanced(String keyword, double maxPrice) {

        List<Property> list = new ArrayList<>();
        String sql = "SELECT * FROM Properties WHERE (TrangThai = N'Còn trống' OR TrangThai = N'Đã được chọn') " +
                     "AND (TenNha LIKE ? OR DiaChi LIKE ?) " +
                     "AND (? = 0 OR GiaThue <= ?)";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String query = "%" + keyword + "%";

            ps.setNString(1, query);
            ps.setNString(2, query);

            ps.setDouble(3, maxPrice);
            ps.setDouble(4, maxPrice);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(mapRowToProperty(rs));
                }
            }

        } catch (Exception e) { 
            e.printStackTrace(); 
        }

        return list;
    }

    // Phương thức tìm kiếm bất đồng bộ để tối ưu hiệu năng
    public CompletableFuture<List<Property>> searchPropertiesAsync(String keyword, double maxPrice) {
        return CompletableFuture.supplyAsync(() -> searchPropertiesAdvanced(keyword, maxPrice), executor);
    }

    private Property mapRowToProperty(ResultSet rs) throws SQLException {

        // ánh xạ 1 dòng dữ liệu thành object Property
        return new Property(
            rs.getInt("ID"),
            rs.getNString("TenNha"),
            rs.getNString("MoTa"),
            rs.getNString("DiaChi"),
            rs.getDouble("GiaThue"),
            rs.getDouble("DienTich"),
            rs.getNString("TrangThai"),
            rs.getString("LinkAnh")
        );
    }

    public boolean deleteProperty(int id) {

        String sqlDeleteBookings = "DELETE FROM Bookings WHERE PropertyID = ?";
        String sqlDeleteProperty = "DELETE FROM Properties WHERE ID = ?";

        Connection conn = null;

        try {
            conn = ConnectDB.getConnection();
            conn.setAutoCommit(false);
            // dùng transaction để xóa cho an toàn

            try (PreparedStatement ps1 = conn.prepareStatement(sqlDeleteBookings)) {
                ps1.setInt(1, id);
                ps1.executeUpdate();
            }

            // xóa nhà sau khi xóa booking liên quan
            try (PreparedStatement ps2 = conn.prepareStatement(sqlDeleteProperty)) {
                ps2.setInt(1, id);
                ps2.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (Exception e) {

            try { 
                if (conn != null) conn.rollback(); 
            } catch (Exception ex) {}

            e.printStackTrace();
            return false;

        } finally {

            try { 
                if (conn != null) conn.close(); 
            } catch (Exception ex) {}
        }
    }

    public boolean updateProperty(Property p) {

        String sql = "UPDATE Properties SET TenNha = ?, DiaChi = ?, GiaThue = ?, DienTich = ?, LinkAnh = ?, MoTa = ? " +
                     "WHERE id = ?";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setNString(1, p.getTenNha());
            pstmt.setNString(2, p.getDiaChi());
            pstmt.setDouble(3, p.getGiaThue());
            pstmt.setDouble(4, p.getDienTich());
            pstmt.setString(5, p.getLinkAnh());

            // tránh bị null mô tả
            pstmt.setNString(6, p.getMoTa() == null ? "" : p.getMoTa());

            pstmt.setInt(7, p.getId());

            return pstmt.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatus(int propId, String newStatus) {

        String sql = "UPDATE Properties SET TrangThai = ? WHERE ID = ?";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, newStatus);
            ps.setInt(2, propId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Property> getAllProperties() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public List<Property> search(String keyword) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    // Phương thức xuất dữ liệu sang XML đơn giản
    public void exportToXML(List<Property> properties, String filePath) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<properties>\n");
        for (Property p : properties) {
            sb.append("  <property>\n");
            sb.append("    <id>" + p.getId() + "</id>\n");
            sb.append("    <tenNha>" + escapeXML(p.getTenNha()) + "</tenNha>\n");
            sb.append("    <moTa>" + escapeXML(p.getMoTa()) + "</moTa>\n");
            sb.append("    <diaChi>" + escapeXML(p.getDiaChi()) + "</diaChi>\n");
            sb.append("    <giaThue>" + p.getGiaThue() + "</giaThue>\n");
            sb.append("    <dienTich>" + p.getDienTich() + "</dienTich>\n");
            sb.append("    <trangThai>" + escapeXML(p.getTrangThai()) + "</trangThai>\n");
            sb.append("    <linkAnh>" + escapeXML(p.getLinkAnh()) + "</linkAnh>\n");
            sb.append("  </property>\n");
        }
        sb.append("</properties>\n");

        String secretBase64 = System.getenv("APP_SECRET");
        byte[] xmlBytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        if (secretBase64 != null && !secretBase64.isEmpty()) {
            // AES-GCM encrypt
            try {
                byte[] key = Base64.getDecoder().decode(secretBase64);
                byte[] iv = new byte[12];
                SecureRandom sr = new SecureRandom(); sr.nextBytes(iv);
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                SecretKeySpec ks = new SecretKeySpec(key, "AES");
                GCMParameterSpec spec = new GCMParameterSpec(128, iv);
                cipher.init(Cipher.ENCRYPT_MODE, ks, spec);
                byte[] cipherText = cipher.doFinal(xmlBytes);
                try (FileOutputStream fos = new FileOutputStream(filePath)) {
                    fos.write(iv);
                    fos.write(cipherText);
                }
                return;
            } catch (Exception e) {
                throw new IOException("Encryption failed: " + e.getMessage(), e);
            }
        }

        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(sb.toString());
        }
    }

    // Phương thức nhập dữ liệu từ XML đơn giản
    public List<Property> importFromXML(String filePath) throws IOException {
        List<Property> properties = new ArrayList<>();
        String secretBase64 = System.getenv("APP_SECRET");
        String content = null;
        if (secretBase64 != null && !secretBase64.isEmpty()) {
            // read bytes and decrypt
            try {
                byte[] all = Files.readAllBytes(Paths.get(filePath));
                byte[] key = Base64.getDecoder().decode(secretBase64);
                byte[] iv = new byte[12];
                System.arraycopy(all, 0, iv, 0, 12);
                byte[] cipherText = new byte[all.length - 12];
                System.arraycopy(all, 12, cipherText, 0, cipherText.length);
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                SecretKeySpec ks = new SecretKeySpec(key, "AES");
                GCMParameterSpec spec = new GCMParameterSpec(128, iv);
                cipher.init(Cipher.DECRYPT_MODE, ks, spec);
                byte[] plain = cipher.doFinal(cipherText);
                content = new String(plain, StandardCharsets.UTF_8);
            } catch (Exception e) {
                throw new IOException("Decryption failed: " + e.getMessage(), e);
            }
        } else {
            content = new String(Files.readAllBytes(Paths.get(filePath)), StandardCharsets.UTF_8);
        }

        try (BufferedReader reader = new BufferedReader(new java.io.StringReader(content))) {
            String line;
            Property currentProperty = null;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("<property>")) {
                    currentProperty = new Property();
                } else if (line.startsWith("<id>") && currentProperty != null) {
                    currentProperty.setId(Integer.parseInt(extractValue(line)));
                } else if (line.startsWith("<tenNha>") && currentProperty != null) {
                    currentProperty.setTenNha(extractValue(line));
                } else if (line.startsWith("<moTa>") && currentProperty != null) {
                    currentProperty.setMoTa(extractValue(line));
                } else if (line.startsWith("<diaChi>") && currentProperty != null) {
                    currentProperty.setDiaChi(extractValue(line));
                } else if (line.startsWith("<giaThue>") && currentProperty != null) {
                    currentProperty.setGiaThue(Double.parseDouble(extractValue(line)));
                } else if (line.startsWith("<dienTich>") && currentProperty != null) {
                    currentProperty.setDienTich(Double.parseDouble(extractValue(line)));
                } else if (line.startsWith("<trangThai>") && currentProperty != null) {
                    currentProperty.setTrangThai(extractValue(line));
                } else if (line.startsWith("<linkAnh>") && currentProperty != null) {
                    currentProperty.setLinkAnh(extractValue(line));
                } else if (line.startsWith("</property>") && currentProperty != null) {
                    properties.add(currentProperty);
                    currentProperty = null;
                }
            }
        }
        return properties;
    }

    private String escapeXML(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;");
    }

    private String extractValue(String xmlLine) {
        int start = xmlLine.indexOf('>') + 1;
        int end = xmlLine.lastIndexOf('<');
        return xmlLine.substring(start, end);
    }
}
