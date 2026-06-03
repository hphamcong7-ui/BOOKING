package model;

public class Property {

    private int id;
    private String tenNha;
    private String moTa;
    private String diaChi;
    private double giaThue;
    private double dienTich;
    private String trangThai;
    private String linkAnh;
    
    public Property() {
    }
    public Property(int id, String tenNha, String moTa, String diaChi,
                    double giaThue, double dienTich, String trangThai, String linkAnh) {

        this.id = id;
        this.tenNha = tenNha;
        this.moTa = moTa;
        this.diaChi = diaChi;
        this.giaThue = giaThue;
        this.dienTich = dienTich;
        this.trangThai = trangThai;
        this.linkAnh = linkAnh;
    }
    public Property(String tenNha, String moTa, String diaChi,
                    double giaThue, double dienTich, String linkAnh) {

        this.tenNha = tenNha;
        this.moTa = moTa;
        this.diaChi = diaChi;
        this.giaThue = giaThue;
        this.dienTich = dienTich;
        this.linkAnh = linkAnh;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTenNha() { return tenNha; }
    public void setTenNha(String tenNha) { this.tenNha = tenNha; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public double getGiaThue() { return giaThue; }
    public void setGiaThue(double giaThue) { this.giaThue = giaThue; }

    public double getDienTich() { return dienTich; }
    public void setDienTich(double dienTich) { this.dienTich = dienTich; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getLinkAnh() { return linkAnh; }
    public void setLinkAnh(String linkAnh) { this.linkAnh = linkAnh; }

    public Object getName() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public Object getLocation() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public Object getPrice() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public Object getStatus() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
