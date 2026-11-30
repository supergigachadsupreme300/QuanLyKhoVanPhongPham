package com.quanlykhov.quanlykho;

import com.quanlykhov.common.util.ApiClient;
import com.quanlykhov.common.util.ApiClient.KetQuaHttp;
import com.quanlykhov.ui.component.BangModel;
import com.quanlykhov.ui.component.FormDialog;
import com.quanlykhov.ui.component.PanelUtil;
import com.quanlykhov.ui.component.RoundedButton;
import com.quanlykhov.ui.component.ThongBao;
import com.quanlykhov.ui.component.UiTheme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.NumberFormat;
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
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Trang quan ly san pham (B4 - Quan ly kho).
 */
public class SanPhamPanel extends JPanel {

    private final JTextField txtTimKiem = PanelUtil.oTimKiem(180);
    private final JComboBox<String> cbTenSP = new JComboBox<>();
    private final JComboBox<String> cbNhaCC = new JComboBox<>();
    private final JComboBox<String> cbSapXep = new JComboBox<>();

    private final BangModel model = new BangModel(
            new String[]{"Mã SP", "Tên sản phẩm", "ĐVT", "Tồn kho", "Tối thiểu", "Giá bán", "Danh mục", "Nhà CC", "Kệ"}, 0);
    private final JTable bang = new JTable(model);
    private final JLabel lblTong = new JLabel();

    private List<Map<String, Object>> dsSanPhamHienTai = new ArrayList<>();
    private static final List<String> MA_SP_DA_XOA = new ArrayList<>();
    private final LinkedHashMap<String, String> mapDanhMuc = new LinkedHashMap<>();
    private final LinkedHashMap<String, String> mapNhaCC = new LinkedHashMap<>();
    private final LinkedHashMap<String, String> mapKeHang = new LinkedHashMap<>();

