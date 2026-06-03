package controller;

import database.ConnectDB;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class StatsController {

    public double getTotalRevenue() {

        double total = 0;

        String sql = "SELECT SUM(TongTien) FROM Bookings WHERE TrangThai = N'Đã duyệt'";
        // chỉ tính những đơn đã duyệt

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next())
                total = rs.getDouble(1);
                // cột đầu tiên là tổng tiền

        } catch (Exception e) { 
            e.printStackTrace(); 
        }

        return total;
    }

    public List<Object[]> getMonthlyRevenue(int year) {

        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT MONTH(NgayBatDau) as Thang, SUM(TongTien) as Tien " +
                     "FROM Bookings " +
                     "WHERE YEAR(NgayBatDau) = ? AND TrangThai = N'Đã duyệt' " +
                     "GROUP BY MONTH(NgayBatDau) " +
                     "ORDER BY Thang ASC";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, year);
            // truyền năm cần thống kê

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    list.add(new Object[]{
                        "Tháng " + rs.getInt("Thang"),
                        rs.getDouble("Tien")
                    });
                }
            }

        } catch (Exception e) { 
            e.printStackTrace(); 
        }

        return list;
    }

    public List<Object[]> getRevenueByProperty() {

        List<Object[]> list = new ArrayList<>();

        String sql = "SELECT p.TenNha, SUM(b.TongTien) as Tong " +
                     "FROM Bookings b " +
                     "JOIN Properties p ON b.PropertyID = p.ID " +
                     "WHERE b.TrangThai = N'Đã duyệt' " +
                     "GROUP BY p.TenNha " +
                     "ORDER BY Tong DESC";
                     // sắp xếp nhà có doanh thu cao trước

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                    rs.getNString("TenNha"),
                    rs.getDouble("Tong")
                });
            }

        } catch (Exception e) { 
            e.printStackTrace(); 
        }

        return list;
    }

    // --- XUẤT FILE CSV ---
    public void exportToExcel(File file) {

        // nếu chưa có .csv thì tự thêm
        if (!file.getName().toLowerCase().endsWith(".csv"))
            file = new File(file.getAbsolutePath() + ".csv");

        try (PrintWriter pw = new PrintWriter(
                new FileWriter(file, java.nio.charset.StandardCharsets.UTF_8))) {

            pw.write('\ufeff');
            // BOM để Excel đọc được tiếng Việt

            pw.println("BÁO CÁO DOANH THU BLUEHOME");
            pw.println("Thời gian xuất:," + new java.util.Date());
            pw.println();

            pw.println("1. DOANH THU THEO THÁNG");
            pw.println("Tháng,Doanh Thu (VNĐ)");

            for (Object[] row : getMonthlyRevenue(
                    java.util.Calendar.getInstance().get(java.util.Calendar.YEAR))) {

                pw.println(row[0] + "," + String.format("%.0f", row[1]));
            }

            pw.println();
            pw.println("2. TOP NHÀ CÓ DOANH THU CAO");
            pw.println("Tên Nhà,Tổng Doanh Thu (VNĐ)");

            for (Object[] row : getRevenueByProperty()) {

                // replace dấu phẩy để tránh lỗi cột CSV
                pw.println(
                    row[0].toString().replace(",", " -") + "," +
                    String.format("%.0f", row[1])
                );
            }

            JOptionPane.showMessageDialog(
                null,
                "Xuất file thành công!\n" + file.getAbsolutePath()
            );

            if (java.awt.Desktop.isDesktopSupported())
                java.awt.Desktop.getDesktop().open(file);

        } catch (Exception e) {

            e.printStackTrace();
            JOptionPane.showMessageDialog(
                null,
                "Lỗi khi xuất file: " + e.getMessage()
            );
        }
    }
}
