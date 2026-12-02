package com.quanlykhov.admin;

import com.quanlykhov.common.constants.AppConstants;
import com.quanlykhov.common.util.ApiClient;
import com.quanlykhov.common.util.ApiClient.KetQuaHttp;
import com.quanlykhov.ui.model.NhanVien;
import com.quanlykhov.ui.session.PhienDangNhap;
import com.quanlykhov.ui.component.BangModel;
import com.quanlykhov.ui.component.FormDialog;
import com.quanlykhov.ui.component.PanelUtil;
import com.quanlykhov.ui.component.RoundedButton;
import com.quanlykhov.ui.component.ThongBao;
import com.quanlykhov.ui.component.TrangThaiRenderer;
import com.quanlykhov.ui.component.UiTheme;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Trang quan ly tai khoan nguoi dung, du lieu tai tu backend REST API.
 */
public class TaiKhoanPanel extends JPanel {

    private static final int COT_TRANG_THAI = 5;

    private List<Map<String, Object>> dsTaiKhoan = new ArrayList<Map<String, Object>>();
    private List<Map<String, Object>> dsVaiTro = new ArrayList<Map<String, Object>>();
    private List<Map<String, Object>> dsNhanVien = new ArrayList<Map<String, Object>>();

    private final JTextField txtTimKiem = PanelUtil.oTimKiem(220);
    private final JComboBox<String> cbVaiTro = new JComboBox<String>();
    private final JComboBox<String> cbTrangThai = new JComboBox<String>();
    private final JComboBox<String> cbSapXep = new JComboBox<String>();

    private final BangModel model = new BangModel(
            new String[]{"Mã TK", "Tên đăng nhập", "Mật khẩu", "Vai trò", "Nhân viên", "Trạng thái"}, 0);
    private final JTable bang = new JTable(model);
    private final JLabel lblTong = new JLabel();

