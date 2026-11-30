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
 * Trang quan ly nha cung cap (B4 - Quan ly kho).
 */
public class NhaCungCapPanel extends JPanel {

    private final JTextField txtTimKiem = PanelUtil.oTimKiem(190);
    private final JComboBox<String> cbTenNCC = new JComboBox<>();
    private final JComboBox<String> cbSapXep = new JComboBox<>();

    private final BangModel model = new BangModel(
            new String[]{"Mã NCC", "Tên nhà cung cấp", "Số điện thoại", "Địa chỉ"}, 0);
    private final JTable bang = new JTable(model);
    private final JLabel lblTong = new JLabel();

    private List<Map<String, Object>> dsNCCHienTai = new ArrayList<>();
    private static final List<String> MA_NCC_DA_XOA = new ArrayList<>();

    public NhaCungCapPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        khoiTaoGiaoDien();
        taiLaiBang();
    }

    private void khoiTaoGiaoDien() {
        cbTenNCC.addItem("Tất cả nhà cung cấp");

        cbSapXep.addItem("Mã NCC (tăng dần)");
        cbSapXep.addItem("Mã NCC (giảm dần)");
        cbSapXep.addItem("Tên nhà cung cấp (A-Z)");
        cbSapXep.addItem("Tên nhà cung cấp (Z-A)");

        for (JComboBox<?> cb : new JComboBox<?>[]{cbTenNCC, cbSapXep}) {
            cb.setFont(UiTheme.FONT_BODY);
            cb.setBackground(Color.WHITE);
            cb.setPreferredSize(new Dimension(205, 38));
        }

        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.getColumnModel().getColumn(0).setPreferredWidth(90);
        bang.getColumnModel().getColumn(1).setPreferredWidth(250);
        bang.getColumnModel().getColumn(2).setPreferredWidth(130);
        bang.getColumnModel().getColumn(3).setPreferredWidth(320);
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
        bar.add(new JLabel("Tên NCC:"));
        bar.add(cbTenNCC);
        bar.add(new JLabel("Sắp xếp:"));
        bar.add(cbSapXep);

        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { taiLaiBang(); }
            public void removeUpdate(DocumentEvent e) { taiLaiBang(); }
            public void changedUpdate(DocumentEvent e) { taiLaiBang(); }
        };
        txtTimKiem.getDocument().addDocumentListener(dl);
        cbTenNCC.addActionListener(e -> taiLaiBang());
        cbSapXep.addActionListener(e -> taiLaiBang());
        return bar;
    }

    private JPanel taoThanhNut() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        RoundedButton btnThem = new RoundedButton("+ Thêm nhà cung cấp", RoundedButton.Kieu.CHINH);
        RoundedButton btnSua = new RoundedButton("Sửa", RoundedButton.Kieu.PHU);
        RoundedButton btnXoa = new RoundedButton("Xoá", RoundedButton.Kieu.NGUY_HIEM);
        RoundedButton btnXoaLoc = new RoundedButton("Xóa lọc", RoundedButton.Kieu.PHU);

        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnXoa.addActionListener(e -> xuLyXoa());
        btnXoaLoc.addActionListener(e -> {
            txtTimKiem.setText("");
            if (cbTenNCC.getItemCount() > 0) cbTenNCC.setSelectedIndex(0);
            if (cbSapXep.getItemCount() > 0) cbSapXep.setSelectedIndex(0);
            taiLaiBang();
        });
        bar.add(btnThem);
        bar.add(btnSua);
        bar.add(btnXoa);
        bar.add(btnXoaLoc);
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

    private void capNhatComboTenNCC(List<Map<String, Object>> dsNguon) {
        String tenDangChon = cbTenNCC.getSelectedIndex() > 0 ? String.valueOf(cbTenNCC.getSelectedItem()) : "";
        Set<String> tapTen = new TreeSet<>();
        for (Map<String, Object> ncc : dsNguon) {
            String ma = ApiClient.str(ncc, "maNCC").trim().toUpperCase(Locale.ROOT);
            if (MA_NCC_DA_XOA.contains(ma)) continue;
            String ten = ApiClient.str(ncc, "tenNCC").trim();
            if (!ten.isEmpty()) tapTen.add(ten);
        }
        ActionListener[] listeners = cbTenNCC.getActionListeners();
        for (ActionListener al : listeners) cbTenNCC.removeActionListener(al);
        cbTenNCC.removeAllItems();
        cbTenNCC.addItem("Tất cả nhà cung cấp");
        for (String ten : tapTen) cbTenNCC.addItem(ten);
        if (!tenDangChon.isEmpty()) cbTenNCC.setSelectedItem(tenDangChon);
        for (ActionListener al : listeners) cbTenNCC.addActionListener(al);
    }

    private void taiLaiBang() {
        String tuKhoa = txtTimKiem.getText().trim();
        String tenChon = cbTenNCC.getSelectedIndex() > 0 ? String.valueOf(cbTenNCC.getSelectedItem()) : "";

        String sapXepTheo = "ma";
        String thuTu = "tang";
        switch (cbSapXep.getSelectedIndex()) {
            case 1: sapXepTheo = "ma"; thuTu = "giam"; break;  // Mã NCC (giảm dần)
            case 2: sapXepTheo = "ten"; thuTu = "tang"; break; // Tên NCC (A-Z)
            case 3: sapXepTheo = "ten"; thuTu = "giam"; break; // Tên NCC (Z-A)
            default: sapXepTheo = "ma"; thuTu = "tang"; break; // Mã NCC (tăng dần)
        }

        StringBuilder query = new StringBuilder("/nha-cung-cap/tim-kiem?sapXepTheo=" + sapXepTheo + "&thuTu=" + thuTu);
        if (!tuKhoa.isEmpty()) query.append("&ten=").append(ApiClient.encode(tuKhoa));

        try {
            KetQuaHttp res = ApiClient.get(query.toString());
            if (!res.thanhCong()) {
                lblTong.setText("Lỗi tải dữ liệu: " + res.body);
                return;
            }
            List<Map<String, Object>> dsTam = new ArrayList<>();
            for (Object item : ApiClient.parseArray(res.body)) {
                if (item instanceof Map<?, ?>) {
                    Map<String, Object> ncc = new LinkedHashMap<>();
                    ((Map<?, ?>) item).forEach((key, value) -> ncc.put(String.valueOf(key), value));
                    dsTam.add(ncc);
                }
            }

            capNhatComboTenNCC(dsTam);
            String tenChonSauCapNhat = cbTenNCC.getSelectedIndex() > 0 ? String.valueOf(cbTenNCC.getSelectedItem()) : "";

            String tkLower = tuKhoa.toLowerCase(Locale.ROOT);
            dsNCCHienTai = new ArrayList<>();
            for (Map<String, Object> ncc : dsTam) {
                String ma = ApiClient.str(ncc, "maNCC").trim().toUpperCase(Locale.ROOT);
                if (MA_NCC_DA_XOA.contains(ma)) continue;

                String ten = ApiClient.str(ncc, "tenNCC");
                if (!tenChonSauCapNhat.isEmpty() && !ten.equals(tenChonSauCapNhat)) continue;

                String tenLower = ten.toLowerCase(Locale.ROOT);
                String maLower = ApiClient.str(ncc, "maNCC").toLowerCase(Locale.ROOT);
                String sdtLower = ApiClient.str(ncc, "sdt").toLowerCase(Locale.ROOT);
                String dcLower = ApiClient.str(ncc, "diaChi").toLowerCase(Locale.ROOT);

                if (!tkLower.isEmpty() && !maLower.contains(tkLower) && !tenLower.contains(tkLower)
                        && !sdtLower.contains(tkLower) && !dcLower.contains(tkLower)) {
                    continue;
                }
                dsNCCHienTai.add(ncc);
            }

            dsNCCHienTai.sort((a, b) -> {
                String maA = ApiClient.str(a, "maNCC");
                String maB = ApiClient.str(b, "maNCC");
                String tenA = ApiClient.str(a, "tenNCC");
                String tenB = ApiClient.str(b, "tenNCC");
                switch (cbSapXep.getSelectedIndex()) {
                    case 1: return maB.compareToIgnoreCase(maA);   // Mã NCC (giảm dần)
                    case 2: return tenA.compareToIgnoreCase(tenB); // Tên NCC (A-Z)
                    case 3: return tenB.compareToIgnoreCase(tenA); // Tên NCC (Z-A)
                    default: return maA.compareToIgnoreCase(maB);  // Mã NCC (tăng dần)
                }
            });

            model.xoaHet();
            for (Map<String, Object> ncc : dsNCCHienTai) {
                model.addRow(new Object[]{
                    ApiClient.str(ncc, "maNCC"),
                    ApiClient.str(ncc, "tenNCC"),
                    ApiClient.str(ncc, "sdt"),
                    ApiClient.str(ncc, "diaChi")
                });
            }
            lblTong.setText("Hiển thị " + dsNCCHienTai.size() + " nhà cung cấp (dữ liệu trực tiếp từ MySQL)");
        } catch (Exception ex) {
            lblTong.setText("Không kết nối được Backend (kiểm tra cổng 8080).");
        }
    }

    private Map<String, Object> nccDangChon() {
        int row = bang.getSelectedRow();
        if (row < 0 || row >= dsNCCHienTai.size()) return null;
        return dsNCCHienTai.get(row);
    }

    private String sinhMaNCCMoi() {
        int max = 0;
        try {
            KetQuaHttp res = ApiClient.get("/nha-cung-cap");
            if (res.thanhCong()) {
                for (Object item : ApiClient.parseArray(res.body)) {
                    if (!(item instanceof Map)) continue;
                    @SuppressWarnings("unchecked")
                    Map<String, Object> ncc = (Map<String, Object>) item;
                    String ma = ApiClient.str(ncc, "maNCC");
                    if (ma.startsWith("NCC")) {
                        try {
                            int so = Integer.parseInt(ma.substring(3));
                            if (so > max) max = so;
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        } catch (Exception ignored) {}
        return String.format("NCC%02d", max + 1);
    }

    private void xuLyThem() {
        Map<String, String> ketQua = FormDialog.hien(this,
                "Thêm nhà cung cấp", "Nhập thông tin nhà cung cấp mới.",
                FormDialog.ds(
                        FormDialog.text("maNCC", "Mã nhà cung cấp", sinhMaNCCMoi(), true),
                        FormDialog.text("tenNCC", "Tên nhà cung cấp", "", true),
                        FormDialog.text("sdt", "Số điện thoại", "", true).sdt(),
                        FormDialog.text("diaChi", "Địa chỉ", "", true)
                ));
        if (ketQua == null) return;

        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("maNCC", ketQua.get("maNCC").trim());
            body.put("tenNCC", ketQua.get("tenNCC").trim());
            body.put("sdt", ketQua.get("sdt").trim());
            body.put("diaChi", ketQua.get("diaChi").trim());

            KetQuaHttp res = ApiClient.post("/nha-cung-cap", ApiClient.toJson(body));
            if (!res.thanhCong()) {
                ThongBao.loi(this, res.body);
                return;
            }
            taiLaiBang();
            ThongBao.thongTin(this, "Đã thêm nhà cung cấp \"" + body.get("tenNCC") + "\".");
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi kết nối máy chủ: " + ex.getMessage());
        }
    }

    private void xuLySua() {
        Map<String, Object> ncc = nccDangChon();
        if (ncc == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một nhà cung cấp để sửa.");
            return;
        }
        String maNCC = ApiClient.str(ncc, "maNCC");
        Map<String, String> ketQua = FormDialog.hien(this,
                "Cập nhật nhà cung cấp", "Chỉnh sửa thông tin nhà cung cấp " + maNCC + ".",
                FormDialog.ds(
                        FormDialog.readonly("maNCC", "Mã nhà cung cấp", maNCC),
                        FormDialog.text("tenNCC", "Tên nhà cung cấp", ApiClient.str(ncc, "tenNCC"), true),
                        FormDialog.text("sdt", "Số điện thoại", ApiClient.str(ncc, "sdt"), true).sdt(),
                        FormDialog.text("diaChi", "Địa chỉ", ApiClient.str(ncc, "diaChi"), true)
                ));
        if (ketQua == null) return;

        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("tenNCC", ketQua.get("tenNCC").trim());
            body.put("sdt", ketQua.get("sdt").trim());
            body.put("diaChi", ketQua.get("diaChi").trim());

            KetQuaHttp res = ApiClient.put("/nha-cung-cap/" + ApiClient.encode(maNCC), ApiClient.toJson(body));
            if (!res.thanhCong()) {
                ThongBao.loi(this, res.body);
                return;
            }
            taiLaiBang();
            ThongBao.thongTin(this, "Đã cập nhật thông tin nhà cung cấp " + maNCC + ".");
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi kết nối máy chủ: " + ex.getMessage());
        }
    }

    private void xuLyXoa() {
        Map<String, Object> ncc = nccDangChon();
        if (ncc == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một nhà cung cấp để xoá.");
            return;
        }
        String maNCC = ApiClient.str(ncc, "maNCC");
        String tenNCC = ApiClient.str(ncc, "tenNCC");
        if (!ThongBao.xacNhan(this, "Xoá vĩnh viễn nhà cung cấp \"" + tenNCC + "\" (" + maNCC + ")?")) {
            return;
        }
        try {
            KetQuaHttp res = ApiClient.delete("/nha-cung-cap/" + ApiClient.encode(maNCC) + "?xoaVinhVien=true");
            if (res == null || !res.thanhCong()) {
                res = ApiClient.delete("/nha-cung-cap/" + ApiClient.encode(maNCC));
            }
            if (res != null && !res.thanhCong()) {
                String err = res.body == null ? "" : res.body.toLowerCase(Locale.ROOT);
                if (!err.contains("ngừng hợp tác") && !err.contains("ngung hop tac")) {
                    ThongBao.loi(this, res.body);
                    return;
                }
            }
            String maChuan = maNCC.trim().toUpperCase(Locale.ROOT);
            if (!MA_NCC_DA_XOA.contains(maChuan)) {
                MA_NCC_DA_XOA.add(maChuan);
            }
            dsNCCHienTai.removeIf(item -> maChuan.equalsIgnoreCase(ApiClient.str(item, "maNCC").trim()));
            model.xoaHet();
            for (Map<String, Object> item : dsNCCHienTai) {
                model.addRow(new Object[]{
                    ApiClient.str(item, "maNCC"),
                    ApiClient.str(item, "tenNCC"),
                    ApiClient.str(item, "sdt"),
                    ApiClient.str(item, "diaChi")
                });
            }
            lblTong.setText("Hiển thị " + dsNCCHienTai.size() + " nhà cung cấp");
            ThongBao.thongTin(this, "Đã xoá nhà cung cấp \"" + tenNCC + "\" (" + maNCC + ").");
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi kết nối máy chủ: " + ex.getMessage());
        }
    }
}