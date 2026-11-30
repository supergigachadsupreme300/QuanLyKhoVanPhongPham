package com.quanlykhov.quanlykho;

import com.quanlykhov.common.util.ApiClient;
import com.quanlykhov.common.util.ApiClient.KetQuaHttp;
import com.quanlykhov.ui.component.BangModel;
import com.quanlykhov.ui.component.PanelUtil;
import com.quanlykhov.ui.component.RoundedButton;
import com.quanlykhov.ui.component.ThongBao;
import com.quanlykhov.ui.component.UiTheme;
import com.quanlykhov.ui.session.PhienDangNhap;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Giao dien Nhan vien kho (VT02):
 * 1) Quan ly hang hoa ("nv_hanghoa"): xem ton kho, tim kiem, loc theo ten SP & gia ban, lap phieu nhap/xuat cap nhat ton ngay.
 * 2) Quan ly nhap xuat kho ("nv_nhapxuat"): quan ly hoa don/phieu nhap xuat (mui ten len/xuong, bo loc, them/sua/xoa & dong bo CSDL).
 */
public class NhanVienKhoPanel extends JPanel {

    private static final DateTimeFormatter FMT_NGAY = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // --- Phan 1: Quan ly hang hoa ---
    private final JTextField txtTimKiem = PanelUtil.oTimKiem(165);
    private final JComboBox<String> cbTenSP = new JComboBox<>();
    private final JTextField txtGiaTu = PanelUtil.oTimKiem(95);
    private final JTextField txtGiaDen = PanelUtil.oTimKiem(95);
    private final JComboBox<String> cbSapXep = new JComboBox<>();

    private final BangModel modelHangHoa = new BangModel(
            new String[]{"Mã SP", "Tên sản phẩm", "ĐVT", "Số lượng tồn", "Tối thiểu", "Giá bán", "Nhà CC", "Kệ"}, 0);
    private final JTable bangHangHoa = new JTable(modelHangHoa);
    private final JLabel lblThongKeHangHoa = new JLabel();

    private List<Map<String, Object>> dsTatCaSanPham = new ArrayList<>();
    private List<Map<String, Object>> dsSanPhamHienTai = new ArrayList<>();

    // --- Phan 2: Quan ly nhap xuat kho (Hoa don / Phieu) ---
    private final JTextField txtTimPhieu = PanelUtil.oTimKiem(195);
    private final JComboBox<String> cbSanPhamPhieu = new JComboBox<>();
    private final JComboBox<String> cbLoaiPhieu = new JComboBox<>();
    private final BangModel modelPhieu = new BangModel(
            new String[]{"Mã phiếu", "Trạng thái / Loại", "Ngày lập", "Mã SP", "Tên sản phẩm", "SL chứng từ", "SL thực tế", "Đơn giá", "Thành tiền", "Ghi chú"}, 0);
    private final JTable bangPhieu = new JTable(modelPhieu);
    private final JLabel lblThongKePhieu = new JLabel();

    private final List<Map<String, Object>> dsTatCaPhieu = new ArrayList<>();
    private List<Map<String, Object>> dsPhieuHienTai = new ArrayList<>();
    private int boDemMaPhieu = 1;
    private static final Map<String, Integer> TON_KHO_LUU = new LinkedHashMap<>();
    private static final List<Map<String, Object>> DS_PHIEU_CHUNG = new ArrayList<>();

    private final JPanel panelHangHoa = new JPanel(new BorderLayout(0, 12));
    private final JPanel panelNhapXuat = new JPanel(new BorderLayout(0, 12));