    public TaiKhoanPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        khoiTaoGiaoDien();
        taiLaiBang();
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                taiLaiBang();
            }
        });
    }

    private void khoiTaoGiaoDien() {
        cbTrangThai.addItem("Tất cả trạng thái");
        for (String tt : AppConstants.TRANG_THAI_TAI_KHOAN) {
            cbTrangThai.addItem(tt);
        }
        cbSapXep.addItem("Mã TK (tăng dần)");
        cbSapXep.addItem("Tên đăng nhập (A-Z)");
        cbSapXep.addItem("Trạng thái");

        for (JComboBox<?> cb : new JComboBox<?>[]{cbVaiTro, cbTrangThai, cbSapXep}) {
            cb.setFont(UiTheme.FONT_BODY);
            cb.setBackground(java.awt.Color.WHITE);
            cb.setPreferredSize(new Dimension(cb == cbSapXep ? 180 : 170, 38));
        }

        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.getColumnModel().getColumn(COT_TRANG_THAI).setCellRenderer(new TrangThaiRenderer());
        bang.getColumnModel().getColumn(0).setPreferredWidth(70);
        bang.getColumnModel().getColumn(3).setPreferredWidth(140);
        bang.getColumnModel().getColumn(4).setPreferredWidth(150);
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
        bar.add(new JLabel("Vai trò:"));
        bar.add(cbVaiTro);
        bar.add(new JLabel("Trạng thái:"));
        bar.add(cbTrangThai);
        bar.add(new JLabel("Sắp xếp:"));
        bar.add(cbSapXep);

        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                taiLaiBang();
            }

            public void removeUpdate(DocumentEvent e) {
                taiLaiBang();
            }

            public void changedUpdate(DocumentEvent e) {
                taiLaiBang();
            }
        });
        cbVaiTro.addActionListener(e -> taiLaiBang());
        cbTrangThai.addActionListener(e -> taiLaiBang());
        cbSapXep.addActionListener(e -> taiLaiBang());
        return bar;
    }

    private JPanel taoThanhNut() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);

        RoundedButton btnThem = new RoundedButton("+ Thêm tài khoản", RoundedButton.Kieu.CHINH);
        RoundedButton btnSua = new RoundedButton("Sửa", RoundedButton.Kieu.PHU);
        RoundedButton btnXoa = new RoundedButton("Xoá", RoundedButton.Kieu.NGUY_HIEM);
        RoundedButton btnDoiMk = new RoundedButton("Đổi mật khẩu", RoundedButton.Kieu.PHU);
        RoundedButton btnKhoa = new RoundedButton("Khoá / Mở khoá", RoundedButton.Kieu.CANH_BAO);

        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnXoa.addActionListener(e -> xuLyXoa());
        btnDoiMk.addActionListener(e -> xuLyDoiMatKhau());
        btnKhoa.addActionListener(e -> xuLyKhoaMoKhoa());

        bar.add(btnThem);
        bar.add(btnSua);
        bar.add(btnXoa);
        bar.add(btnDoiMk);
        bar.add(btnKhoa);
        return bar;
    }

    private JPanel taoChanTrang() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel lblTongLocal = lblTong;
        lblTongLocal.setFont(UiTheme.FONT_SMALL);
        lblTongLocal.setForeground(UiTheme.TEXT_MUTED);
        p.add(lblTongLocal, BorderLayout.WEST);
        return p;
    }

    private void taiLaiBang() {
        try {
            KetQuaHttp resTK = ApiClient.get("/tai-khoan");
            dsTaiKhoan = resTK.thanhCong() ? toMapList(resTK.body) : new ArrayList<Map<String, Object>>();
            KetQuaHttp resVT = ApiClient.get("/vai-tro");
            dsVaiTro = resVT.thanhCong() ? toMapList(resVT.body) : new ArrayList<Map<String, Object>>();
            KetQuaHttp resNV = ApiClient.get("/employees");
            dsNhanVien = resNV.thanhCong() ? toMapList(resNV.body) : new ArrayList<Map<String, Object>>();
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi tải dữ liệu: " + ex.getMessage());
            return;
        }

        // refresh vai tro combo
        String vaiTroDangChon = cbVaiTro.getSelectedItem() == null ? null : cbVaiTro.getSelectedItem().toString();
        cbVaiTro.removeAllItems();
        cbVaiTro.addItem("Tất cả vai trò");
        for (Map<String, Object> vt : dsVaiTro) {
            cbVaiTro.addItem(ApiClient.str(vt, "maVT") + " - " + ApiClient.str(vt, "tenVT"));
        }
        if (vaiTroDangChon != null) {
            for (int i = 0; i < cbVaiTro.getItemCount(); i++) {
                if (vaiTroDangChon.equals(cbVaiTro.getItemAt(i))) {
                    cbVaiTro.setSelectedIndex(i);
                    break;
                }
            }
        }

        String tuKhoa = txtTimKiem.getText();
        String maVTLoc = maVaiTroDangChon();
        String ttLoc = cbTrangThai.getSelectedIndex() <= 0 ? null : (String) cbTrangThai.getSelectedItem();

        List<Map<String, Object>> ds = new ArrayList<Map<String, Object>>(dsTaiKhoan);
        ds.sort((a, b) -> sapXep(a, b));

        model.xoaHet();
        int dem = 0;
        for (Map<String, Object> tk : ds) {
            if (maVTLoc != null && !maVTLoc.equals(ApiClient.str(tk, "maVT"))) {
                continue;
            }
            if (ttLoc != null && !ttLoc.equals(ApiClient.str(tk, "trangThai"))) {
                continue;
            }
            String tenNhanVien = tenNhanVien(ApiClient.str(tk, "maNV"));
            boolean khop = com.quanlykhov.common.util.StringUtil.chua(ApiClient.str(tk, "tenDangNhap"), tuKhoa)
                    || com.quanlykhov.common.util.StringUtil.chua(tenNhanVien, tuKhoa);
            if (!khop) {
                continue;
            }
            model.addRow(new Object[]{
                    ApiClient.str(tk, "maTK"),
                    ApiClient.str(tk, "tenDangNhap"),
                    anMatKhau(ApiClient.str(tk, "matKhau")),
                    tenVaiTro(ApiClient.str(tk, "maVT")),
                    tenNhanVien,
                    ApiClient.str(tk, "trangThai")
            });
            dem++;
        }
        lblTong.setText("Hiển thị " + dem + " / " + dsTaiKhoan.size() + " tài khoản");
    }

    private int sapXep(Map<String, Object> a, Map<String, Object> b) {
        int kieu = cbSapXep.getSelectedIndex();
        if (kieu == 1) {
            return ApiClient.str(a, "tenDangNhap").compareToIgnoreCase(ApiClient.str(b, "tenDangNhap"));
        }
        if (kieu == 2) {
            return ApiClient.str(a, "trangThai").compareToIgnoreCase(ApiClient.str(b, "trangThai"));
        }
        return ApiClient.str(a, "maTK").compareTo(ApiClient.str(b, "maTK"));
    }

    private String maVaiTroDangChon() {
        int idx = cbVaiTro.getSelectedIndex();
        if (idx <= 0) {
            return null;
        }
        String item = (String) cbVaiTro.getSelectedItem();
        return item.substring(0, item.indexOf(" - "));
    }

    private String anMatKhau(String mk) {
        if (mk == null || mk.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(mk.length(), 8); i++) {
            sb.append("•");
        }
        return sb.toString();
    }

    private Map<String, Object> taiKhoanDangChon() {
        int row = bang.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String maTK = (String) model.getValueAt(row, 0);
        for (Map<String, Object> tk : dsTaiKhoan) {
            if (maTK.equals(ApiClient.str(tk, "maTK"))) {
                return tk;
            }
        }
        return null;
    }

    private String tenNhanVien(String maNV) {
        if (maNV == null || maNV.trim().isEmpty()) {
            return "(Chưa gán)";
        }
        for (Map<String, Object> nv : dsNhanVien) {
            if (maNV.equals(ApiClient.str(nv, "maNV"))) {
                String hoTen = ApiClient.str(nv, "hoTen");
                return hoTen.isEmpty() ? maNV : (maNV + " - " + hoTen);
            }
        }
        return maNV;
    }

    private String tenVaiTro(String maVT) {
        for (Map<String, Object> vt : dsVaiTro) {
            if (maVT != null && maVT.equals(ApiClient.str(vt, "maVT"))) {
                return ApiClient.str(vt, "tenVT");
            }
        }
        return maVT == null ? "" : maVT;
    }

    private LinkedHashMap<String, String> tuyChonVaiTro() {
        LinkedHashMap<String, String> map = new LinkedHashMap<String, String>();
        for (Map<String, Object> vt : dsVaiTro) {
            map.put(ApiClient.str(vt, "maVT"), ApiClient.str(vt, "maVT") + " - " + ApiClient.str(vt, "tenVT"));
        }
        return map;
    }

    /**
     * Tải lại danh sách vai trò từ backend để hộp thoại thêm/sửa tài khoản
     * luôn thấy được vai trò vừa được tạo ở trang Vai trò & Phân quyền.
     */
    private void napDanhSachVaiTro() {
        try {
            KetQuaHttp resVT = ApiClient.get("/vai-tro");
            if (resVT.thanhCong()) {
                dsVaiTro = toMapList(resVT.body);
            } else {
                ThongBao.canhBao(this, "Không tải được danh sách vai trò mới nhất (HTTP "
                        + resVT.status + "). Danh sách có thể chưa cập nhật.");
            }
        } catch (Exception ex) {
            ThongBao.canhBao(this, "Không tải được danh sách vai trò mới nhất: " + ex.getMessage());
        }
    }

    /**
     * Tải lại danh sách nhân viên từ backend để hộp thoại thêm/sửa tài khoản
     * luôn thấy được nhân viên vừa được tạo ở trang Quản lý nhân viên.
     */
    private void napDanhSachNhanVien() {
        try {
            KetQuaHttp resNV = ApiClient.get("/employees");
            if (resNV.thanhCong()) {
                dsNhanVien = toMapList(resNV.body);
            } else {
                ThongBao.canhBao(this, "Không tải được danh sách nhân viên mới nhất (HTTP "
                        + resNV.status + "). Danh sách có thể chưa cập nhật.");
            }
        } catch (Exception ex) {
            ThongBao.canhBao(this, "Không tải được danh sách nhân viên mới nhất: " + ex.getMessage());
        }
    }

    private LinkedHashMap<String, String> tuyChonNhanVien() {
        LinkedHashMap<String, String> map = new LinkedHashMap<String, String>();
        map.put("", "(Chưa gán nhân viên)");
        for (Map<String, Object> nv : dsNhanVien) {
            map.put(ApiClient.str(nv, "maNV"), ApiClient.str(nv, "maNV") + " - " + ApiClient.str(nv, "hoTen"));
        }
        return map;
    }

    private String sinhMaTaiKhoan() {
        int max = 0;
        for (Map<String, Object> tk : dsTaiKhoan) {
            String ma = ApiClient.str(tk, "maTK");
            String so = ma.replaceAll("[^0-9]", "");
            if (!so.isEmpty()) {
                try {
                    max = Math.max(max, Integer.parseInt(so));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "TK" + (max + 1);
    }

    private void xuLyThem() {
        napDanhSachVaiTro();
        napDanhSachNhanVien();
        LinkedHashMap<String, String> vaiTroOptions = tuyChonVaiTro();
        LinkedHashMap<String, String> nhanVienOptions = tuyChonNhanVien();
        LinkedHashMap<String, String> trangThaiOptions = FormDialog.options(
                AppConstants.TRANG_THAI_HOAT_DONG, AppConstants.TRANG_THAI_HOAT_DONG,
                AppConstants.TRANG_THAI_KHOA, AppConstants.TRANG_THAI_KHOA);

        Map<String, String> ketQua = FormDialog.hien(this,
                "Thêm tài khoản mới", "Tạo tài khoản đăng nhập và gán vai trò cho người dùng.",
                FormDialog.ds(
                        FormDialog.readonly("maTK", "Mã tài khoản", sinhMaTaiKhoan()),
                        FormDialog.text("tenDangNhap", "Tên đăng nhập", "", true),
                        FormDialog.password("matKhau", "Mật khẩu", "", true),
                        FormDialog.combo("maVT", "Vai trò", vaiTroOptions, "", true),
                        FormDialog.combo("maNV", "Nhân viên", nhanVienOptions, "", false),
                        FormDialog.combo("trangThai", "Trạng thái", trangThaiOptions,
                                AppConstants.TRANG_THAI_HOAT_DONG, true)));

        if (ketQua == null) {
            return;
        }
        String body = "{\"maTK\":\"" + escapeJson(ketQua.get("maTK")) + "\","
                + "\"tenDangNhap\":\"" + escapeJson(ketQua.get("tenDangNhap")) + "\","
                + "\"matKhau\":\"" + escapeJson(ketQua.get("matKhau")) + "\","
                + "\"trangThai\":\"" + escapeJson(ketQua.get("trangThai")) + "\","
                + "\"maVT\":\"" + escapeJson(ketQua.get("maVT")) + "\","
                + "\"maNV\":\"" + escapeJson(ketQua.get("maNV")) + "\"}";
        KetQuaHttp res; try { res = ApiClient.post("/tai-khoan", body); } catch (Exception ex) { ThongBao.loi(this, "L?i: " + ex.getMessage()); return; }
        if (!res.thanhCong()) {
            ThongBao.loi(this, res.body.isBlank() ? "Thêm tài khoản thất bại." : res.body);
            return;
        }
        taiLaiBang();
        ThongBao.thongTin(this, "Đã thêm tài khoản \"" + ketQua.get("tenDangNhap") + "\".");
    }

    private void xuLySua() {
        Map<String, Object> tk = taiKhoanDangChon();
        if (tk == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một tài khoản để sửa.");
            return;
        }
        napDanhSachVaiTro();
        napDanhSachNhanVien();
        LinkedHashMap<String, String> vaiTroOptions = tuyChonVaiTro();
        LinkedHashMap<String, String> nhanVienOptions = tuyChonNhanVien();
        LinkedHashMap<String, String> trangThaiOptions = FormDialog.options(
                AppConstants.TRANG_THAI_HOAT_DONG, AppConstants.TRANG_THAI_HOAT_DONG,
                AppConstants.TRANG_THAI_KHOA, AppConstants.TRANG_THAI_KHOA);

        Map<String, String> ketQua = FormDialog.hien(this,
                "Cập nhật tài khoản", "Chỉnh sửa thông tin và phân quyền cho tài khoản.",
                FormDialog.ds(
                        FormDialog.readonly("maTK", "Mã tài khoản", ApiClient.str(tk, "maTK")),
                        FormDialog.text("tenDangNhap", "Tên đăng nhập", ApiClient.str(tk, "tenDangNhap"), true),
                        FormDialog.password("matKhau", "Mật khẩu", ApiClient.str(tk, "matKhau"), true),
                        FormDialog.combo("maVT", "Vai trò", vaiTroOptions, ApiClient.str(tk, "maVT"), true),
                        FormDialog.combo("maNV", "Nhân viên", nhanVienOptions, ApiClient.str(tk, "maNV"), false),
                        FormDialog.combo("trangThai", "Trạng thái", trangThaiOptions,
                                ApiClient.str(tk, "trangThai"), true)));

        if (ketQua == null) {
            return;
        }
        String maTK = ApiClient.str(tk, "maTK");
        String body = "{\"maTK\":\"" + escapeJson(maTK) + "\","
                + "\"tenDangNhap\":\"" + escapeJson(ketQua.get("tenDangNhap")) + "\","
                + "\"matKhau\":\"" + escapeJson(ketQua.get("matKhau")) + "\","
                + "\"trangThai\":\"" + escapeJson(ketQua.get("trangThai")) + "\","
                + "\"maVT\":\"" + escapeJson(ketQua.get("maVT")) + "\","
                + "\"maNV\":\"" + escapeJson(ketQua.get("maNV")) + "\"}";
        KetQuaHttp res; try { res = ApiClient.put("/tai-khoan/" + ApiClient.encode(maTK), body); } catch (Exception ex) { ThongBao.loi(this, "L?i: " + ex.getMessage()); return; }
        if (!res.thanhCong()) {
            ThongBao.loi(this, res.body.isBlank() ? "Cập nhật tài khoản thất bại." : res.body);
            return;
        }
        taiLaiBang();
        ThongBao.thongTin(this, "Đã cập nhật tài khoản.");
    }

    private void xuLyXoa() {
        Map<String, Object> tk = taiKhoanDangChon();
        if (tk == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một tài khoản để xoá.");
            return;
        }
        if (ApiClient.str(tk, "tenDangNhap").equals(PhienDangNhap.getInstance().getTenDangNhap())) {
            ThongBao.canhBao(this, "Không thể xoá tài khoản đang đăng nhập.");
            return;
        }
        if (!ThongBao.xacNhan(this, "Bạn có chắc chắn muốn xoá tài khoản \"" + ApiClient.str(tk, "tenDangNhap") + "\"?")) {
            return;
        }
        KetQuaHttp res; try { res = ApiClient.delete("/tai-khoan/" + ApiClient.encode(ApiClient.str(tk, "maTK"))); } catch (Exception ex) { ThongBao.loi(this, "L?i: " + ex.getMessage()); return; }
        if (!res.thanhCong()) {
            ThongBao.loi(this, res.body.isBlank() ? "Xoá tài khoản thất bại." : res.body);
            return;
        }
        taiLaiBang();
        ThongBao.thongTin(this, "Đã xoá tài khoản.");
    }

    private void xuLyDoiMatKhau() {
        Map<String, Object> tk = taiKhoanDangChon();
        if (tk == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một tài khoản để đổi mật khẩu.");
            return;
        }
        while (true) {
            Map<String, String> ketQua = FormDialog.hien(this,
                    "Đổi mật khẩu", "Đổi mật khẩu cho tài khoản \"" + ApiClient.str(tk, "tenDangNhap") + "\".",
                    FormDialog.ds(
                            FormDialog.password("mk1", "Mật khẩu mới", "", true),
                            FormDialog.password("mk2", "Nhập lại mật khẩu", "", true)));
            if (ketQua == null) {
                return;
            }
            if (!ketQua.get("mk1").equals(ketQua.get("mk2"))) {
                ThongBao.loi(this, "Mật khẩu nhập lại không khớp. Vui lòng thử lại.");
                continue;
            }
            String body = "{\"maTK\":\"" + escapeJson(ApiClient.str(tk, "maTK")) + "\","
                    + "\"tenDangNhap\":\"" + escapeJson(ApiClient.str(tk, "tenDangNhap")) + "\","
                    + "\"matKhau\":\"" + escapeJson(ketQua.get("mk1")) + "\","
                    + "\"trangThai\":\"" + escapeJson(ApiClient.str(tk, "trangThai")) + "\","
                    + "\"maVT\":\"" + escapeJson(ApiClient.str(tk, "maVT")) + "\","
                    + "\"maNV\":\"" + escapeJson(ApiClient.str(tk, "maNV")) + "\"}";
            KetQuaHttp res; try { res = ApiClient.put("/tai-khoan/" + ApiClient.encode(ApiClient.str(tk, "maTK")), body); } catch (Exception ex) { ThongBao.loi(this, "L?i: " + ex.getMessage()); return; }
            if (!res.thanhCong()) {
                ThongBao.loi(this, res.body.isBlank() ? "Đổi mật khẩu thất bại." : res.body);
                return;
            }
            taiLaiBang();
            ThongBao.thongTin(this, "Đã đổi mật khẩu thành công.");
            return;
        }
    }

    private void xuLyKhoaMoKhoa() {
        Map<String, Object> tk = taiKhoanDangChon();
        if (tk == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một tài khoản.");
            return;
        }
        if (ApiClient.str(tk, "tenDangNhap").equals(PhienDangNhap.getInstance().getTenDangNhap())) {
            ThongBao.canhBao(this, "Không thể tự khoá tài khoản đang đăng nhập.");
            return;
        }
        boolean dangHoatDong = AppConstants.TRANG_THAI_HOAT_DONG.equals(ApiClient.str(tk, "trangThai"));
        String hanhDong = dangHoatDong ? "khoá" : "mở khoá";
        if (!ThongBao.xacNhan(this, "Bạn có muốn " + hanhDong + " tài khoản \""
                + ApiClient.str(tk, "tenDangNhap") + "\"?")) {
            return;
        }
        String endpoint = dangHoatDong ? "/khoa" : "/mo-khoa";
        KetQuaHttp res; try { res = ApiClient.put("/tai-khoan/" + ApiClient.encode(ApiClient.str(tk, "maTK")) + endpoint, ""); } catch (Exception ex) { ThongBao.loi(this, "L?i: " + ex.getMessage()); return; }
        if (!res.thanhCong()) {
            ThongBao.loi(this, res.body.isBlank() ? ("Thao tác " + hanhDong + " thất bại.") : res.body);
            return;
        }
        taiLaiBang();
        ThongBao.thongTin(this, "Đã " + hanhDong + " tài khoản.");
    }

    private String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private List<Map<String, Object>> toMapList(String json) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        for (Object item : ApiClient.parseArray(json)) {
            list.add((Map<String, Object>) item);
        }
        return list;
    }
}
