package controller;

import database.ConnectDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingController {

    // 1. LẤY LỊCH SỬ GIAO DỊCH 
    public List<Object[]> getHistoryByUserId(int userId) {

        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT b.ID, p.TenNha, b.NgayBatDau, b.NgayKetThuc, b.TongTien, b.TrangThai " +
                     "FROM Bookings b " +
                     "JOIN Properties p ON b.PropertyID = p.ID " +
                     "WHERE b.UserID = ? " +
                     "ORDER BY b.ID DESC"; 

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getInt("ID"),
                        rs.getNString("TenNha"),
                        rs.getDate("NgayBatDau"),
                        rs.getDate("NgayKetThuc"),
                        rs.getDouble("TongTien"),
                        rs.getNString("TrangThai")
                    });
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // 2. TẠO YÊU CẦU THUÊ NHÀ
    public boolean createBooking(int userId, int propId, Date start, Date end, double total) {

        String sql = "INSERT INTO Bookings (UserID, PropertyID, NgayBatDau, NgayKetThuc, TongTien, TrangThai) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, propId);
            ps.setDate(3, start);
            ps.setDate(4, end);
            ps.setDouble(5, total);

            // mặc định khi tạo là chờ admin duyệt
            ps.setNString(6, "Chờ duyệt"); 

            return ps.executeUpdate() > 0;
            // nếu insert được thì trả true

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 3. ADMIN: LẤY DANH SÁCH ĐƠN CHỜ DUYỆT
    public List<Object[]> getPendingBookings() {

        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT b.ID, u.HoTen, p.TenNha, b.NgayBatDau, b.TongTien, b.TrangThai, p.ID " +
                     "FROM Bookings b " +
                     "JOIN Users u ON b.UserID = u.ID " +
                     "JOIN Properties p ON b.PropertyID = p.ID " +
                     "WHERE b.TrangThai = N'Chờ duyệt'";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                list.add(new Object[]{
                    rs.getInt(1),
                    rs.getNString(2),
                    rs.getNString(3),
                    rs.getDate(4),
                    rs.getDouble(5),
                    rs.getNString(6),
                    rs.getInt(7)
                });
            }

        } catch (Exception e) { 
            e.printStackTrace(); 
        }

        return list;
    }

    // 4. ADMIN: DUYỆT / TỪ CHỐI ĐƠN
    public boolean processBooking(int bookingId, String status, int propertyId) {

        String sqlUpdateBooking = "UPDATE Bookings SET TrangThai = ? WHERE ID = ?";
        String sqlUpdateProperty = "UPDATE Properties SET TrangThai = N'Đã được chọn' WHERE ID = ?";

        Connection conn = null;

        try {
            conn = ConnectDB.getConnection();
            conn.setAutoCommit(false);
            // tắt auto commit để xử lý nhiều câu lệnh

            try (PreparedStatement ps1 = conn.prepareStatement(sqlUpdateBooking)) {
                ps1.setNString(1, status);
                ps1.setInt(2, bookingId);
                ps1.executeUpdate();
            }

            // chỉ khi duyệt thì mới update trạng thái nhà
            if ("Đã duyệt".equals(status)) {

                try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdateProperty)) {
                    ps2.setInt(1, propertyId);
                    ps2.executeUpdate();
                }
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

    // 5. LẤY DANH SÁCH ĐANG THUÊ 
    public List<Object[]> getActiveRentals() {

        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT b.ID as BookingID, p.TenNha, u.HoTen, b.NgayKetThuc, b.UserID, p.ID as PropertyID " +
                     "FROM Bookings b " +
                     "JOIN Properties p ON b.PropertyID = p.ID " +
                     "JOIN Users u ON b.UserID = u.ID " +
                     "WHERE b.TrangThai = N'Đã duyệt'";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                list.add(new Object[]{
                    rs.getInt("BookingID"),
                    rs.getNString("TenNha"),
                    rs.getNString("HoTen"),
                    rs.getDate("NgayKetThuc"),
                    rs.getInt("UserID"),
                    rs.getInt("PropertyID")
                });
            }

        } catch (Exception e) { 
            e.printStackTrace(); 
        }

        return list;
    }
    public boolean returnBooking(int bookingId, int propertyId) {

        String sqlUpdateBooking = "UPDATE Bookings SET TrangThai = N'Đã trả', NgayKetThuc = ? WHERE ID = ?";
        String sqlUpdateProperty = "UPDATE Properties SET TrangThai = N'Còn trống' WHERE ID = ?";

        Connection conn = null;

        try {
            conn = ConnectDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(sqlUpdateBooking)) {
                ps1.setDate(1, new Date(System.currentTimeMillis()));
                ps1.setInt(2, bookingId);
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdateProperty)) {
                ps2.setInt(1, propertyId);
                ps2.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ex) {}
            e.printStackTrace();
            return false;
        } finally {
            try { if (conn != null) conn.close(); } catch (Exception ex) {}
        }
    }
}
