package com.quanlykhov.ui;

import com.quanlykhov.common.constants.AppConstants;
import com.quanlykhov.ui.session.PhienDangNhap;
import com.quanlykhov.ui.component.RoundedButton;
import com.quanlykhov.ui.component.SidebarButton;
import com.quanlykhov.ui.component.ThongBao;
import com.quanlykhov.ui.component.UiTheme;
import com.quanlykhov.admin.NhanVienPanel;
import com.quanlykhov.admin.TaiKhoanPanel;
import com.quanlykhov.admin.TongQuanPanel;
import com.quanlykhov.admin.VaiTroPanel;
import com.quanlykhov.quanlykho.NhaCungCapPanel;
import com.quanlykhov.quanlykho.NhanVienKhoPanel;
import com.quanlykhov.quanlykho.SanPhamPanel;
import com.quanlykhov.quanlykho.ThongKeNhapKhoPanel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Cua so chinh phan luong giao dien theo vai tro:
 * VT02 -> Nhan vien kho | VT03 -> Quan ly kho | VT01 -> Quan tri (Admin).
 */
public class MainFrame extends JFrame {

    private static final String[][] MENU_ADMIN = {
        {"tongquan", "▦", "Tổng quan"},
        {"taikhoan", "◉", "Quản lý tài khoản"},
        {"nhanvien", "❖", "Quản lý nhân viên"},
        {"vaitro", "✦", "Vai trò & Phân quyền"}
    };

    private static final String[][] MENU_NHAN_VIEN_KHO = {
        {"nv_hanghoa", "▦", "Quản lý hàng hoá"},
        {"nv_nhapxuat", "❖", "Quản lý nhập xuất kho"}
    };

    private static final String[][] MENU_QUAN_LY_KHO = {
        {"sanpham", "▦", "Quản lý sản phẩm"},
        {"nhacungcap", "❖", "Quản lý nhà cung cấp"},
        {"thongkenhap", "✦", "Thống kê & In phiếu nhập"}
    };

    private final String loaiGiaoDien; // "NV_KHO", "QL_KHO", "ADMIN"
    private final String[][] menuHienTai;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel vungNoiDung = new JPanel(cardLayout);
    private final JLabel lblTieuDe = new JLabel();
    private final JLabel lblMoTa = new JLabel();
    private final Map<String, SidebarButton> nutMenu = new LinkedHashMap<>();
    private NhanVienKhoPanel panelNhanVienKho;

    public MainFrame() {
        PhienDangNhap phien = PhienDangNhap.getInstance();
        String tenVT = phien.getTenVaiTro() == null ? "" : phien.getTenVaiTro().trim();

        String maXacDinh = xacDinhMaVaiTro("", tenVT);
        if ("VT02".equals(maXacDinh)) {
            this.loaiGiaoDien = "NV_KHO";
            this.menuHienTai = MENU_NHAN_VIEN_KHO;
        } else if ("VT03".equals(maXacDinh)) {
            this.loaiGiaoDien = "QL_KHO";
            this.menuHienTai = MENU_QUAN_LY_KHO;
        } else {
            this.loaiGiaoDien = "ADMIN";
            this.menuHienTai = MENU_ADMIN;
        }

        String tieuDePhu = "NV_KHO".equals(loaiGiaoDien)
                ? " - Phân hệ Nhân viên kho"
                : ("QL_KHO".equals(loaiGiaoDien) ? " - Phân hệ Quản lý kho" : " - " + AppConstants.APP_SUBTITLE);

        setTitle(AppConstants.APP_TITLE + tieuDePhu);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BG);
        root.add(taoThanhDieuHuong(), BorderLayout.WEST);
        root.add(taoVungChinh(), BorderLayout.CENTER);
        setContentPane(root);