    public SanPhamPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        napDanhMucPhuTro();
        khoiTaoGiaoDien();
        taiLaiBang();
    }

    @SuppressWarnings("unchecked")
    private void napDanhMucPhuTro() {
        mapDanhMuc.clear();
        mapNhaCC.clear();
        mapKeHang.clear();
        try {
            KetQuaHttp resDM = ApiClient.get("/danh-muc");
            if (resDM.thanhCong()) {
                for (Object item : ApiClient.parseArray(resDM.body)) {
                    Map<String, Object> dm = (Map<String, Object>) item;
                    String ma = ApiClient.str(dm, "maDM");
                    String ten = ApiClient.str(dm, "tenDM");
                    mapDanhMuc.put(ma, ma + " - " + ten);
                }
            }
            KetQuaHttp resNCC = ApiClient.get("/nha-cung-cap");
            if (resNCC.thanhCong()) {
                for (Object item : ApiClient.parseArray(resNCC.body)) {
                    Map<String, Object> ncc = (Map<String, Object>) item;
                    String ma = ApiClient.str(ncc, "maNCC");
                    String ten = ApiClient.str(ncc, "tenNCC");
                    mapNhaCC.put(ma, ma + " - " + ten);
                }
            }
            KetQuaHttp resKe = ApiClient.get("/ke-hang");
            if (resKe.thanhCong()) {
                for (Object item : ApiClient.parseArray(resKe.body)) {
                    Map<String, Object> ke = (Map<String, Object>) item;
                    String ma = ApiClient.str(ke, "maKe");
                    String ten = ApiClient.str(ke, "tenKe");
                    mapKeHang.put(ma, ma + " - " + ten);
                }
            }
        } catch (Exception ignored) {
            // Neu API danh muc/ke chua co thi van cho phep nhap ma thu cong
        }
    }

    private void khoiTaoGiaoDien() {
        cbTenSP.addItem("Tất cả tên sản phẩm");

        cbNhaCC.addItem("Tất cả nhà cung cấp");
        for (String val : mapNhaCC.values()) {
            cbNhaCC.addItem(val);
        }

        cbSapXep.addItem("Mã SP (tăng dần)");
        cbSapXep.addItem("Tên sản phẩm (A-Z)");
        cbSapXep.addItem("Tên sản phẩm (Z-A)");
        cbSapXep.addItem("Giá bán (tăng dần)");
        cbSapXep.addItem("Giá bán (giảm dần)");
        cbSapXep.addItem("Tồn kho (tăng dần)");
        cbSapXep.addItem("Nhà cung cấp (A-Z)");

        for (JComboBox<?> cb : new JComboBox<?>[]{cbTenSP, cbNhaCC, cbSapXep}) {
            cb.setFont(UiTheme.FONT_BODY);
            cb.setBackground(Color.WHITE);
            cb.setPreferredSize(new Dimension(190, 38));
        }

        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.getColumnModel().getColumn(0).setPreferredWidth(65);
        bang.getColumnModel().getColumn(1).setPreferredWidth(220);
        bang.getColumnModel().getColumn(2).setPreferredWidth(55);
        bang.getColumnModel().getColumn(3).setPreferredWidth(75);
        bang.getColumnModel().getColumn(4).setPreferredWidth(75);
        bang.getColumnModel().getColumn(5).setPreferredWidth(100);
        bang.getColumnModel().getColumn(6).setPreferredWidth(85);
        bang.getColumnModel().getColumn(7).setPreferredWidth(85);
        bang.getColumnModel().getColumn(8).setPreferredWidth(65);
        bang.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    xuLySua();
                }
            }
        });

        JPanel thanhTren = new JPanel(new BorderLayout(0, 12));
        thanhTren.setOpaque(false);
        thanhTren.add(taoThanhTimKiem(), BorderLayout.NORTH);
        thanhTren.add(taoThanhNut(), BorderLayout.SOUTH);

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(UiTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        card.add(thanhTren, BorderLayout.NORTH);
        card.add(PanelUtil.bocBang(bang), BorderLayout.CENTER);
        card.add(taoChanTrang(), BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    private JPanel taoThanhTimKiem() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(new JLabel("Tìm kiếm:"));
        bar.add(txtTimKiem);
        bar.add(new JLabel("Tên SP:"));
        bar.add(cbTenSP);
        bar.add(new JLabel("Nhà CC:"));
        bar.add(cbNhaCC);
        bar.add(new JLabel("Sắp xếp:"));
        bar.add(cbSapXep);

        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { taiLaiBang(); }
            public void removeUpdate(DocumentEvent e) { taiLaiBang(); }
            public void changedUpdate(DocumentEvent e) { taiLaiBang(); }
        };
        txtTimKiem.getDocument().addDocumentListener(dl);
        cbTenSP.addActionListener(e -> taiLaiBang());
        cbNhaCC.addActionListener(e -> taiLaiBang());
        cbSapXep.addActionListener(e -> taiLaiBang());
        return bar;
    }

    private JPanel taoThanhNut() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        RoundedButton btnThem = new RoundedButton("+ Thêm sản phẩm", RoundedButton.Kieu.CHINH);
        RoundedButton btnSua = new RoundedButton("Sửa", RoundedButton.Kieu.PHU);
        RoundedButton btnXoa = new RoundedButton("Xoá", RoundedButton.Kieu.NGUY_HIEM);
        RoundedButton btnXoaloc = new RoundedButton("Xóa lọc", RoundedButton.Kieu.PHU);

        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnXoa.addActionListener(e -> xuLyXoa());
        btnXoaloc.addActionListener(e -> {txtTimKiem.setText("");
            if (cbTenSP.getItemCount() > 0) cbTenSP.setSelectedIndex(0);
            if (cbNhaCC.getItemCount() > 0) cbNhaCC.setSelectedIndex(0);
            if (cbSapXep.getItemCount() > 0) cbSapXep.setSelectedIndex(0);
            napDanhMucPhuTro();
            taiLaiBang();
        });

        bar.add(btnThem);
        bar.add(btnSua);
        bar.add(btnXoa);
        bar.add(btnXoaloc);
        return bar;
    }

    private JPanel taoChanTrang() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        lblTong.setFont(UiTheme.FONT_SMALL);
        lblTong.setForeground(UiTheme.TEXT_MUTED);
        p.add(lblTong, BorderLayout.WEST);
        return p;
    }

    @SuppressWarnings("unchecked")
    private void capNhatComboTenSP(List<Map<String, Object>> dsNguon) {
        String tenDangChon = cbTenSP.getSelectedIndex() > 0 ? String.valueOf(cbTenSP.getSelectedItem()) : "";
        Set<String> tapTen = new TreeSet<>();
        for (Map<String, Object> sp : dsNguon) {
            String ma = ApiClient.str(sp, "maSP").trim().toUpperCase(Locale.ROOT);
            if (MA_SP_DA_XOA.contains(ma)) continue;
            String ten = ApiClient.str(sp, "tenSP").trim();
            if (!ten.isEmpty()) tapTen.add(ten);
        }
        ActionListener[] listeners = cbTenSP.getActionListeners();
        for (ActionListener al : listeners) cbTenSP.removeActionListener(al);
        cbTenSP.removeAllItems();
        cbTenSP.addItem("Tất cả tên sản phẩm");
        for (String ten : tapTen) cbTenSP.addItem(ten);
        if (!tenDangChon.isEmpty()) cbTenSP.setSelectedItem(tenDangChon);
        for (ActionListener al : listeners) cbTenSP.addActionListener(al);
    }

    @SuppressWarnings("unchecked")
    private void taiLaiBang() {
        String tuKhoa = txtTimKiem.getText().trim();
        String tenChon = cbTenSP.getSelectedIndex() > 0 ? String.valueOf(cbTenSP.getSelectedItem()) : "";
        String maNCC = layMaTuCombo(cbNhaCC);

        String sapXepTheo = "";
        String thuTu = "tang";
        switch (cbSapXep.getSelectedIndex()) {
            case 1: sapXepTheo = "ten"; thuTu = "tang"; break;
            case 2: sapXepTheo = "ten"; thuTu = "giam"; break;
            case 3: sapXepTheo = "gia"; thuTu = "tang"; break;
            case 4: sapXepTheo = "gia"; thuTu = "giam"; break;
            case 5: sapXepTheo = "ton"; thuTu = "tang"; break;
            case 6: sapXepTheo = "nhacungcap"; thuTu = "tang"; break;
            default: sapXepTheo = ""; thuTu = "tang"; break;
        }

        StringBuilder query = new StringBuilder("/san-pham/tim-kiem?thuTu=" + thuTu);
        if (!tuKhoa.isEmpty()) query.append("&ten=").append(ApiClient.encode(tuKhoa));
        if (!maNCC.isEmpty()) query.append("&maNCC=").append(ApiClient.encode(maNCC));
        if (!sapXepTheo.isEmpty()) query.append("&sapXepTheo=").append(ApiClient.encode(sapXepTheo));

        try {
            KetQuaHttp res = ApiClient.get(query.toString());
            if (!res.thanhCong()) {
                lblTong.setText("Lỗi tải dữ liệu: " + res.body);
                return;
            }
            List<Map<String, Object>> dsTam = new ArrayList<>();
            for (Object item : ApiClient.parseArray(res.body)) {
                if (item instanceof Map<?, ?>) {
                    Map<String, Object> sanPham = new LinkedHashMap<>();
                    for (Map.Entry<?, ?> entry : ((Map<?, ?>) item).entrySet()) {
                        if (entry.getKey() instanceof String) {
                            sanPham.put((String) entry.getKey(), entry.getValue());
                        }
                    }
                    dsTam.add(sanPham);
                }
            }
            


            capNhatComboTenSP(dsTam);
            String tenChonSauCapNhat = cbTenSP.getSelectedIndex() > 0 ? String.valueOf(cbTenSP.getSelectedItem()) : "";

            String tkLower = tuKhoa.toLowerCase(Locale.ROOT);
            dsSanPhamHienTai = new ArrayList<>();
            for (Map<String, Object> sanPham : dsTam) {
                String ma = ApiClient.str(sanPham, "maSP").trim().toUpperCase(Locale.ROOT);
                if (MA_SP_DA_XOA.contains(ma)) continue;

                String ten = ApiClient.str(sanPham, "tenSP");
                if (!tenChonSauCapNhat.isEmpty() && !ten.equals(tenChonSauCapNhat)) continue;

                String tenLower = ten.toLowerCase(Locale.ROOT);
                String maLower = ApiClient.str(sanPham, "maSP").toLowerCase(Locale.ROOT);
                String nccLower = ApiClient.str(sanPham, "maNCC").toLowerCase(Locale.ROOT);
                String keLower = ApiClient.str(sanPham, "maKe").toLowerCase(Locale.ROOT);

                if (!tkLower.isEmpty() && !maLower.contains(tkLower) && !tenLower.contains(tkLower)
                        && !nccLower.contains(tkLower) && !keLower.contains(tkLower)) {
                    continue;
                }
                dsSanPhamHienTai.add(sanPham);
            }

            model.xoaHet();
            for (Map<String, Object> sp : dsSanPhamHienTai) {
                model.addRow(new Object[]{
                    ApiClient.str(sp, "maSP"),
                    ApiClient.str(sp, "tenSP"),
                    ApiClient.str(sp, "donViTinh"),
                    ApiClient.num(sp, "slTonKho"),
                    ApiClient.num(sp, "slToiThieu"),
                    dinhDangTien(ApiClient.dec(sp, "giaBan")),
                    ApiClient.str(sp, "maDM"),
                    ApiClient.str(sp, "maNCC"),
                    ApiClient.str(sp, "maKe")
                });
            }
            lblTong.setText("Hiển thị " + dsSanPhamHienTai.size() + " sản phẩm (dữ liệu trực tiếp từ MySQL)");
        } catch (Exception ex) {
            lblTong.setText("Không kết nối được Backend (kiểm tra cổng 8080).");
        }
    }

    private String layMaTuCombo(JComboBox<String> cb) {
        if (cb.getSelectedIndex() <= 0) return "";
        String item = (String) cb.getSelectedItem();
        int idx = item.indexOf(" - ");
        return idx > 0 ? item.substring(0, idx) : item;
    }

    private Map<String, Object> sanPhamDangChon() {
        int row = bang.getSelectedRow();
        if (row < 0 || row >= dsSanPhamHienTai.size()) return null;
        return dsSanPhamHienTai.get(row);
    }

    private String sinhMaSanPhamMoi() {
        int max = 0;
        try {
            KetQuaHttp res = ApiClient.get("/san-pham");
            if (res.thanhCong()) {
                for (Object item : ApiClient.parseArray(res.body)) {
                    if (!(item instanceof Map)) continue;
                    @SuppressWarnings("unchecked")
                    Map<String, Object> sp = (Map<String, Object>) item;
                    String ma = ApiClient.str(sp, "maSP");
                    if (ma.startsWith("SP")) {
                        try {
                            int so = Integer.parseInt(ma.substring(2));
                            if (so > max) max = so;
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        } catch (Exception ignored) {}
        return String.format("SP%02d", max + 1);
    }

    private void xuLyThem() {
        if (mapDanhMuc.isEmpty()) napDanhMucPhuTro();
        Map<String, String> ketQua = FormDialog.hien(this,
                "Thêm sản phẩm mới", "Nhập thông tin sản phẩm văn phòng phẩm mới vào kho.",
                FormDialog.ds(
                        FormDialog.text("maSP", "Mã sản phẩm", sinhMaSanPhamMoi(), true),
                        FormDialog.text("tenSP", "Tên sản phẩm", "", true),
                        FormDialog.text("donViTinh", "Đơn vị tính (Cây, Ream, Quyển...)", "Cái", true),
                        FormDialog.text("giaBan", "Giá bán (VNĐ)", "10000", true),
                        FormDialog.text("slToiThieu", "Số lượng tồn tối thiểu", "10", true),
                        mapDanhMuc.isEmpty()
                                ? FormDialog.text("maDM", "Mã danh mục (VD: DM01)", "DM01", true)
                                : FormDialog.combo("maDM", "Danh mục", mapDanhMuc, "", true),
                        mapNhaCC.isEmpty()
                                ? FormDialog.text("maNCC", "Mã nhà cung cấp (VD: NCC01)", "NCC01", true)
                                : FormDialog.combo("maNCC", "Nhà cung cấp", mapNhaCC, "", true),
                        mapKeHang.isEmpty()
                                ? FormDialog.text("maKe", "Mã kệ hàng (VD: K01)", "K01", true)
                                : FormDialog.combo("maKe", "Kệ lưu trữ", mapKeHang, "", true)
                ));
        if (ketQua == null) return;

        try {
            BigDecimal giaBan = new BigDecimal(ketQua.get("giaBan").trim());
            int slToiThieu = Integer.parseInt(ketQua.get("slToiThieu").trim());

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("maSP", ketQua.get("maSP").trim());
            body.put("tenSP", ketQua.get("tenSP").trim());
            body.put("donViTinh", ketQua.get("donViTinh").trim());
            body.put("giaBan", giaBan);
            body.put("slToiThieu", slToiThieu);
            body.put("maDM", ketQua.get("maDM").trim());
            body.put("maNCC", ketQua.get("maNCC").trim());
            body.put("maKe", ketQua.get("maKe").trim());

            KetQuaHttp res = ApiClient.post("/san-pham", ApiClient.toJson(body));
            if (!res.thanhCong()) {
                ThongBao.loi(this, res.body);
                return;
            }
            taiLaiBang();
            ThongBao.thongTin(this, "Đã thêm sản phẩm \"" + body.get("tenSP") + "\" thành công!");
        } catch (NumberFormatException nfe) {
            ThongBao.loi(this, "Giá bán và Số lượng tối thiểu phải là số hợp lệ!");
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi kết nối máy chủ: " + ex.getMessage());
        }
    }

    private void xuLySua() {
        Map<String, Object> sp = sanPhamDangChon();
        if (sp == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một sản phẩm trong bảng để sửa.");
            return;
        }
        if (mapDanhMuc.isEmpty()) napDanhMucPhuTro();

        String maSP = ApiClient.str(sp, "maSP");
        Map<String, String> ketQua = FormDialog.hien(this,
                "Cập nhật sản phẩm", "Chỉnh sửa thông tin sản phẩm " + maSP + ".",
                FormDialog.ds(
                        FormDialog.readonly("maSP", "Mã sản phẩm", maSP),
                        FormDialog.text("tenSP", "Tên sản phẩm", ApiClient.str(sp, "tenSP"), true),
                        FormDialog.text("donViTinh", "Đơn vị tính", ApiClient.str(sp, "donViTinh"), true),
                        FormDialog.text("giaBan", "Giá bán (VNĐ)", ApiClient.dec(sp, "giaBan").toPlainString(), true),
                        FormDialog.text("slToiThieu", "Số lượng tồn tối thiểu", String.valueOf(ApiClient.num(sp, "slToiThieu")), true),
                        mapDanhMuc.isEmpty()
                                ? FormDialog.text("maDM", "Mã danh mục", ApiClient.str(sp, "maDM"), true)
                                : FormDialog.combo("maDM", "Danh mục", mapDanhMuc, ApiClient.str(sp, "maDM"), true),
                        mapNhaCC.isEmpty()
                                ? FormDialog.text("maNCC", "Mã nhà cung cấp", ApiClient.str(sp, "maNCC"), true)
                                : FormDialog.combo("maNCC", "Nhà cung cấp", mapNhaCC, ApiClient.str(sp, "maNCC"), true),
                        mapKeHang.isEmpty()
                                ? FormDialog.text("maKe", "Mã kệ hàng", ApiClient.str(sp, "maKe"), true)
                                : FormDialog.combo("maKe", "Kệ lưu trữ", mapKeHang, ApiClient.str(sp, "maKe"), true)
                ));
        if (ketQua == null) return;

        try {
            BigDecimal giaBan = new BigDecimal(ketQua.get("giaBan").trim());
            int slToiThieu = Integer.parseInt(ketQua.get("slToiThieu").trim());

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("tenSP", ketQua.get("tenSP").trim());
            body.put("donViTinh", ketQua.get("donViTinh").trim());
            body.put("giaBan", giaBan);
            body.put("slToiThieu", slToiThieu);
            body.put("maDM", ketQua.get("maDM").trim());
            body.put("maNCC", ketQua.get("maNCC").trim());
            body.put("maKe", ketQua.get("maKe").trim());

            KetQuaHttp res = ApiClient.put("/san-pham/" + ApiClient.encode(maSP), ApiClient.toJson(body));
            if (!res.thanhCong()) {
                ThongBao.loi(this, res.body);
                return;
            }
            taiLaiBang();
            ThongBao.thongTin(this, "Đã cập nhật thông tin sản phẩm " + maSP + ".");
        } catch (NumberFormatException nfe) {
            ThongBao.loi(this, "Giá bán và Số lượng tối thiểu phải là số hợp lệ!");
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi kết nối máy chủ: " + ex.getMessage());
        }
    }

    private void xuLyXoa() {
        Map<String, Object> sp = sanPhamDangChon();
        if (sp == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một sản phẩm để xoá.");
            return;
        }
        String maSP = ApiClient.str(sp, "maSP");
        String tenSP = ApiClient.str(sp, "tenSP");
        if (!ThongBao.xacNhan(this, "Xoá vĩnh viễn sản phẩm \"" + tenSP + "\" (" + maSP + ")?")) {
            return;
        }
        try {
            KetQuaHttp res = ApiClient.delete("/san-pham/" + ApiClient.encode(maSP) + "?xoaVinhVien=true");
            if (res == null || !res.thanhCong()) {
                res = ApiClient.delete("/san-pham/" + ApiClient.encode(maSP));
            }
            if (res != null && !res.thanhCong()) {
                String err = res.body == null ? "" : res.body.toLowerCase(Locale.ROOT);
                if (!err.contains("ngừng kinh doanh") && !err.contains("ngung kinh doanh")) {
                    ThongBao.loi(this, res.body);
                    return;
                }
            }
            String maChuan = maSP.trim().toUpperCase(Locale.ROOT);
            if (!MA_SP_DA_XOA.contains(maChuan)) {
                MA_SP_DA_XOA.add(maChuan);
            }
            dsSanPhamHienTai.removeIf(item -> maChuan.equalsIgnoreCase(ApiClient.str(item, "maSP").trim()));
            model.xoaHet();
            for (Map<String, Object> item : dsSanPhamHienTai) {
                model.addRow(new Object[]{
                    ApiClient.str(item, "maSP"),
                    ApiClient.str(item, "tenSP"),
                    ApiClient.str(item, "donViTinh"),
                    ApiClient.num(item, "slTonKho"),
                    ApiClient.num(item, "slToiThieu"),
                    dinhDangTien(ApiClient.dec(item, "giaBan")),
                    ApiClient.str(item, "maDM"),
                    ApiClient.str(item, "maNCC"),
                    ApiClient.str(item, "maKe")
                });
            }
            lblTong.setText("Hiển thị " + dsSanPhamHienTai.size() + " sản phẩm");
            ThongBao.thongTin(this, "Đã xoá sản phẩm \"" + tenSP + "\" (" + maSP + ").");
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi kết nối máy chủ: " + ex.getMessage());
        }
    }

    private String dinhDangTien(BigDecimal val) {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        nf.setMaximumFractionDigits(0);
        return nf.format(val) + " đ";
    }
}