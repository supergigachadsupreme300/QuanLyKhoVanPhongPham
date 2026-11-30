package com.quanlykhov.admin;

import com.quanlykhov.common.constants.AppConstants;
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
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;

/**
 * Trang quan ly vai tro va phan quyen chuc nang theo vai tro.
 * Du lieu duoc tai tu backend REST API.
 */
public class VaiTroPanel extends JPanel {

    private List<Map<String, Object>> dsVaiTro = new ArrayList<Map<String, Object>>();
    private List<Map<String, Object>> dsTaiKhoan = new ArrayList<Map<String, Object>>();

    private final BangModel model = new BangModel(
            new String[]{"Mã VT", "Tên vai trò", "Mô tả", "Số tài khoản"}, 0);
    private final JTable bang = new JTable(model);

    private final Map<String, JCheckBox> oQuyen = new LinkedHashMap<String, JCheckBox>();
    private final JLabel lblVaiTroDangChon = new JLabel("Chưa chọn vai trò");
    private final RoundedButton btnLuuQuyen = new RoundedButton("Lưu phân quyền", RoundedButton.Kieu.THANH_CONG);

    public VaiTroPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        khoiTaoGiaoDien();
        taiLaiBang();
    }

    private void khoiTaoGiaoDien() {
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.getColumnModel().getColumn(0).setPreferredWidth(70);
        bang.getColumnModel().getColumn(1).setPreferredWidth(150);
        bang.getColumnModel().getColumn(2).setPreferredWidth(420);
        bang.getColumnModel().getColumn(3).setPreferredWidth(90);
        bang.getSelectionModel().addListSelectionListener(this::khiChonDong);
        bang.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    xuLySua();
                }
            }
        });

        JPanel cardBang = new JPanel(new BorderLayout(0, 12));
        cardBang.setBackground(UiTheme.CARD);
        cardBang.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        cardBang.add(taoThanhNut(), BorderLayout.NORTH);
        cardBang.add(PanelUtil.bocBang(bang), BorderLayout.CENTER);

        add(cardBang, BorderLayout.CENTER);
        add(taoThePhanQuyen(), BorderLayout.SOUTH);
    }

    private JPanel taoThanhNut() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        RoundedButton btnThem = new RoundedButton("+ Thêm vai trò", RoundedButton.Kieu.CHINH);
        RoundedButton btnSua = new RoundedButton("Sửa", RoundedButton.Kieu.PHU);
        RoundedButton btnXoa = new RoundedButton("Xoá", RoundedButton.Kieu.NGUY_HIEM);
        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnXoa.addActionListener(e -> xuLyXoa());
        bar.add(btnThem);
        bar.add(btnSua);
        bar.add(btnXoa);
        return bar;
    }

    private JPanel taoThePhanQuyen() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(UiTheme.CARD);
        card.setPreferredSize(new Dimension(0, 236));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JLabel tieuDe = new JLabel("Phân quyền chức năng theo vai trò");
        tieuDe.setFont(UiTheme.FONT_HEADING);
        tieuDe.setForeground(UiTheme.TEXT);
        lblVaiTroDangChon.setFont(UiTheme.FONT_BOLD);
        lblVaiTroDangChon.setForeground(UiTheme.PRIMARY);
        head.add(tieuDe, BorderLayout.WEST);
        head.add(lblVaiTroDangChon, BorderLayout.EAST);

        JPanel luoiQuyen = new JPanel(new GridLayout(0, 3, 8, 8));
        luoiQuyen.setOpaque(false);
        LinkedHashMap<String, String> cacQuyen = new LinkedHashMap<String, String>();
        cacQuyen.put("tongquan", "Tổng quan");
        cacQuyen.put("taikhoan", "Quản lý tài khoản");
        cacQuyen.put("nhanvien", "Quản lý nhân viên");
        cacQuyen.put("vaitro", "Vai trò & Phân quyền");
        cacQuyen.put("sanpham", "Quản lý sản phẩm");
        cacQuyen.put("nhacungcap", "Quản lý nhà cung cấp");
        cacQuyen.put("nhanvienkho", "Nhân viên kho");
        cacQuyen.put("thongke", "Thống kê nhập kho");
        for (Map.Entry<String, String> entry : cacQuyen.entrySet()) {
            JCheckBox cb = new JCheckBox(entry.getValue());
            cb.setFont(UiTheme.FONT_BODY);
            cb.setOpaque(false);
            cb.setForeground(UiTheme.TEXT);
            cb.setEnabled(false);
            oQuyen.put(entry.getKey(), cb);
            luoiQuyen.add(cb);
        }

        JPanel giua = new JPanel(new BorderLayout());
        giua.setOpaque(false);
        giua.add(luoiQuyen, BorderLayout.NORTH);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JLabel ghiChu = new JLabel("Ghi chú: ma trận phân quyền lưu ở tầng giao diện (demo).");
        ghiChu.setFont(UiTheme.FONT_SMALL);
        ghiChu.setForeground(UiTheme.TEXT_MUTED);
        btnLuuQuyen.setEnabled(false);
        btnLuuQuyen.addActionListener(e -> xuLyLuuQuyen());
        footer.add(ghiChu);
        footer.add(btnLuuQuyen);

        card.add(head, BorderLayout.NORTH);
        card.add(giua, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void taiLaiBang() {
        KetQuaHttp resVT; KetQuaHttp resTK; try { resVT = ApiClient.get("/vai-tro"); resTK = ApiClient.get("/tai-khoan"); } catch (Exception ex) { ThongBao.loi(this, "L?i t?i d? li?u: " + ex.getMessage()); return; } dsVaiTro = resVT.thanhCong() ? toMapList(resVT.body) : new ArrayList<Map<String, Object>>(); dsTaiKhoan = resTK.thanhCong() ? toMapList(resTK.body) : new ArrayList<Map<String, Object>>();

        Map<String, Object> dangChon = vaiTroDangChon();
        String maDangChon = dangChon == null ? null : ApiClient.str(dangChon, "maVT");

        model.xoaHet();
        for (Map<String, Object> vt : dsVaiTro) {
            String maVT = ApiClient.str(vt, "maVT");
            int dem = 0;
            for (Map<String, Object> tk : dsTaiKhoan) {
                if (maVT.equals(ApiClient.str(tk, "maVT"))) {
                    dem++;
                }
            }
            model.addRow(new Object[]{
                    maVT,
                    ApiClient.str(vt, "tenVT"),
                    ApiClient.str(vt, "moTa"),
                    dem
            });
        }
        if (maDangChon != null) {
            for (int i = 0; i < model.getRowCount(); i++) {
                if (maDangChon.equals(model.getValueAt(i, 0))) {
                    bang.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }

    private void khiChonDong(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) {
            return;
        }
        Map<String, Object> vt = vaiTroDangChon();
        boolean co = vt != null;
        btnLuuQuyen.setEnabled(co);
        for (JCheckBox cb : oQuyen.values()) {
            cb.setEnabled(co);
        }
        if (!co) {
            lblVaiTroDangChon.setText("Chưa chọn vai trò");
            for (JCheckBox cb : oQuyen.values()) {
                cb.setSelected(false);
            }
            return;
        }
        lblVaiTroDangChon.setText(ApiClient.str(vt, "maVT") + " - " + ApiClient.str(vt, "tenVT"));
        Set<String> quyen = new LinkedHashSet<String>();
        String q = ApiClient.str(vt, "quyen");
        if (!q.isEmpty()) {
            for (String p : q.split(",")) {
                String t = p.trim();
                if (!t.isEmpty()) {
                    quyen.add(t);
                }
            }
        }
        for (Map.Entry<String, JCheckBox> entry : oQuyen.entrySet()) {
            entry.getValue().setSelected(quyen.contains(entry.getKey()));
        }
    }

    private Map<String, Object> vaiTroDangChon() {
        int row = bang.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String maVT = (String) model.getValueAt(row, 0);
        for (Map<String, Object> vt : dsVaiTro) {
            if (maVT.equals(ApiClient.str(vt, "maVT"))) {
                return vt;
            }
        }
        return null;
    }

    private String sinhMaVaiTro() {
        int max = 0;
        for (Map<String, Object> vt : dsVaiTro) {
            String ma = ApiClient.str(vt, "maVT");
            String so = ma.replaceAll("[^0-9]", "");
            if (!so.isEmpty()) {
                try {
                    max = Math.max(max, Integer.parseInt(so));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "VT" + (max + 1);
    }

    private void xuLyThem() {
        Map<String, String> ketQua = FormDialog.hien(this,
                "Thêm vai trò", "Tạo vai trò mới cho hệ thống.",
                FormDialog.ds(
                        FormDialog.readonly("maVT", "Mã vai trò", sinhMaVaiTro()),
                        FormDialog.text("tenVT", "Tên vai trò", "", true),
                        FormDialog.area("moTa", "Mô tả", "")));
        if (ketQua == null) {
            return;
        }
        String body = "{\"maVT\":\"" + escapeJson(ketQua.get("maVT")) + "\","
                + "\"tenVT\":\"" + escapeJson(ketQua.get("tenVT")) + "\","
                + "\"moTa\":\"" + escapeJson(ketQua.get("moTa")) + "\","
                + "\"quyen\":\"\"}";
        KetQuaHttp res; try { res = ApiClient.post("/vai-tro", body); } catch (Exception ex) { ThongBao.loi(this, "L?i: " + ex.getMessage()); return; }
        if (!res.thanhCong()) {
            ThongBao.loi(this, res.body.isBlank() ? "Thêm vai trò thất bại." : res.body);
            return;
        }
        taiLaiBang();
        ThongBao.thongTin(this, "Đã thêm vai trò \"" + ketQua.get("tenVT") + "\".");
    }

    private void xuLySua() {
        Map<String, Object> vt = vaiTroDangChon();
        if (vt == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một vai trò để sửa.");
            return;
        }
        Map<String, String> ketQua = FormDialog.hien(this,
                "Cập nhật vai trò", "Chỉnh sửa thông tin vai trò.",
                FormDialog.ds(
                        FormDialog.readonly("maVT", "Mã vai trò", ApiClient.str(vt, "maVT")),
                        FormDialog.text("tenVT", "Tên vai trò", ApiClient.str(vt, "tenVT"), true),
                        FormDialog.area("moTa", "Mô tả", ApiClient.str(vt, "moTa"))));
        if (ketQua == null) {
            return;
        }
        String maVT = ApiClient.str(vt, "maVT");
        String body = "{\"maVT\":\"" + escapeJson(maVT) + "\","
                + "\"tenVT\":\"" + escapeJson(ketQua.get("tenVT")) + "\","
                + "\"moTa\":\"" + escapeJson(ketQua.get("moTa")) + "\","
                + "\"quyen\":\"" + escapeJson(ApiClient.str(vt, "quyen")) + "\"}";
        KetQuaHttp res; try { res = ApiClient.put("/vai-tro/" + ApiClient.encode(maVT), body); } catch (Exception ex) { ThongBao.loi(this, "L?i: " + ex.getMessage()); return; }
        if (!res.thanhCong()) {
            ThongBao.loi(this, res.body.isBlank() ? "Cập nhật vai trò thất bại." : res.body);
            return;
        }
        taiLaiBang();
        ThongBao.thongTin(this, "Đã cập nhật vai trò.");
    }

    private void xuLyXoa() {
        Map<String, Object> vt = vaiTroDangChon();
        if (vt == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một vai trò để xoá.");
            return;
        }
        String maVT = ApiClient.str(vt, "maVT");
        if (!ThongBao.xacNhan(this, "Bạn có chắc chắn muốn xoá vai trò \"" + ApiClient.str(vt, "tenVT") + "\"?")) {
            return;
        }
        KetQuaHttp res; try { res = ApiClient.delete("/vai-tro/" + ApiClient.encode(maVT)); } catch (Exception ex) { ThongBao.loi(this, "L?i: " + ex.getMessage()); return; }
        if (!res.thanhCong()) {
            ThongBao.loi(this, res.body.isBlank() ? "Xoá vai trò thất bại." : res.body);
            return;
        }
        taiLaiBang();
        ThongBao.thongTin(this, "Đã xoá vai trò.");
    }

    private void xuLyLuuQuyen() {
        Map<String, Object> vt = vaiTroDangChon();
        if (vt == null) {
            return;
        }
        Set<String> quyen = new LinkedHashSet<String>();
        for (Map.Entry<String, JCheckBox> entry : oQuyen.entrySet()) {
            if (entry.getValue().isSelected()) {
                quyen.add(entry.getKey());
            }
        }
        StringBuilder sb = new StringBuilder();
        for (String p : quyen) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(p);
        }
        String maVT = ApiClient.str(vt, "maVT");
        String body = "{\"maVT\":\"" + escapeJson(maVT) + "\","
                + "\"tenVT\":\"" + escapeJson(ApiClient.str(vt, "tenVT")) + "\","
                + "\"moTa\":\"" + escapeJson(ApiClient.str(vt, "moTa")) + "\","
                + "\"quyen\":\"" + escapeJson(sb.toString()) + "\"}";
        try {
            KetQuaHttp res = ApiClient.put("/vai-tro/" + ApiClient.encode(maVT), body);
            if (!res.thanhCong()) {
                ThongBao.loi(this, res.body.isBlank() ? "Lưu phân quyền thất bại." : res.body);
                return;
            }
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi: " + ex.getMessage());
            return;
        }
        taiLaiBang();
        ThongBao.thongTin(this, "Đã lưu phân quyền cho vai trò \"" + ApiClient.str(vt, "tenVT") + "\".");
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