        chonMenu(menuHienTai[0][0]);
    }

    private static String xacDinhMaVaiTro(String maVT, String tenVaiTro) {
        if ("VT02".equalsIgnoreCase(maVT) || "VT03".equalsIgnoreCase(maVT) || "VT01".equalsIgnoreCase(maVT)) {
            return maVT.toUpperCase(Locale.ROOT);
        }
        if (tenVaiTro != null) {
            String ten = tenVaiTro.toLowerCase(Locale.ROOT);
            if (ten.contains("nhân viên kho") || ten.contains("nhan vien kho")) {
                return "VT02";
            }
            if (ten.contains("quản lý kho") || ten.contains("quan ly kho")) {
                return "VT03";
            }
        }
        return "VT01";
    }

    // ------------------------------------------------------------------
    // Thanh dieu huong ben trai
    // ------------------------------------------------------------------

    private JPanel taoThanhDieuHuong() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UiTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(245, 0));

        sidebar.add(taoDauTrang());
        sidebar.add(Box.createVerticalStrut(8));

        for (String[] item : menuHienTai) {
            SidebarButton nut = new SidebarButton(item[1], item[2]);
            nut.addActionListener(e -> chonMenu(item[0]));
            nutMenu.put(item[0], nut);
            sidebar.add(nut);
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(taoChanTrang());
        return sidebar;
    }

    private JPanel taoDauTrang() {
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(22, 20, 18, 20));
        top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel dong = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        dong.setOpaque(false);
        JLabel logo = new JLabel("VPP");
        logo.setFont(UiTheme.font(java.awt.Font.BOLD, 16));
        logo.setForeground(Color.WHITE);
        logo.setOpaque(true);
        logo.setBackground(UiTheme.PRIMARY);
        logo.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        dong.add(logo);

        JLabel ten = new JLabel("Quản lý kho");
        ten.setFont(UiTheme.font(java.awt.Font.BOLD, 17));
        ten.setForeground(Color.WHITE);
        dong.add(ten);
        top.add(dong);

        top.add(Box.createVerticalStrut(8));
        String tenPhanHe = "NV_KHO".equals(loaiGiaoDien)
                ? "PHÂN HỆ NHÂN VIÊN KHO"
                : ("QL_KHO".equals(loaiGiaoDien) ? "PHÂN HỆ QUẢN LÝ KHO" : "PHÂN HỆ QUẢN TRỊ");
        JLabel phan = new JLabel(tenPhanHe);
        phan.setFont(UiTheme.font(java.awt.Font.BOLD, 11));
        phan.setForeground(new Color(0x8F, 0xA6, 0xBF));
        top.add(phan);
        return top;
    }

    private JPanel taoChanTrang() {
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(BorderFactory.createEmptyBorder(12, 16, 18, 16));
        bottom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        PhienDangNhap phien = PhienDangNhap.getInstance();
        String tenDN = phien.getTenDangNhap().isEmpty() ? "U" : phien.getTenDangNhap();

        JPanel user = new JPanel(new BorderLayout(8, 0));
        user.setOpaque(false);
        JLabel avatar = new JLabel(tenDN.substring(0, 1).toUpperCase());
        avatar.setFont(UiTheme.font(java.awt.Font.BOLD, 16));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(true);
        avatar.setBackground(UiTheme.PRIMARY);
        avatar.setHorizontalAlignment(JLabel.CENTER);
        avatar.setPreferredSize(new Dimension(38, 38));
        avatar.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel tenNguoiDung = new JLabel(phien.getHoTen().isEmpty() ? tenDN : phien.getHoTen());
        tenNguoiDung.setFont(UiTheme.font(java.awt.Font.BOLD, 13));
        tenNguoiDung.setForeground(Color.WHITE);
        tenNguoiDung.setAlignmentX(Component.LEFT_ALIGNMENT);

        String tenVTMacDinh = "NV_KHO".equals(loaiGiaoDien)
                ? "Nhân viên kho"
                : ("QL_KHO".equals(loaiGiaoDien) ? "Quản lý kho" : phien.getTenVaiTro());
        JLabel vaiTro = new JLabel(tenVTMacDinh);
        vaiTro.setFont(UiTheme.FONT_SMALL);
        vaiTro.setForeground(new Color(0x9F, 0xB8, 0xD2));
        vaiTro.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(tenNguoiDung);
        info.add(Box.createVerticalStrut(2));
        info.add(vaiTro);

        user.add(avatar, BorderLayout.WEST);
        user.add(info, BorderLayout.CENTER);
        bottom.add(user);
        bottom.add(Box.createVerticalStrut(12));

        RoundedButton btnDangXuat = new RoundedButton("Đăng xuất", RoundedButton.Kieu.NGUY_HIEM);
        btnDangXuat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnDangXuat.addActionListener(e -> xuLyDangXuat());
        bottom.add(btnDangXuat);
        return bottom;
    }

    // ------------------------------------------------------------------
    // Vung noi dung
    // ------------------------------------------------------------------

    private JPanel taoVungChinh() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UiTheme.BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                BorderFactory.createEmptyBorder(14, 26, 14, 26)));

        JPanel tieuDe = new JPanel();
        tieuDe.setOpaque(false);
        tieuDe.setLayout(new BoxLayout(tieuDe, BoxLayout.Y_AXIS));
        lblTieuDe.setFont(UiTheme.FONT_TITLE);
        lblTieuDe.setForeground(UiTheme.TEXT);
        lblTieuDe.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblMoTa.setFont(UiTheme.FONT_SUBTITLE);
        lblMoTa.setForeground(UiTheme.TEXT_MUTED);
        lblMoTa.setAlignmentX(Component.LEFT_ALIGNMENT);
        tieuDe.add(lblTieuDe);
        tieuDe.add(Box.createVerticalStrut(3));
        tieuDe.add(lblMoTa);
        header.add(tieuDe, BorderLayout.WEST);

        String tenDN = PhienDangNhap.getInstance().getTenDangNhap();
        JLabel phien = new JLabel("Xin chào, " + (tenDN == null || tenDN.isEmpty() ? "người dùng" : tenDN));
        phien.setFont(UiTheme.FONT_BOLD);
        phien.setForeground(UiTheme.PRIMARY);
        header.add(phien, BorderLayout.EAST);

        vungNoiDung.setBackground(UiTheme.BG);
        try {
            if ("NV_KHO".equals(loaiGiaoDien)) {
                panelNhanVienKho = new NhanVienKhoPanel();
                vungNoiDung.add(panelNhanVienKho, "nv_hanghoa");
                vungNoiDung.add(panelNhanVienKho, "nv_nhapxuat");
            } else if ("QL_KHO".equals(loaiGiaoDien)) {
                vungNoiDung.add(new SanPhamPanel(), "sanpham");
                vungNoiDung.add(new NhaCungCapPanel(), "nhacungcap");
                vungNoiDung.add(new ThongKeNhapKhoPanel(), "thongkenhap");
            } else {
                vungNoiDung.add(new TongQuanPanel(), "tongquan");
                vungNoiDung.add(new TaiKhoanPanel(), "taikhoan");
                vungNoiDung.add(new NhanVienPanel(), "nhanvien");
                vungNoiDung.add(new VaiTroPanel(), "vaitro");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        main.add(header, BorderLayout.NORTH);
        main.add(vungNoiDung, BorderLayout.CENTER);
        return main;
    }

    private void chonMenu(String key) {
        if ("NV_KHO".equals(loaiGiaoDien) && panelNhanVienKho != null) {
            panelNhanVienKho.kichHoatCheDo(key);
        }
        cardLayout.show(vungNoiDung, key);

        for (Map.Entry<String, SidebarButton> e : nutMenu.entrySet()) {
            e.getValue().setActive(e.getKey().equals(key));
        }
        for (String[] item : menuHienTai) {
            if (item[0].equals(key)) {
                lblTieuDe.setText(item[2]);
                lblMoTa.setText(moTaTrang(key));
            }
        }
    }

    private String moTaTrang(String key) {
        switch (key) {
            case "nv_hanghoa":
                return "Xem danh sách hàng hoá, số lượng tồn, tìm kiếm, lọc theo tên SP / giá bán và lập phiếu nhập / xuất.";
            case "nv_nhapxuat":
                return "Quản lý danh sách phiếu nhập / xuất kho (thêm, sửa, xoá phiếu và tự động cập nhật tồn kho).";
            case "nv_kho_danhsach":
                return "Xem danh sách hàng hoá, đơn vị tính, giá bán và số lượng tồn kho hiện tại.";
            case "nv_kho_loc":
                return "Tìm kiếm dữ liệu hàng hoá và lọc theo tên sản phẩm, khoảng giá bán.";
            case "nv_kho_phieu":
                return "Lập phiếu nhập kho (tăng số lượng tồn) và phiếu xuất kho (giảm số lượng tồn).";
            case "sanpham":
                return "Thêm, sửa, xoá, khôi phục, tìm kiếm và sắp xếp sản phẩm.";
            case "nhacungcap":
                return "Thêm, sửa, xoá, khôi phục, tìm kiếm và sắp xếp nhà cung cấp.";
            case "thongkenhap":
                return "Xem, thống kê lịch sử nhập kho theo tháng/năm và in lưu trữ phiếu nhập HTML.";
            case "taikhoan":
                return "Thêm, sửa, xoá tài khoản và gán vai trò (phân quyền) cho người dùng.";
            case "nhanvien":
                return "Quản lý hồ sơ nhân viên trong hệ thống.";
            case "vaitro":
                return "Quản lý vai trò và thiết lập quyền truy cập theo từng nhóm chức năng.";
            case "tongquan":
            default:
                return "Tổng quan tình hình tài khoản và nhân sự của hệ thống.";
        }
    }

    private void xuLyDangXuat() {
        if (!ThongBao.xacNhan(this, "Bạn có chắc chắn muốn đăng xuất khỏi hệ thống?")) {
            return;
        }
        PhienDangNhap.getInstance().dangXuat();
        new DangNhapFrame().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            cauHinhGiaoDien();
            new DangNhapFrame().setVisible(true);
        });
    }

    private static void cauHinhGiaoDien() {
        try {
            javax.swing.UIManager.setLookAndFeel(
                    javax.swing.UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        javax.swing.UIManager.put("OptionPane.messageFont", UiTheme.FONT_BODY);
        javax.swing.UIManager.put("OptionPane.buttonFont", UiTheme.FONT_BUTTON);
        javax.swing.UIManager.put("Table.font", UiTheme.FONT_BODY);
        javax.swing.UIManager.put("Label.font", UiTheme.FONT_BODY);
        javax.swing.UIManager.put("Button.font", UiTheme.FONT_BUTTON);
        javax.swing.UIManager.put("ComboBox.font", UiTheme.FONT_BODY);
        javax.swing.UIManager.put("TextField.font", UiTheme.FONT_BODY);
        javax.swing.UIManager.put("PasswordField.font", UiTheme.FONT_BODY);
        javax.swing.UIManager.put("TitledBorder.font", UiTheme.FONT_BOLD);
    }
}