    public NhanVienKhoPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));

        khoiTaoGiaoDienHangHoa();
        khoiTaoGiaoDienNhapXuat();
        taiDuLieuSanPham();
        taiDuLieuPhieu();
        kichHoatCheDo("nv_hanghoa");
    }

    public void kichHoatCheDo(String mode) {
        removeAll();
        if ("nv_nhapxuat".equals(mode)) {
            taiDuLieuSanPham();
            taiDuLieuPhieu();
            add(panelNhapXuat, BorderLayout.CENTER);
        } else {
            taiDuLieuSanPham();
            add(panelHangHoa, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    // =========================================================================
    // PHAN 1: QUAN LY HANG HOA
    // =========================================================================

    private void khoiTaoGiaoDienHangHoa() {
        cbTenSP.addItem("Tất cả tên sản phẩm");
        cbTenSP.setFont(UiTheme.FONT_BODY);
        cbTenSP.setBackground(Color.WHITE);
        cbTenSP.setPreferredSize(new Dimension(175, 38));

        cbSapXep.addItem("Mã SP (tăng dần)");
        cbSapXep.addItem("Tên SP (A-Z)");
        cbSapXep.addItem("Giá bán (thấp -> cao)");
        cbSapXep.addItem("Giá bán (cao -> thấp)");
        cbSapXep.addItem("Số lượng tồn (tăng dần)");
        cbSapXep.addItem("Số lượng tồn (giảm dần)");
        cbSapXep.addItem("Nhà cung cấp (A-Z)");
        cbSapXep.setFont(UiTheme.FONT_BODY);
        cbSapXep.setBackground(Color.WHITE);
        cbSapXep.setPreferredSize(new Dimension(180, 38));

        bangHangHoa.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel thanhLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        thanhLoc.setOpaque(false);
        thanhLoc.add(new JLabel("Tìm kiếm:"));
        thanhLoc.add(txtTimKiem);
        thanhLoc.add(new JLabel("Tên SP:"));
        thanhLoc.add(cbTenSP);
        thanhLoc.add(new JLabel("Giá từ:"));
        thanhLoc.add(txtGiaTu);
        thanhLoc.add(new JLabel("đến:"));
        thanhLoc.add(txtGiaDen);
        thanhLoc.add(new JLabel("Sắp xếp:"));
        thanhLoc.add(cbSapXep);

        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { apDungLocSanPham(); }
            public void removeUpdate(DocumentEvent e) { apDungLocSanPham(); }
            public void changedUpdate(DocumentEvent e) { apDungLocSanPham(); }
        };
        txtTimKiem.getDocument().addDocumentListener(dl);
        cbTenSP.addActionListener(e -> apDungLocSanPham());
        txtGiaTu.getDocument().addDocumentListener(dl);
        txtGiaDen.getDocument().addDocumentListener(dl);
        cbSapXep.addActionListener(e -> apDungLocSanPham());

        JPanel thanhNut = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        thanhNut.setOpaque(false);
        RoundedButton btnNhap = new RoundedButton("↑ Nhập kho", RoundedButton.Kieu.CHINH);
        RoundedButton btnXuat = new RoundedButton("↓ Xuất kho", RoundedButton.Kieu.NGUY_HIEM);
        RoundedButton btnXoaLoc = new RoundedButton("Xoá lọc", RoundedButton.Kieu.PHU);

        btnNhap.addActionListener(e -> moFormTaoPhieu("NHAP", sanPhamDangChon()));
        btnXuat.addActionListener(e -> moFormTaoPhieu("XUAT", sanPhamDangChon()));
        btnXoaLoc.addActionListener(e -> {
            txtTimKiem.setText("");
            cbTenSP.setSelectedIndex(0);
            txtGiaTu.setText("");
            txtGiaDen.setText("");
            cbSapXep.setSelectedIndex(0);
            apDungLocSanPham();
        });

        thanhNut.add(btnNhap);
        thanhNut.add(btnXuat);
        thanhNut.add(btnXoaLoc);

        JPanel thanhTren = new JPanel(new BorderLayout(0, 12));
        thanhTren.setOpaque(false);
        thanhTren.add(thanhLoc, BorderLayout.NORTH);
        thanhTren.add(thanhNut, BorderLayout.SOUTH);

        JPanel chanTrang = new JPanel(new BorderLayout());
        chanTrang.setOpaque(false);
        lblThongKeHangHoa.setFont(UiTheme.FONT_SMALL);
        lblThongKeHangHoa.setForeground(UiTheme.TEXT_MUTED);
        chanTrang.add(lblThongKeHangHoa, BorderLayout.WEST);

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UiTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        card.add(thanhTren, BorderLayout.NORTH);
        card.add(PanelUtil.bocBang(bangHangHoa), BorderLayout.CENTER);
        card.add(chanTrang, BorderLayout.SOUTH);

        panelHangHoa.add(card, BorderLayout.CENTER);
    }

    private void capNhatComboSanPham() {
        String tenDangChon = cbTenSP.getSelectedIndex() > 0 ? String.valueOf(cbTenSP.getSelectedItem()) : "";
        Set<String> tapTen = new TreeSet<>();
        for (Map<String, Object> sp : dsTatCaSanPham) {
            String ten = ApiClient.str(sp, "tenSP").trim();
            if (!ten.isEmpty()) tapTen.add(ten);
        }
        ActionListener[] als = cbTenSP.getActionListeners();
        for (ActionListener al : als) cbTenSP.removeActionListener(al);
        cbTenSP.removeAllItems();
        cbTenSP.addItem("Tất cả tên sản phẩm");
        for (String ten : tapTen) cbTenSP.addItem(ten);
        if (!tenDangChon.isEmpty()) cbTenSP.setSelectedItem(tenDangChon);
        for (ActionListener al : als) cbTenSP.addActionListener(al);

        String phieuDangChon = cbSanPhamPhieu.getSelectedIndex() > 0 ? String.valueOf(cbSanPhamPhieu.getSelectedItem()) : "";
        ActionListener[] alsPhieu = cbSanPhamPhieu.getActionListeners();
        for (ActionListener al : alsPhieu) cbSanPhamPhieu.removeActionListener(al);
        cbSanPhamPhieu.removeAllItems();
        cbSanPhamPhieu.addItem("Tất cả sản phẩm");
        for (String ten : tapTen) cbSanPhamPhieu.addItem(ten);
        if (!phieuDangChon.isEmpty()) cbSanPhamPhieu.setSelectedItem(phieuDangChon);
        for (ActionListener al : alsPhieu) cbSanPhamPhieu.addActionListener(al);
    }

    private void taiDuLieuSanPham() {
        try {
            KetQuaHttp res = ApiClient.get("/san-pham");
            if (res != null && res.thanhCong() && res.body != null) {
                List<Object> dsApi = ApiClient.parseArray(res.body);
                if (dsApi != null) {
                    dsTatCaSanPham = new ArrayList<>();
                    for (Object item : dsApi) {
                        if (item instanceof Map) {
                            Map<?, ?> raw = (Map<?, ?>) item;
                            Map<String, Object> sp = new LinkedHashMap<>();
                            for (Map.Entry<?, ?> entry : raw.entrySet()) {
                                if (entry.getKey() instanceof String) {
                                    sp.put((String) entry.getKey(), entry.getValue());
                                }
                            }
                            dsTatCaSanPham.add(sp);
                        }
                    }
                }
            }
            for (Map<String, Object> sp : dsTatCaSanPham) {
                String ma = ApiClient.str(sp, "maSP").trim().toUpperCase(Locale.ROOT);
                if (TON_KHO_LUU.containsKey(ma)) {
                    sp.put("slTonKho", TON_KHO_LUU.get(ma));
                }
            }
            capNhatComboSanPham();
            apDungLocSanPham();
        } catch (Exception ex) {
            capNhatComboSanPham();
            apDungLocSanPham();
            lblThongKeHangHoa.setText("Đang hiển thị dữ liệu hiện tại (kiểm tra kết nối Backend 8080).");
        }
    }

    private void apDungLocSanPham() {
        String tuKhoa = txtTimKiem.getText().trim().toLowerCase(Locale.ROOT);
        String locTen = cbTenSP.getSelectedIndex() > 0 ? String.valueOf(cbTenSP.getSelectedItem()) : "";
        BigDecimal giaTu = parseSoTien(txtGiaTu.getText().trim());
        BigDecimal giaDen = parseSoTien(txtGiaDen.getText().trim());

        List<Map<String, Object>> ketQua = new ArrayList<>();
        for (Map<String, Object> sp : dsTatCaSanPham) {
            String ma = ApiClient.str(sp, "maSP").toLowerCase(Locale.ROOT);
            String tenGoc = ApiClient.str(sp, "tenSP");
            String ten = tenGoc.toLowerCase(Locale.ROOT);
            String ncc = ApiClient.str(sp, "maNCC").toLowerCase(Locale.ROOT);
            String ke = ApiClient.str(sp, "maKe").toLowerCase(Locale.ROOT);
            BigDecimal gia = ApiClient.dec(sp, "giaBan");

            if (!tuKhoa.isEmpty()
                    && !ma.contains(tuKhoa)
                    && !ten.contains(tuKhoa)
                    && !ncc.contains(tuKhoa)
                    && !ke.contains(tuKhoa)) {
                continue;
            }
            if (!locTen.isEmpty() && !tenGoc.equals(locTen)) continue;
            if (giaTu != null && gia.compareTo(giaTu) < 0) continue;
            if (giaDen != null && gia.compareTo(giaDen) > 0) continue;
            ketQua.add(sp);
        }

        ketQua.sort((a, b) -> {
            switch (cbSapXep.getSelectedIndex()) {
                case 1: return ApiClient.str(a, "tenSP").compareToIgnoreCase(ApiClient.str(b, "tenSP"));
                case 2: return ApiClient.dec(a, "giaBan").compareTo(ApiClient.dec(b, "giaBan"));
                case 3: return ApiClient.dec(b, "giaBan").compareTo(ApiClient.dec(a, "giaBan"));
                case 4: return Integer.compare(ApiClient.num(a, "slTonKho"), ApiClient.num(b, "slTonKho"));
                case 5: return Integer.compare(ApiClient.num(b, "slTonKho"), ApiClient.num(a, "slTonKho"));
                case 6: return ApiClient.str(a, "maNCC").compareToIgnoreCase(ApiClient.str(b, "maNCC"));
                default: return ApiClient.str(a, "maSP").compareToIgnoreCase(ApiClient.str(b, "maSP"));
            }
        });

        dsSanPhamHienTai = ketQua;
        modelHangHoa.xoaHet();
        int tongTon = 0;
        for (Map<String, Object> sp : ketQua) {
            int ton = ApiClient.num(sp, "slTonKho");
            tongTon += ton;
            modelHangHoa.addRow(new Object[]{
                ApiClient.str(sp, "maSP"),
                ApiClient.str(sp, "tenSP"),
                ApiClient.str(sp, "donViTinh"),
                ton,
                ApiClient.num(sp, "slToiThieu"),
                dinhDangTien(ApiClient.dec(sp, "giaBan")),
                ApiClient.str(sp, "maNCC"),
                ApiClient.str(sp, "maKe")
            });
        }
        lblThongKeHangHoa.setText("Hiển thị " + ketQua.size() + " mặt hàng | Tổng số lượng tồn: " + tongTon);
    }

    private Map<String, Object> sanPhamDangChon() {
        int row = bangHangHoa.getSelectedRow();
        if (row < 0 || row >= dsSanPhamHienTai.size()) return null;
        return dsSanPhamHienTai.get(row);
    }

    private Map<String, Object> timSanPhamTheoMa(String maSP) {
        if (maSP == null) return null;
        for (Map<String, Object> sp : dsTatCaSanPham) {
            if (maSP.equalsIgnoreCase(ApiClient.str(sp, "maSP"))) {
                return sp;
            }
        }
        return null;
    }

    private boolean dieuChinhTonKhoNgay(String maSP, int deltaTon) {
        Map<String, Object> sp = timSanPhamTheoMa(maSP);
        if (sp == null) return false;

        int tonCu = ApiClient.num(sp, "slTonKho");
        int tonMoi = tonCu + deltaTon;
        if (tonMoi < 0) {
            ThongBao.loi(this, "Số lượng tồn kho của " + maSP + " không đủ (hiện có: " + tonCu + ").");
            return false;
        }

        String maChuan = maSP.trim().toUpperCase(Locale.ROOT);
        TON_KHO_LUU.put(maChuan, tonMoi);
        sp.put("slTonKho", tonMoi);
        apDungLocSanPham();

        try {
            Map<String, Object> bodySP = new LinkedHashMap<>();
            bodySP.put("tenSP", ApiClient.str(sp, "tenSP"));
            bodySP.put("donViTinh", ApiClient.str(sp, "donViTinh"));
            bodySP.put("giaBan", ApiClient.dec(sp, "giaBan"));
            bodySP.put("slToiThieu", ApiClient.num(sp, "slToiThieu"));
            bodySP.put("slTonKho", tonMoi);
            bodySP.put("maDM", ApiClient.str(sp, "maDM"));
            bodySP.put("maNCC", ApiClient.str(sp, "maNCC"));
            bodySP.put("maKe", ApiClient.str(sp, "maKe"));
            KetQuaHttp resPut = ApiClient.put("/san-pham/" + ApiClient.encode(maSP), ApiClient.toJson(bodySP));
            if (resPut == null || !resPut.thanhCong()) {
                ApiClient.put("/san-pham/" + ApiClient.encode(maSP) + "/ton-kho?soLuong=" + tonMoi, "");
            }
        } catch (Exception ignored) {
        }
        return true;
    }

    // =========================================================================
    // PHAN 2: QUAN LY NHAP XUAT KHO (HOA DON / PHIEU)
    // =========================================================================

    private void khoiTaoGiaoDienNhapXuat() {
        cbLoaiPhieu.addItem("Tất cả trạng thái / loại");
        cbLoaiPhieu.addItem("↑ Nhập kho");
        cbLoaiPhieu.addItem("↓ Xuất kho");
        cbLoaiPhieu.setFont(UiTheme.FONT_BODY);
        cbLoaiPhieu.setBackground(Color.WHITE);
        cbLoaiPhieu.setPreferredSize(new Dimension(180, 38));

        cbSanPhamPhieu.addItem("Tất cả sản phẩm");
        cbSanPhamPhieu.setFont(UiTheme.FONT_BODY);
        cbSanPhamPhieu.setBackground(Color.WHITE);
        cbSanPhamPhieu.setPreferredSize(new Dimension(185, 38));

        bangPhieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel thanhLocPhieu = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        thanhLocPhieu.setOpaque(false);
        thanhLocPhieu.add(new JLabel("Loại phiếu:"));
        thanhLocPhieu.add(cbLoaiPhieu);
        thanhLocPhieu.add(new JLabel("Sản phẩm:"));
        thanhLocPhieu.add(cbSanPhamPhieu);
        thanhLocPhieu.add(new JLabel("Tìm mã / ghi chú:"));
        thanhLocPhieu.add(txtTimPhieu);
        RoundedButton btnXoaLocPhieu = new RoundedButton("Xoá lọc", RoundedButton.Kieu.PHU);
        btnXoaLocPhieu.addActionListener(e -> {
            cbLoaiPhieu.setSelectedIndex(0);
            cbSanPhamPhieu.setSelectedIndex(0);
            txtTimPhieu.setText("");
            apDungLocPhieu();
        });
        thanhLocPhieu.add(btnXoaLocPhieu);

        DocumentListener dlPhieu = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { apDungLocPhieu(); }
            public void removeUpdate(DocumentEvent e) { apDungLocPhieu(); }
            public void changedUpdate(DocumentEvent e) { apDungLocPhieu(); }
        };
        txtTimPhieu.getDocument().addDocumentListener(dlPhieu);
        cbSanPhamPhieu.addActionListener(e -> apDungLocPhieu());
        cbLoaiPhieu.addActionListener(e -> apDungLocPhieu());

        JPanel thanhNutPhieu = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        thanhNutPhieu.setOpaque(false);
        RoundedButton btnThemNhap = new RoundedButton("+ ↑ Thêm hoá đơn Nhập", RoundedButton.Kieu.CHINH);
        RoundedButton btnThemXuat = new RoundedButton("+ ↓ Thêm hoá đơn Xuất", RoundedButton.Kieu.CANH_BAO);
        RoundedButton btnSuaPhieu = new RoundedButton("Sửa hoá đơn", RoundedButton.Kieu.PHU);
        RoundedButton btnXoaPhieu = new RoundedButton("Xoá hoá đơn", RoundedButton.Kieu.NGUY_HIEM);

        btnThemNhap.addActionListener(e -> moFormTaoPhieu("NHAP", null));
        btnThemXuat.addActionListener(e -> moFormTaoPhieu("XUAT", null));
        btnSuaPhieu.addActionListener(e -> xuLySuaPhieu());
        btnXoaPhieu.addActionListener(e -> xuLyXoaPhieu());

        thanhNutPhieu.add(btnThemNhap);
        thanhNutPhieu.add(btnThemXuat);
        thanhNutPhieu.add(btnSuaPhieu);
        thanhNutPhieu.add(btnXoaPhieu);

        JPanel thanhTrenPhieu = new JPanel(new BorderLayout(0, 12));
        thanhTrenPhieu.setOpaque(false);
        thanhTrenPhieu.add(thanhLocPhieu, BorderLayout.NORTH);
        thanhTrenPhieu.add(thanhNutPhieu, BorderLayout.SOUTH);

        JPanel chanTrangPhieu = new JPanel(new BorderLayout());
        chanTrangPhieu.setOpaque(false);
        lblThongKePhieu.setFont(UiTheme.FONT_SMALL);
        lblThongKePhieu.setForeground(UiTheme.TEXT_MUTED);
        chanTrangPhieu.add(lblThongKePhieu, BorderLayout.WEST);

        JPanel cardPhieu = new JPanel(new BorderLayout(0, 12));
        cardPhieu.setBackground(UiTheme.CARD);
        cardPhieu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        cardPhieu.add(thanhTrenPhieu, BorderLayout.NORTH);
        cardPhieu.add(PanelUtil.bocBang(bangPhieu), BorderLayout.CENTER);
        cardPhieu.add(chanTrangPhieu, BorderLayout.SOUTH);

        panelNhapXuat.add(cardPhieu, BorderLayout.CENTER);
    }

    private void taiDuLieuPhieu() {
        dsTatCaPhieu.clear();
        for (Map<String, Object> p : DS_PHIEU_CHUNG) {
            if (thuocNhanVienHienTai(p)) {
                dsTatCaPhieu.add(p);
            }
        }
        try {
            KetQuaHttp resLS = ApiClient.get("/phieu-nhap/lich-su");
            if (resLS != null && resLS.thanhCong() && resLS.body != null) {
                List<?> dsApi = ApiClient.parseArray(resLS.body);
                if (dsApi != null) {
                    for (Object rawItem : dsApi) {
                        if (!(rawItem instanceof Map)) continue;
                        @SuppressWarnings("unchecked")
                        Map<String, Object> item = (Map<String, Object>) rawItem;
                        String maPN = ApiClient.str(item, "maPN");
                        if (!maPN.isEmpty() && !daCoPhieu(maPN) && thuocNhanVienHienTai(item)) {
                            Map<String, Object> phieu = new LinkedHashMap<>();
                            phieu.put("maPhieu", maPN);
                            phieu.put("loaiPhieu", "NHAP");
                            phieu.put("ngayLap", ApiClient.str(item, "ngayNhap").replace("T", " "));
                            phieu.put("maSP", ApiClient.str(item, "maSP"));
                            phieu.put("tenSP", ApiClient.str(item, "tenSP"));
                            phieu.put("donViTinh", ApiClient.str(item, "donViTinh"));
                            phieu.put("slChungTu", ApiClient.num(item, "slTheoChungTu"));
                            phieu.put("slThucTe", Math.max(1, ApiClient.num(item, "slThucNhap")));
                            phieu.put("donGia", ApiClient.dec(item, "giaNhap"));
                            phieu.put("maNCC", ApiClient.str(item, "maNCC"));
                            phieu.put("tenNCC", ApiClient.str(item, "tenNCC"));
                            phieu.put("maNV", ApiClient.str(item, "maNV"));
                            phieu.put("hoTenNV", ApiClient.str(item, "hoTenNV"));
                            phieu.put("nguoiTao", layKhoaTaiKhoanHienTai());
                            phieu.put("ownerKey", layKhoaTaiKhoanHienTai());
                            phieu.put("ghiChu", ApiClient.str(item, "ghiChu"));
                            dsTatCaPhieu.add(phieu);
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
        apDungLocPhieu();
    }

    private boolean daCoPhieu(String maPhieu) {
        for (Map<String, Object> p : dsTatCaPhieu) {
            if (maPhieu.equalsIgnoreCase(ApiClient.str(p, "maPhieu"))) {
                return true;
            }
        }
        return false;
    }

    private boolean daCoPhieuTrongDSChung(String maPhieu) {
        for (Map<String, Object> p : DS_PHIEU_CHUNG) {
            if (maPhieu.equalsIgnoreCase(ApiClient.str(p, "maPhieu"))) {
                return true;
            }
        }
        return false;
    }

    private void apDungLocPhieu() {
        String tuKhoa = txtTimPhieu.getText().trim().toLowerCase(Locale.ROOT);
        String locSP = cbSanPhamPhieu.getSelectedIndex() > 0 ? String.valueOf(cbSanPhamPhieu.getSelectedItem()) : "";
        int idxLoai = cbLoaiPhieu.getSelectedIndex();

        List<Map<String, Object>> ketQua = new ArrayList<>();
        int soNhap = 0;
        int soXuat = 0;
        BigDecimal tongGiaTri = BigDecimal.ZERO;

        for (Map<String, Object> p : dsTatCaPhieu) {
            String loai = ApiClient.str(p, "loaiPhieu");
            if (idxLoai == 1 && !"NHAP".equalsIgnoreCase(loai)) continue;
            if (idxLoai == 2 && !"XUAT".equalsIgnoreCase(loai)) continue;

            String maP = ApiClient.str(p, "maPhieu").toLowerCase(Locale.ROOT);
            String maSP = ApiClient.str(p, "maSP").toLowerCase(Locale.ROOT);
            String tenSPGoc = ApiClient.str(p, "tenSP");
            String tenSP = tenSPGoc.toLowerCase(Locale.ROOT);
            String ghiChu = ApiClient.str(p, "ghiChu").toLowerCase(Locale.ROOT);

            if (!locSP.isEmpty() && !tenSPGoc.equals(locSP)) {
                continue;
            }
            if (!tuKhoa.isEmpty()
                    && !maP.contains(tuKhoa)
                    && !maSP.contains(tuKhoa)
                    && !tenSP.contains(tuKhoa)
                    && !ghiChu.contains(tuKhoa)) {
                continue;
            }

            ketQua.add(p);
            int slThucTe = ApiClient.num(p, "slThucTe");
            BigDecimal donGia = ApiClient.dec(p, "donGia");
            tongGiaTri = tongGiaTri.add(donGia.multiply(BigDecimal.valueOf(slThucTe)));
            if ("NHAP".equalsIgnoreCase(loai)) soNhap++;
            else soXuat++;
        }

        dsPhieuHienTai = ketQua;
        modelPhieu.xoaHet();
        for (Map<String, Object> p : ketQua) {
            int slCT = ApiClient.num(p, "slChungTu");
            int slTT = ApiClient.num(p, "slThucTe");
            BigDecimal donGia = ApiClient.dec(p, "donGia");
            BigDecimal thanhTien = donGia.multiply(BigDecimal.valueOf(slTT));
            String loaiHienThi = "NHAP".equalsIgnoreCase(ApiClient.str(p, "loaiPhieu"))
                    ? "↑ Nhập kho"
                    : "↓ Xuất kho";

            modelPhieu.addRow(new Object[]{
                ApiClient.str(p, "maPhieu"),
                loaiHienThi,
                ApiClient.str(p, "ngayLap"),
                ApiClient.str(p, "maSP"),
                ApiClient.str(p, "tenSP"),
                slCT,
                slTT,
                dinhDangTien(donGia),
                dinhDangTien(thanhTien),
                ApiClient.str(p, "ghiChu")
            });
        }

        lblThongKePhieu.setText("Hiển thị " + ketQua.size() + " hoá đơn (↑ Nhập: " + soNhap + " | ↓ Xuất: " + soXuat + ") | Tổng giá trị: " + dinhDangTien(tongGiaTri));
    }

    private void moFormTaoPhieu(String loaiMacDinh, Map<String, Object> spMacDinh) {
        if (dsTatCaSanPham.isEmpty()) {
            taiDuLieuSanPham();
        }
        if (dsTatCaSanPham.isEmpty()) {
            ThongBao.canhBao(this, "Chưa có dữ liệu sản phẩm để lập hoá đơn.");
            return;
        }

        JComboBox<String> cbLoaiChon = new JComboBox<>(new String[]{"↑ Nhập kho (Tăng tồn)", "↓ Xuất kho (Giảm tồn)"});
        cbLoaiChon.setSelectedIndex("XUAT".equalsIgnoreCase(loaiMacDinh) ? 1 : 0);

        JComboBox<String> cbSanPham = new JComboBox<>();
        for (Map<String, Object> sp : dsTatCaSanPham) {
            cbSanPham.addItem(ApiClient.str(sp, "maSP") + " - " + ApiClient.str(sp, "tenSP") + " (Tồn: " + ApiClient.num(sp, "slTonKho") + ")");
        }
        if (spMacDinh != null) {
            String maChon = ApiClient.str(spMacDinh, "maSP");
            for (int i = 0; i < dsTatCaSanPham.size(); i++) {
                if (maChon.equalsIgnoreCase(ApiClient.str(dsTatCaSanPham.get(i), "maSP"))) {
                    cbSanPham.setSelectedIndex(i);
                    break;
                }
            }
        }

        int idxBanDau = Math.max(0, cbSanPham.getSelectedIndex());
        BigDecimal giaBanDau = ApiClient.dec(dsTatCaSanPham.get(idxBanDau), "giaBan");

        JTextField txtSLThucTe = new JTextField("10");
        JTextField txtSLChungTu = new JTextField("10");
        JTextField txtDonGia = new JTextField(giaBanDau.toPlainString());
        JTextField txtGhiChu = new JTextField(cbLoaiChon.getSelectedIndex() == 0 ? "Hoá đơn nhập hàng vào kho" : "Hoá đơn xuất hàng khỏi kho");

        cbSanPham.addActionListener(e -> {
            int idx = cbSanPham.getSelectedIndex();
            if (idx >= 0 && idx < dsTatCaSanPham.size()) {
                txtDonGia.setText(ApiClient.dec(dsTatCaSanPham.get(idx), "giaBan").toPlainString());
            }
        });

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 6));
        form.add(new JLabel("Loại hoá đơn:"));
        form.add(cbLoaiChon);
        form.add(new JLabel("Sản phẩm:"));
        form.add(cbSanPham);
        form.add(new JLabel("Số lượng thực tế:"));
        form.add(txtSLThucTe);
        form.add(new JLabel("Số lượng chứng từ:"));
        form.add(txtSLChungTu);
        form.add(new JLabel("Đơn giá (VNĐ):"));
        form.add(txtDonGia);
        form.add(new JLabel("Ghi chú:"));
        form.add(txtGhiChu);

        int kq = JOptionPane.showConfirmDialog(
                this,
                form,
                "Lập hoá đơn nhập / xuất kho",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (kq != JOptionPane.OK_OPTION) return;

        boolean laNhap = cbLoaiChon.getSelectedIndex() == 0;
        String loaiThucTe = laNhap ? "NHAP" : "XUAT";

        int slThucTe;
        int slChungTu;
        BigDecimal donGia;
        try {
            slThucTe = Integer.parseInt(txtSLThucTe.getText().trim());
            slChungTu = Integer.parseInt(txtSLChungTu.getText().trim());
            donGia = new BigDecimal(txtDonGia.getText().trim());
        } catch (Exception ex) {
            ThongBao.loi(this, "Số lượng và đơn giá phải là số hợp lệ.");
            return;
        }

        if (slThucTe <= 0) {
            ThongBao.loi(this, "Số lượng phải lớn hơn 0.");
            return;
        }

        Map<String, Object> spChon = dsTatCaSanPham.get(Math.max(0, cbSanPham.getSelectedIndex()));
        String maSP = ApiClient.str(spChon, "maSP");
        String tenSP = ApiClient.str(spChon, "tenSP");
        int tonHienTai = ApiClient.num(spChon, "slTonKho");

        if (!laNhap && slThucTe > tonHienTai) {
            ThongBao.loi(this, "Số lượng xuất (" + slThucTe + ") vượt quá tồn kho (" + tonHienTai + ").");
            return;
        }

        int deltaTon = laNhap ? slThucTe : -slThucTe;
        if (!dieuChinhTonKhoNgay(maSP, deltaTon)) {
            return;
        }

        String maNCCChon = ApiClient.str(spChon, "maNCC").trim();
        String tenNCCChon = traTenNhaCungCap(maNCCChon);

        String nguoiLapGoc = layTenNhanVienHienTai();
        String maNV = layMaNhanVienHienTai(nguoiLapGoc);
        String hoTenNV = chuanHoaTenNhanVien(nguoiLapGoc, maNV);
        String tenNVHienThi = maNV + (hoTenNV.isEmpty() ? "" : " - " + hoTenNV);
        String ownerKey = layKhoaTaiKhoanHienTai();
        String ngayLapHienTai = LocalDateTime.now().format(FMT_NGAY);

        boolean daLuuBackend = false;
        String loiBackend = "";
        try {
            KetQuaHttp resPost;
            if (laNhap) {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("maSP", maSP);
                body.put("maNCC", maNCCChon);
                body.put("tenNCC", tenNCCChon);
                body.put("maNV", maNV);
                body.put("hoTenNV", hoTenNV);
                body.put("tenNV", tenNVHienThi);
                body.put("ownerKey", ownerKey);
                body.put("nguoiTao", ownerKey);
                body.put("ngayNhap", ngayLapHienTai.replace(" ", "T") + ":00");
                body.put("slTheoChungTu", slChungTu);
                body.put("slThucNhap", slThucTe);
                body.put("giaNhap", donGia);
                body.put("ghiChu", txtGhiChu.getText().trim());
                resPost = ApiClient.post("/phieu-nhap", ApiClient.toJson(body));
            } else {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("maSP", maSP);
                body.put("maNV", maNV);
                body.put("hoTenNV", hoTenNV);
                body.put("tenNV", tenNVHienThi);
                body.put("ownerKey", ownerKey);
                body.put("nguoiTao", ownerKey);
                body.put("ngayXuat", ngayLapHienTai.replace(" ", "T") + ":00");
                body.put("slTheoChungTu", slChungTu);
                body.put("slThucXuat", slThucTe);
                body.put("giaXuat", donGia);
                body.put("ghiChu", txtGhiChu.getText().trim());
                resPost = ApiClient.post("/phieu-xuat", ApiClient.toJson(body));
            }
            if (resPost != null && resPost.thanhCong()) {
                daLuuBackend = true;
            } else if (resPost != null) {
                loiBackend = "HTTP " + resPost.status + (resPost.body != null ? (" - " + resPost.body) : "");
            }
        } catch (Exception exApi) {
            loiBackend = exApi.getMessage();
        }

        String prefix = laNhap ? "PN" : "PX";
        String maPhieuMoi;
        do {
            maPhieuMoi = String.format("%s%03d", prefix, boDemMaPhieu++);
        } while (daCoPhieu(maPhieuMoi) || daCoPhieuTrongDSChung(maPhieuMoi));

        Map<String, Object> phieuMoi = new LinkedHashMap<>();
        phieuMoi.put("maPhieu", maPhieuMoi);
        phieuMoi.put("loaiPhieu", loaiThucTe);
        phieuMoi.put("ngayLap", ngayLapHienTai);
        phieuMoi.put("maSP", maSP);
        phieuMoi.put("tenSP", tenSP);
        phieuMoi.put("donViTinh", ApiClient.str(spChon, "donViTinh"));
        phieuMoi.put("slChungTu", slChungTu);
        phieuMoi.put("slThucTe", slThucTe);
        phieuMoi.put("donGia", donGia);
        phieuMoi.put("nguoiTao", ownerKey);
        phieuMoi.put("ownerKey", ownerKey);
        phieuMoi.put("maNV", maNV);
        phieuMoi.put("hoTenNV", hoTenNV);
        phieuMoi.put("tenNV", tenNVHienThi);
        phieuMoi.put("maNCC", maNCCChon);
        phieuMoi.put("tenNCC", tenNCCChon);
        phieuMoi.put("ghiChu", txtGhiChu.getText().trim());

        dsTatCaPhieu.add(0, phieuMoi);
        DS_PHIEU_CHUNG.add(0, phieuMoi);
        apDungLocPhieu();

        int tonMoiSau = ApiClient.num(spChon, "slTonKho");
        ThongBao.thongTin(this, (laNhap ? "Đã tạo ↑ hoá đơn nhập " : "Đã tạo ↓ hoá đơn xuất ") + maPhieuMoi
                + " cho " + maSP + ". Tồn kho hiện tại: " + tonMoiSau);
    }

    private void xuLySuaPhieu() {
        int row = bangPhieu.getSelectedRow();
        if (row < 0 || row >= dsPhieuHienTai.size()) {
            ThongBao.canhBao(this, "Vui lòng chọn một hoá đơn nhập/xuất cần sửa.");
            return;
        }
        Map<String, Object> phieu = dsPhieuHienTai.get(row);
        String maPhieu = ApiClient.str(phieu, "maPhieu");
        String loai = ApiClient.str(phieu, "loaiPhieu");
        String maSP = ApiClient.str(phieu, "maSP");
        int slCu = ApiClient.num(phieu, "slThucTe");

        JTextField txtSLMoi = new JTextField(String.valueOf(slCu));
        JTextField txtDonGiaMoi = new JTextField(ApiClient.dec(phieu, "donGia").toPlainString());
        JTextField txtGhiChuMoi = new JTextField(ApiClient.str(phieu, "ghiChu"));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 6));
        form.add(new JLabel("Mã hoá đơn:"));
        form.add(new JLabel(maPhieu + " (" + ("NHAP".equalsIgnoreCase(loai) ? "↑ Nhập" : "↓ Xuất") + " - " + maSP + ")"));
        form.add(new JLabel("Số lượng thực tế mới:"));
        form.add(txtSLMoi);
        form.add(new JLabel("Đơn giá mới (VNĐ):"));
        form.add(txtDonGiaMoi);
        form.add(new JLabel("Ghi chú:"));
        form.add(txtGhiChuMoi);

        int kq = JOptionPane.showConfirmDialog(this, form, "Sửa hoá đơn " + maPhieu,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (kq != JOptionPane.OK_OPTION) return;

        int slMoi;
        BigDecimal donGiaMoi;
        try {
            slMoi = Integer.parseInt(txtSLMoi.getText().trim());
            donGiaMoi = new BigDecimal(txtDonGiaMoi.getText().trim());
        } catch (Exception ex) {
            ThongBao.loi(this, "Số lượng và đơn giá phải là số hợp lệ.");
            return;
        }
        if (slMoi <= 0) {
            ThongBao.loi(this, "Số lượng phải lớn hơn 0.");
            return;
        }

        boolean laNhap = "NHAP".equalsIgnoreCase(loai);
        int chenhLechSL = slMoi - slCu;
        int deltaTon = laNhap ? chenhLechSL : -chenhLechSL;

        if (!dieuChinhTonKhoNgay(maSP, deltaTon)) {
            return;
        }

        try {
            String endpoint = laNhap ? "/phieu-nhap/" : "/phieu-xuat/";
            Map<String, Object> body = new LinkedHashMap<>();
            body.put(laNhap ? "slThucNhap" : "slThucXuat", slMoi);
            body.put(laNhap ? "giaNhap" : "giaXuat", donGiaMoi);
            body.put("ghiChu", txtGhiChuMoi.getText().trim());
            ApiClient.put(endpoint + ApiClient.encode(maPhieu), ApiClient.toJson(body));
        } catch (Exception ignored) {
        }

        phieu.put("slThucTe", slMoi);
        phieu.put("donGia", donGiaMoi);
        phieu.put("ghiChu", txtGhiChuMoi.getText().trim());
        for (Map<String, Object> pChung : DS_PHIEU_CHUNG) {
            if (maPhieu.equalsIgnoreCase(ApiClient.str(pChung, "maPhieu"))) {
                pChung.put("slThucTe", slMoi);
                pChung.put("donGia", donGiaMoi);
                pChung.put("ghiChu", txtGhiChuMoi.getText().trim());
                break;
            }
        }
        apDungLocPhieu();
        ThongBao.thongTin(this, "Đã cập nhật hoá đơn " + maPhieu + " và đồng bộ tồn kho " + maSP + ".");
    }

    private void xuLyXoaPhieu() {
        int row = bangPhieu.getSelectedRow();
        if (row < 0 || row >= dsPhieuHienTai.size()) {
            ThongBao.canhBao(this, "Vui lòng chọn một hoá đơn nhập/xuất cần xoá.");
            return;
        }
        Map<String, Object> phieu = dsPhieuHienTai.get(row);
        String maPhieu = ApiClient.str(phieu, "maPhieu");
        String loai = ApiClient.str(phieu, "loaiPhieu");
        String maSP = ApiClient.str(phieu, "maSP");
        int slPhieu = ApiClient.num(phieu, "slThucTe");

        boolean laNhap = "NHAP".equalsIgnoreCase(loai);
        String thongDiep = laNhap
                ? ("Xoá ↑ hoá đơn nhập " + maPhieu + " sẽ GIẢM -" + slPhieu + " tồn kho của " + maSP + ". Bạn chắc chắn?")
                : ("Xoá ↓ hoá đơn xuất " + maPhieu + " sẽ TĂNG +" + slPhieu + " tồn kho của " + maSP + ". Bạn chắc chắn?");

        if (!ThongBao.xacNhan(this, thongDiep)) {
            return;
        }

        int deltaHoanTac = laNhap ? -slPhieu : slPhieu;
        if (!dieuChinhTonKhoNgay(maSP, deltaHoanTac)) {
            return;
        }

        try {
            String endpoint = laNhap ? "/phieu-nhap/" : "/phieu-xuat/";
            ApiClient.delete(endpoint + ApiClient.encode(maPhieu));
        } catch (Exception ignored) {
        }

        dsTatCaPhieu.remove(phieu);
        DS_PHIEU_CHUNG.removeIf(p -> maPhieu.equalsIgnoreCase(ApiClient.str(p, "maPhieu")));
        apDungLocPhieu();
        ThongBao.thongTin(this, "Đã xoá hoá đơn " + maPhieu + " và cập nhật lại tồn kho cho " + maSP + ".");
    }

    @SuppressWarnings("unchecked")
    private String traTenNhaCungCap(String maNCC) {
        if (maNCC == null || maNCC.trim().isEmpty()) return "";
        String ma = maNCC.trim();
        try {
            KetQuaHttp res = ApiClient.get("/nha-cung-cap");
            if (res != null && res.thanhCong() && res.body != null) {
                for (Object item : ApiClient.parseArray(res.body)) if (item instanceof Map) {
                    Map<String, Object> ncc = (Map<String, Object>) item;
                    if (ma.equalsIgnoreCase(ApiClient.str(ncc, "maNCC").trim())) {
                        String ten = ApiClient.str(ncc, "tenNCC").trim();
                        if (!ten.isEmpty() && !ten.equalsIgnoreCase(ma)) return ten;
                    }
                }
            }
        } catch (Exception ignored) { }
        return "";
    }

    private String layTenNhanVienHienTai() {
        String[] tenGetter = {"getHoTen", "getHoTenNV", "getTenNhanVien", "getTenHienThi", "getTenDangNhap", "getUsername"};
        for (String methodName : tenGetter) {
            try {
                Object val = PhienDangNhap.class.getMethod(methodName).invoke(null);
                if (val != null) {
                    String s = val.toString().trim();
                    if (!s.isEmpty() && !"null".equalsIgnoreCase(s)) {
                        return s;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return "Trần Thị Hương";
    }

    @SuppressWarnings("unchecked")
    private String layMaNhanVienHienTai(String fallback) {
        String[] maGetter = {"getMaNV", "getMaNhanVien"};
        for (String methodName : maGetter) {
            try {
                Object val = PhienDangNhap.class.getMethod(methodName).invoke(null);
                if (val != null) {
                    String s = val.toString().trim();
                    if (!s.isEmpty() && !"null".equalsIgnoreCase(s) && s.toUpperCase(Locale.ROOT).startsWith("NV0")) {
                        return s.toUpperCase(Locale.ROOT);
                    }
                }
            } catch (Exception ignored) {
            }
        }

        String khoaTK = layKhoaTaiKhoanHienTai();
        String tenHienTai = (fallback == null) ? "" : fallback.trim();

        // 1. Tra cuu tu API /nhan-vien hoac /tai-khoan theo tenDangNhap / username / hoTen
        String[] paths = {"/nhan-vien", "/tai-khoan"};
        for (String path : paths) {
            try {
                KetQuaHttp res = ApiClient.get(path);
                if (res != null && res.thanhCong() && res.body != null) {
                    for (Object item : ApiClient.parseArray(res.body)) {
                        if (!(item instanceof Map)) continue;
                        Map<String, Object> obj = (Map<String, Object>) item;
                        String maNV = ApiClient.str(obj, "maNV").trim();
                        String user = ApiClient.str(obj, "tenDangNhap").trim();
                        if (user.isEmpty()) user = ApiClient.str(obj, "username").trim();
                        String hoTen = ApiClient.str(obj, "hoTenNV").trim();
                        if (hoTen.isEmpty()) hoTen = ApiClient.str(obj, "hoTen").trim();

                        if (!maNV.isEmpty() && (
                                (!khoaTK.isEmpty() && khoaTK.equalsIgnoreCase(user))
                                || (!khoaTK.isEmpty() && khoaTK.equalsIgnoreCase(maNV))
                                || (!tenHienTai.isEmpty() && tenHienTai.equalsIgnoreCase(hoTen))
                        )) {
                            return maNV;
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        // 2. Quy doi mac dinh theo tai khoan dang nhap (nv1 -> NV01, nv2 -> NV02, nv3 -> NV03)
        if ("nv1".equalsIgnoreCase(khoaTK) || "Trần Thị Hương".equalsIgnoreCase(tenHienTai)) return "NV01";
        if ("nv2".equalsIgnoreCase(khoaTK) || "Trần Thị Bình".equalsIgnoreCase(tenHienTai)) return "NV02";
        if ("nv3".equalsIgnoreCase(khoaTK) || "Lê Văn Cường".equalsIgnoreCase(tenHienTai)) return "NV03";
        if (khoaTK.matches("(?i)nv\\d+")) {
            String so = khoaTK.substring(2);
            return "NV" + (so.length() == 1 ? "0" + so : so);
        }
        
        return "NV01";
    }

    private String layKhoaTaiKhoanHienTai() {
        String[] keys = {"getTenDangNhap", "getUsername", "getMaTaiKhoan", "getMaNV", "getHoTen"};
        for (String m : keys) {
            try {
                Object val = PhienDangNhap.class.getMethod(m).invoke(null);
                if (val != null) {
                    String s = val.toString().trim().toLowerCase(Locale.ROOT);
                    if (!s.isEmpty() && !"null".equals(s)) {
                        return s;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return "nv1";
    }

    @SuppressWarnings("unchecked")
    private String chuanHoaTenNhanVien(String tenRaw, String maNV) {
        if ("NV01".equalsIgnoreCase(maNV) || "nv1".equalsIgnoreCase(tenRaw)) return "Trần Thị Hương";
        if ("NV02".equalsIgnoreCase(maNV) || "nv2".equalsIgnoreCase(tenRaw)) return "Trần Thị Bình";
        if ("NV03".equalsIgnoreCase(maNV) || "nv3".equalsIgnoreCase(tenRaw)) return "Lê Văn Cường";

        String[] paths = {"/nhan-vien", "/tai-khoan"};
        for (String path : paths) {
            try {
                KetQuaHttp res = ApiClient.get(path);
                if (res != null && res.thanhCong() && res.body != null) {
                    for (Object item : ApiClient.parseArray(res.body)) if (item instanceof Map) {
                        Map<String, Object> nv = (Map<String, Object>) item;
                        String maItem = ApiClient.str(nv, "maNV").trim();
                        String userItem = ApiClient.str(nv, "tenDangNhap").trim();
                        if (userItem.isEmpty()) userItem = ApiClient.str(nv, "username").trim();
                        boolean khop = (!maNV.isEmpty() && (maNV.equalsIgnoreCase(maItem) || maNV.equalsIgnoreCase(userItem)))
                                || (!tenRaw.isEmpty() && (tenRaw.equalsIgnoreCase(userItem) || tenRaw.equalsIgnoreCase(maItem)));
                        if (khop) {
                            String hoTen = ApiClient.str(nv, "hoTenNV").trim();
                            if (hoTen.isEmpty()) hoTen = ApiClient.str(nv, "hoTen").trim();
                            if (hoTen.isEmpty()) hoTen = ApiClient.str(nv, "tenNhanVien").trim();
                            if (!hoTen.isEmpty() && !hoTen.equalsIgnoreCase(maNV)) return hoTen;
                        }
                    }
                }
            } catch (Exception ignored) { }
        }
        return (tenRaw == null || tenRaw.isEmpty()) ? maNV : tenRaw;
    }

    private boolean thuocNhanVienHienTai(Map<String, Object> phieu) {
        String khoaTK = layKhoaTaiKhoanHienTai().trim().toLowerCase(Locale.ROOT);
        String maHienTai = layMaNhanVienHienTai(layTenNhanVienHienTai()).trim().toLowerCase(Locale.ROOT);

        String ownerKey = ApiClient.str(phieu, "ownerKey").trim().toLowerCase(Locale.ROOT);
        String nguoiTao = ApiClient.str(phieu, "nguoiTao").trim().toLowerCase(Locale.ROOT);
        String maNVPhieu = ApiClient.str(phieu, "maNV").trim().toLowerCase(Locale.ROOT);

        if (!ownerKey.isEmpty() && ownerKey.equals(khoaTK)) return true;
        if (!nguoiTao.isEmpty() && nguoiTao.equals(khoaTK)) return true;
        if (!maNVPhieu.isEmpty() && (maNVPhieu.equals(maHienTai) || maNVPhieu.equals(khoaTK))) return true;
        return false;
    }
    
    public static List<Map<String, Object>> layDanhSachPhieuNhap() {
        List<Map<String, Object>> dsNhap = new ArrayList<>();
        for (Map<String, Object> p : DS_PHIEU_CHUNG) {
            if ("NHAP".equalsIgnoreCase(ApiClient.str(p, "loaiPhieu"))) {
                dsNhap.add(p);
            }
        }
        return dsNhap;
    }
    public static Integer layTonKhoGhiDe(String maSP) {
        if (maSP == null) return null;
        return TON_KHO_LUU.get(maSP.trim().toUpperCase(Locale.ROOT));
    }

    private BigDecimal parseSoTien(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        try {
            BigDecimal v = new BigDecimal(raw.replace(",", "").replace(".", "").trim());
            return v.compareTo(BigDecimal.ZERO) >= 0 ? v : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String dinhDangTien(BigDecimal val) {
        BigDecimal safeVal = (val != null) ? val : BigDecimal.ZERO;
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        nf.setMaximumFractionDigits(0);
        return nf.format(safeVal) + " đ";
    }
}