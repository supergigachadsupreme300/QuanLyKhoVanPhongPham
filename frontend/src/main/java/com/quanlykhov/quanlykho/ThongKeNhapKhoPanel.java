package com.quanlykhov.quanlykho;

import com.quanlykhov.common.util.ApiClient;
import com.quanlykhov.common.util.ApiClient.KetQuaHttp;
import com.quanlykhov.ui.component.BangModel;
import com.quanlykhov.ui.component.PanelUtil;
import com.quanlykhov.ui.component.RoundedButton;
import com.quanlykhov.ui.component.ThongBao;
import com.quanlykhov.ui.component.UiTheme;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.net.URI;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

/**
 * Trang xem, thong ke lich su nhap kho theo thang/nam va In/Luu tru phieu nhap HTML (B4).
 */
public class ThongKeNhapKhoPanel extends JPanel {

    private final JComboBox<String> cbNam = new JComboBox<>();
    private final JComboBox<String> cbThang = new JComboBox<>();

    private final JLabel lblSoPhieu = new JLabel("0");
    private final JLabel lblTongTien = new JLabel("0 đ");
    private final JLabel lblSLThucNhap = new JLabel("0");
    private final JLabel lblChenhLech = new JLabel("0");

    private final BangModel modelLichSu = new BangModel(
            new String[]{"Mã PN", "Ngày nhập", "Nhà cung cấp", "Nhân viên lập", "Số mặt hàng", "Tổng tiền", "Trạng thái", "Ghi chú"}, 0);
    private final JTable bangLichSu = new JTable(modelLichSu);

    private final BangModel modelTheoNCC = new BangModel(
            new String[]{"Mã NCC", "Tên nhà cung cấp", "Số phiếu nhập", "Tổng SL thực nhập", "Tổng tiền nhập"}, 0);
    private final JTable bangTheoNCC = new JTable(modelTheoNCC);

    private final BangModel modelTheoSP = new BangModel(
            new String[]{"Mã SP", "Tên sản phẩm", "ĐVT", "Tổng SL chứng từ", "Tổng SL thực nhập", "Tổng tiền nhập"}, 0);
    private final JTable bangTheoSP = new JTable(modelTheoSP);

    private List<Map<String, Object>> dsPhieuHienTai = new ArrayList<>();

    public ThongKeNhapKhoPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        khoiTaoGiaoDien();
        taiDuLieuBaoCao();
    }

    private void khoiTaoGiaoDien() {
        cbNam.addItem("2026");
        cbNam.addItem("2025");
        cbNam.addItem("2024");

        cbThang.addItem("Cả năm (Tất cả tháng)");
        for (int m = 1; m <= 12; m++) {
            cbThang.addItem("Tháng " + m);
        }

        for (JComboBox<?> cb : new JComboBox<?>[]{cbNam, cbThang}) {
            cb.setFont(UiTheme.FONT_BODY);
            cb.setBackground(Color.WHITE);
            cb.setPreferredSize(new Dimension(190, 38));
        }

        // Thanh loc + Nut In phieu
        JPanel thanhCongCu = new JPanel(new BorderLayout());
        thanhCongCu.setBackground(UiTheme.CARD);
        thanhCongCu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        JPanel benTrai = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        benTrai.setOpaque(false);
        benTrai.add(new JLabel("Năm:"));
        benTrai.add(cbNam);
        benTrai.add(new JLabel("Tháng:"));
        benTrai.add(cbThang);
        RoundedButton btnThongKe = new RoundedButton("Xem thống kê", RoundedButton.Kieu.CHINH);
        btnThongKe.addActionListener(e -> {
            taiDuLieuBaoCao();
            Object namObj = cbNam.getSelectedItem();
            String nam = namObj != null ? namObj.toString() : "2026";
            String ky = cbThang.getSelectedIndex() > 0 ? ("Tháng " + cbThang.getSelectedIndex() + "/" + nam) : ("Cả năm " + nam);
            ThongBao.thongTin(this, "Đã cập nhật thống kê nhập kho cho " + ky + ".");
        });
        benTrai.add(btnThongKe);

        JPanel benPhai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        benPhai.setOpaque(false);
        RoundedButton btnInPhieu = new RoundedButton("In & Lưu trữ phiếu nhập (HTML)", RoundedButton.Kieu.PHU);
        btnInPhieu.addActionListener(e -> xuLyInPhieuNhap());
        benPhai.add(btnInPhieu);

        thanhCongCu.add(benTrai, BorderLayout.WEST);
        thanhCongCu.add(benPhai, BorderLayout.EAST);

        // 4 the chi so tong hop
        JPanel luoiThe = new JPanel(new GridLayout(1, 4, 14, 0));
        luoiThe.setOpaque(false);
        luoiThe.add(taoTheThongKe("Tổng số phiếu hoàn thành", lblSoPhieu, UiTheme.PRIMARY));
        luoiThe.add(taoTheThongKe("Tổng chi phí nhập kho", lblTongTien, new Color(0x16, 0x80, 0x3D)));
        luoiThe.add(taoTheThongKe("Tổng SL hàng thực nhập", lblSLThucNhap, new Color(0xB4, 0x53, 0x09)));
        luoiThe.add(taoTheThongKe("Chênh lệch (Thực nhập - Chứng từ)", lblChenhLech, new Color(0x6D, 0x28, 0xD9)));

        JPanel khuTren = new JPanel(new BorderLayout(0, 14));
        khuTren.setOpaque(false);
        khuTren.add(thanhCongCu, BorderLayout.NORTH);
        khuTren.add(luoiThe, BorderLayout.CENTER);

        // Tab chi tiet: Lich su phieu nhap | Thong ke theo NCC | Thong ke theo San pham
        bangLichSu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bangLichSu.getColumnModel().getColumn(0).setPreferredWidth(70);
        bangLichSu.getColumnModel().getColumn(1).setPreferredWidth(135);
        bangLichSu.getColumnModel().getColumn(2).setPreferredWidth(190);
        bangLichSu.getColumnModel().getColumn(5).setPreferredWidth(120);
        bangLichSu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    xuLyInPhieuNhap();
                }
            }
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UiTheme.FONT_BOLD);
        tabs.addTab("Lịch sử phiếu nhập kho (Chọn phiếu để In/Lưu HTML)", bocCardBang(bangLichSu));
        tabs.addTab("Thống kê theo Nhà cung cấp", bocCardBang(bangTheoNCC));
        tabs.addTab("Thống kê theo Sản phẩm nhập", bocCardBang(bangTheoSP));

        cbNam.addActionListener(e -> taiDuLieuBaoCao());
        cbThang.addActionListener(e -> taiDuLieuBaoCao());

        add(khuTren, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel taoTheThongKe(String tieuDe, JLabel lblGiaTri, Color mauNhan) {
        JPanel card = new JPanel();
        card.setBackground(UiTheme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel lblTitle = new JLabel(tieuDe);
        lblTitle.setFont(UiTheme.FONT_SMALL);
        lblTitle.setForeground(UiTheme.TEXT_MUTED);

        lblGiaTri.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblGiaTri.setForeground(mauNhan);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(6));
        card.add(lblGiaTri);
        return card;
    }

    private JPanel bocCardBang(JTable table) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UiTheme.CARD);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(PanelUtil.bocBang(table), BorderLayout.CENTER);
        return p;
    }

    private boolean khopNamThang(String ngayRaw, String nam, int idxThang) {
        String chuan = ngayRaw == null ? "" : ngayRaw.replace("T", " ").trim();
        if (chuan.isEmpty()) return idxThang <= 0;

        String namPhieu = "";
        String thangPhieu = "";
        if (chuan.length() >= 7 && chuan.charAt(4) == '-') {
            namPhieu = chuan.substring(0, 4);
            thangPhieu = chuan.substring(5, 7);
        } else if (chuan.length() >= 10 && chuan.charAt(2) == '/' && chuan.charAt(5) == '/') {
            namPhieu = chuan.substring(6, 10);
            thangPhieu = chuan.substring(3, 5);
        }

        if (nam != null && !nam.isEmpty() && !namPhieu.isEmpty() && !namPhieu.equals(nam)) {
            return false;
        }
        if (idxThang > 0) {
            String thangCanLoc = String.format(Locale.ROOT, "%02d", idxThang);
            return thangCanLoc.equals(thangPhieu);
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    private void taiDuLieuBaoCao() {
        Object namObj = cbNam.getSelectedItem();
        String nam = namObj != null ? namObj.toString().trim() : "2026";
        int idxThang = cbThang.getSelectedIndex();
        String paramThang = idxThang > 0 ? "&thang=" + idxThang : "";

        try {
            KetQuaHttp resLS = ApiClient.get("/phieu-nhap/lich-su?nam=" + ApiClient.encode(nam) + paramThang);
            List<Map<String, Object>> tatCaPhieuHopLe = new ArrayList<>();
            modelLichSu.xoaHet();

            if (resLS != null && resLS.thanhCong() && resLS.body != null) {
                List<?> dsPhieu = ApiClient.parseArray(resLS.body);
                if (dsPhieu != null) {
                    for (Object item : dsPhieu) {
                        if (!(item instanceof Map)) continue;
                        Map<String, Object> pn = new LinkedHashMap<>((Map<String, Object>) item);
                        if (khopNamThang(ApiClient.str(pn, "ngayNhap"), nam, idxThang)) {
                            tatCaPhieuHopLe.add(pn);
                        }
                    }
                }
            }

            // Ghep cac phieu nhap tao/sua ben NhanVienKhoPanel (tranh trung maPN) theo dung nam/thang
            int soPhieuPhien = 0;
            int slChungTuPhien = 0;
            int slThucNhapPhien = 0;
            BigDecimal tienPhien = BigDecimal.ZERO;
            List<Map<String, Object>> phieuPhienHopLe = new ArrayList<>();

            for (Map<String, Object> pNhap : NhanVienKhoPanel.layDanhSachPhieuNhap()) {
                String ngayLap = ApiClient.str(pNhap, "ngayLap");
                if (!khopNamThang(ngayLap, nam, idxThang)) {
                    continue;
                }

                String maP = ApiClient.str(pNhap, "maPhieu");
                boolean daCo = false;
                for (Map<String, Object> daTonTai : tatCaPhieuHopLe) {
                    if (maP.equalsIgnoreCase(ApiClient.str(daTonTai, "maPN"))
                            || maP.equalsIgnoreCase(ApiClient.str(daTonTai, "maPhieu"))) {
                        daCo = true;
                        break;
                    }
                }
                if (!daCo) {
                    int slCT = ApiClient.num(pNhap, "slChungTu");
                    int slTT = ApiClient.num(pNhap, "slThucTe");
                    BigDecimal gia = ApiClient.dec(pNhap, "donGia");
                    BigDecimal thanhTien = gia.multiply(BigDecimal.valueOf(slTT));

                    String maNCCP = ApiClient.str(pNhap, "maNCC").trim();
                    String tenNCCP = ApiClient.str(pNhap, "tenNCC").trim();
                    if (!maNCCP.isEmpty() && (tenNCCP.isEmpty() || tenNCCP.equalsIgnoreCase(maNCCP))) {
                        String tenTraDuoc = traTenNccTuApi(maNCCP);
                        if (!tenTraDuoc.isEmpty()) tenNCCP = tenTraDuoc;
                    }

                    String maNVP = ApiClient.str(pNhap, "maNV").trim();
                    String hoTenNVP = ApiClient.str(pNhap, "hoTenNV").trim();
                    String tenNVP = ApiClient.str(pNhap, "tenNV").trim();

                    int idxGach = tenNVP.indexOf(" - ");
                    if (idxGach > 0) {
                        if (maNVP.isEmpty()) maNVP = tenNVP.substring(0, idxGach).trim();
                        if (hoTenNVP.isEmpty()) hoTenNVP = tenNVP.substring(idxGach + 3).trim();
                    } else if (hoTenNVP.isEmpty() && !tenNVP.isEmpty()) {
                        hoTenNVP = tenNVP;
                    }

                    if (!maNVP.isEmpty() && (hoTenNVP.isEmpty() || hoTenNVP.equalsIgnoreCase(maNVP))) {
                        String tenNvTraDuoc = traTenNvTuApi(maNVP);
                        if (!tenNvTraDuoc.isEmpty()) hoTenNVP = tenNvTraDuoc;
                    }

                    Map<String, Object> dongMoi = new LinkedHashMap<>();
                    dongMoi.put("maPN", maP);
                    dongMoi.put("ngayNhap", ngayLap);
                    dongMoi.put("maNCC", maNCCP);
                    dongMoi.put("tenNCC", tenNCCP);
                    dongMoi.put("maNV", maNVP);
                    dongMoi.put("hoTenNV", hoTenNVP);
                    dongMoi.put("maSP", ApiClient.str(pNhap, "maSP"));
                    dongMoi.put("tenSP", ApiClient.str(pNhap, "tenSP"));
                    dongMoi.put("donViTinh", ApiClient.str(pNhap, "donViTinh"));
                    dongMoi.put("soMatHang", 1);
                    dongMoi.put("slTheoChungTu", slCT);
                    dongMoi.put("slThucNhap", slTT);
                    dongMoi.put("giaNhap", gia);
                    dongMoi.put("tongTien", thanhTien);
                    dongMoi.put("trangThai", "Hoàn thành");
                    dongMoi.put("ghiChu", ApiClient.str(pNhap, "ghiChu"));

                    tatCaPhieuHopLe.add(dongMoi);
                    phieuPhienHopLe.add(dongMoi);
                    soPhieuPhien++;
                    slChungTuPhien += slCT;
                    slThucNhapPhien += slTT;
                    tienPhien = tienPhien.add(thanhTien);
                }
            }

            tatCaPhieuHopLe.sort((a, b) -> ApiClient.str(b, "ngayNhap").compareToIgnoreCase(ApiClient.str(a, "ngayNhap")));
            dsPhieuHienTai = tatCaPhieuHopLe;

            for (Map<String, Object> pn : dsPhieuHienTai) {
                String ngay = ApiClient.str(pn, "ngayNhap").replace("T", " ");
                if (ngay.length() > 16) ngay = ngay.substring(0, 16);
                String ncc = dinhDangNccHienThi(pn);
                String nv = dinhDangNvHienThi(pn);
                modelLichSu.addRow(new Object[]{
                    ApiClient.str(pn, "maPN"),
                    ngay,
                    ncc,
                    nv,
                    ApiClient.num(pn, "soMatHang"),
                    dinhDangTien(ApiClient.dec(pn, "tongTien")),
                    ApiClient.str(pn, "trangThai"),
                    ApiClient.str(pn, "ghiChu")
                });
            }

            KetQuaHttp resTK = ApiClient.get("/phieu-nhap/thong-ke?nam=" + ApiClient.encode(nam) + paramThang);
            if (resTK != null && resTK.thanhCong() && resTK.body != null) {
                Map<String, Object> tk = ApiClient.parseObject(resTK.body);
                if (tk != null) {
                    int tongPhieu = ApiClient.num(tk, "tongSoPhieu") + soPhieuPhien;
                    BigDecimal tongTien = ApiClient.dec(tk, "tongTien").add(tienPhien);
                    int tongSLThucNhap = ApiClient.num(tk, "tongSLThucNhap") + slThucNhapPhien;
                    int tongSLChungTu = ApiClient.num(tk, "tongSLTheoChungTu") + slChungTuPhien;
                    int chenhLech = (tongSLChungTu > 0)
                            ? (tongSLThucNhap - tongSLChungTu)
                            : (ApiClient.num(tk, "chenhLech") + (slThucNhapPhien - slChungTuPhien));

                    lblSoPhieu.setText(String.valueOf(tongPhieu));
                    lblTongTien.setText(dinhDangTien(tongTien));
                    lblSLThucNhap.setText(String.valueOf(tongSLThucNhap));
                    lblChenhLech.setText(String.valueOf(chenhLech));

                    // Gop thong ke theo Nha cung cap (API + phieu phien hop le)
                    Map<String, Map<String, Object>> mapNCC = new LinkedHashMap<>();
                    Object rawNCC = tk.get("theoNhaCungCap");
                    if (rawNCC instanceof List) {
                        for (Object o : (List<?>) rawNCC) {
                            if (o instanceof Map) {
                                Map<String, Object> item = (Map<String, Object>) o;
                                String maNccItem = ApiClient.str(item, "maNCC").trim();
                                String tenNccItem = ApiClient.str(item, "tenNCC").trim();
                                String tenTra = traTenNccTuApi(maNccItem);
                                if (!tenTra.isEmpty()) tenNccItem = tenTra;
                                else if (tenNccItem.equalsIgnoreCase(maNccItem)) tenNccItem = "";

                                String key = maNccItem.toUpperCase(Locale.ROOT);
                                Map<String, Object> agg = new LinkedHashMap<>();
                                agg.put("maNCC", maNccItem);
                                agg.put("tenNCC", tenNccItem);
                                agg.put("soPhieu", ApiClient.num(item, "soPhieu"));
                                agg.put("tongSLThucNhap", ApiClient.num(item, "tongSLThucNhap"));
                                agg.put("tongTien", ApiClient.dec(item, "tongTien"));
                                mapNCC.put(key, agg);
                            }
                        }
                    }
                    for (Map<String, Object> pPhien : phieuPhienHopLe) {
                        String maNccP = ApiClient.str(pPhien, "maNCC").trim();
                        String tenNccP = ApiClient.str(pPhien, "tenNCC").trim();
                        if (!maNccP.isEmpty() && (tenNccP.isEmpty() || tenNccP.equalsIgnoreCase(maNccP))) {
                            String tenTra = traTenNccTuApi(maNccP);
                            if (!tenTra.isEmpty()) tenNccP = tenTra;
                        }
                        final String tenNccPhieu = tenNccP;
                        String key = maNccP.isEmpty() ? ("TEN:" + tenNccPhieu.toUpperCase(Locale.ROOT)) : maNccP.toUpperCase(Locale.ROOT);
                        Map<String, Object> agg = mapNCC.computeIfAbsent(key, k -> {
                            Map<String, Object> m = new LinkedHashMap<>();
                            m.put("maNCC", maNccP);
                            m.put("tenNCC", tenNccPhieu);
                            m.put("soPhieu", 0);
                            m.put("tongSLThucNhap", 0);
                            m.put("tongTien", BigDecimal.ZERO);
                            return m;
                        });
                        if (ApiClient.str(agg, "tenNCC").trim().isEmpty() && !tenNccP.isEmpty()) {
                            agg.put("tenNCC", tenNccP);
                        }
                        agg.put("soPhieu", ApiClient.num(agg, "soPhieu") + 1);
                        agg.put("tongSLThucNhap", ApiClient.num(agg, "tongSLThucNhap") + ApiClient.num(pPhien, "slThucNhap"));
                        agg.put("tongTien", ApiClient.dec(agg, "tongTien").add(ApiClient.dec(pPhien, "tongTien")));
                    }

                    modelTheoNCC.xoaHet();
                    for (Map<String, Object> agg : mapNCC.values()) {
                        modelTheoNCC.addRow(new Object[]{
                            ApiClient.str(agg, "maNCC"),
                            ApiClient.str(agg, "tenNCC"),
                            ApiClient.num(agg, "soPhieu"),
                            ApiClient.num(agg, "tongSLThucNhap"),
                            dinhDangTien(ApiClient.dec(agg, "tongTien"))
                        });
                    }

                    // Gop thong ke theo San pham (API + phieu phien hop le)
                    Map<String, Map<String, Object>> mapSP = new LinkedHashMap<>();
                    Object rawSP = tk.get("theoSanPham");
                    if (rawSP instanceof List) {
                        for (Object o : (List<?>) rawSP) {
                            if (o instanceof Map) {
                                Map<String, Object> item = (Map<String, Object>) o;
                                String maSpItem = ApiClient.str(item, "maSP").trim();
                                String key = maSpItem.toUpperCase(Locale.ROOT);
                                Map<String, Object> agg = new LinkedHashMap<>();
                                agg.put("maSP", maSpItem);
                                agg.put("tenSP", ApiClient.str(item, "tenSP"));
                                agg.put("donViTinh", ApiClient.str(item, "donViTinh"));
                                agg.put("tongSLTheoChungTu", ApiClient.num(item, "tongSLTheoChungTu"));
                                agg.put("tongSLThucNhap", ApiClient.num(item, "tongSLThucNhap"));
                                agg.put("tongTien", ApiClient.dec(item, "tongTien"));
                                mapSP.put(key, agg);
                            }
                        }
                    }
                    for (Map<String, Object> pPhien : phieuPhienHopLe) {
                        String maSpP = ApiClient.str(pPhien, "maSP").trim();
                        String key = maSpP.toUpperCase(Locale.ROOT);
                        Map<String, Object> agg = mapSP.computeIfAbsent(key, k -> {
                            Map<String, Object> m = new LinkedHashMap<>();
                            m.put("maSP", maSpP);
                            m.put("tenSP", ApiClient.str(pPhien, "tenSP"));
                            m.put("donViTinh", ApiClient.str(pPhien, "donViTinh"));
                            m.put("tongSLTheoChungTu", 0);
                            m.put("tongSLThucNhap", 0);
                            m.put("tongTien", BigDecimal.ZERO);
                            return m;
                        });
                        if (ApiClient.str(agg, "tenSP").trim().isEmpty()) {
                            agg.put("tenSP", ApiClient.str(pPhien, "tenSP"));
                        }
                        if (ApiClient.str(agg, "donViTinh").trim().isEmpty()) {
                            agg.put("donViTinh", ApiClient.str(pPhien, "donViTinh"));
                        }
                        agg.put("tongSLTheoChungTu", ApiClient.num(agg, "tongSLTheoChungTu") + ApiClient.num(pPhien, "slTheoChungTu"));
                        agg.put("tongSLThucNhap", ApiClient.num(agg, "tongSLThucNhap") + ApiClient.num(pPhien, "slThucNhap"));
                        agg.put("tongTien", ApiClient.dec(agg, "tongTien").add(ApiClient.dec(pPhien, "tongTien")));
                    }

                    modelTheoSP.xoaHet();
                    for (Map<String, Object> agg : mapSP.values()) {
                        modelTheoSP.addRow(new Object[]{
                            ApiClient.str(agg, "maSP"),
                            ApiClient.str(agg, "tenSP"),
                            ApiClient.str(agg, "donViTinh"),
                            ApiClient.num(agg, "tongSLTheoChungTu"),
                            ApiClient.num(agg, "tongSLThucNhap"),
                            dinhDangTien(ApiClient.dec(agg, "tongTien"))
                        });
                    }
                }
            }
        } catch (Exception ex) {
            String chiTiet = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            ThongBao.loi(this, "Không thể tải dữ liệu thống kê nhập kho: " + chiTiet);
        }
    }

    private void xuLyInPhieuNhap() {
        int row = bangLichSu.getSelectedRow();
        if (row < 0 || row >= dsPhieuHienTai.size()) {
            ThongBao.canhBao(this, "Vui lòng chọn một phiếu nhập kho trong bảng Lịch sử để in và lưu trữ.");
            return;
        }
        Map<String, Object> pn = dsPhieuHienTai.get(row);
        String maPN = ApiClient.str(pn, "maPN");
        if (maPN.isEmpty()) maPN = ApiClient.str(pn, "maPhieu");

        // Neu phieu co san tren Backend (nhu PN01, PN02, PN03) thi goi API in goc
        try {
            KetQuaHttp kiemTra = ApiClient.get("/phieu-nhap/" + ApiClient.encode(maPN) + "/in");
            if (kiemTra != null && kiemTra.thanhCong() && kiemTra.body != null && kiemTra.body.contains("<html")) {
                String urlIn = ApiClient.BASE_URL + "/phieu-nhap/" + ApiClient.encode(maPN) + "/in";
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().browse(new URI(urlIn));
                }
                ThongBao.thongTin(this, "Đã mở phiếu nhập " + maPN + " trên trình duyệt để in (Ctrl+P)\n"
                        + "và tự động lưu trữ bản sao tại: backend/phieu-nhap-luu-tru/" + maPN + ".html");
                return;
            }
        } catch (Exception ignored) {
        }

        // Neu la phieu tao tu phan he Nhan vien kho (chua co trong /in cua backend) -> tu tao HTML dung mau va luu file
        String ngayNhap = ApiClient.str(pn, "ngayNhap").replace("T", " ");
        String nccHienThi = dinhDangNccHienThi(pn);
        String nvHienThi = dinhDangNvHienThi(pn);
        String trangThai = ApiClient.str(pn, "trangThai").isEmpty() ? "Hoàn thành" : ApiClient.str(pn, "trangThai");
        String ghiChu = ApiClient.str(pn, "ghiChu");

        int slCT = Math.max(1, ApiClient.num(pn, "slTheoChungTu"));
        int slTT = Math.max(1, ApiClient.num(pn, "slThucNhap"));
        BigDecimal giaNhap = ApiClient.dec(pn, "giaNhap");
        BigDecimal tongTien = ApiClient.dec(pn, "tongTien");
        if (tongTien.compareTo(BigDecimal.ZERO) == 0) {
            tongTien = giaNhap.multiply(BigDecimal.valueOf(slTT));
        }

        String maSP = ApiClient.str(pn, "maSP").isEmpty() ? "" : ApiClient.str(pn, "maSP");
        String tenSP = ApiClient.str(pn, "tenSP").isEmpty() ? "" : ApiClient.str(pn, "tenSP");
        String dvt = ApiClient.str(pn, "donViTinh").isEmpty() ? "" : ApiClient.str(pn, "donViTinh");

        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        nf.setMaximumFractionDigits(0);

        String html = "<!DOCTYPE html><html lang=\"vi\"><head><meta charset=\"UTF-8\">"
                + "<title>Phiếu nhập kho - " + maPN + "</title>"
                + "<style>"
                + "body{font-family:Arial,sans-serif;background:#f4f6f9;margin:0;padding:24px;color:#111;}"
                + ".sheet{position:relative;max-width:860px;margin:0 auto;background:#fff;padding:32px 36px;box-shadow:0 2px 10px rgba(0,0,0,.08);}"
                + ".btn-print{position:absolute;top:24px;right:28px;background:#1677ff;color:#fff;border:none;border-radius:6px;padding:9px 18px;font-size:14px;font-weight:600;cursor:pointer;}"
                + ".btn-print:hover{background:#0958d9;}"
                + "h1{text-align:center;margin:0 0 22px 0;font-size:22px;}"
                + ".meta{margin-bottom:20px;line-height:1.7;font-size:14px;}"
                + "table{width:100%;border-collapse:collapse;font-size:13px;}"
                + "th,td{border:1px solid #333;padding:8px 10px;}"
                + "th{background:#f2f4f7;text-align:center;}"
                + "td.num{text-align:right;}"
                + ".total-row td{font-weight:bold;}"
                + ".sign{display:flex;justify-content:space-around;margin-top:36px;text-align:center;font-size:13px;}"
                + ".sign-sub{font-style:italic;color:#444;margin-top:4px;}"
                + "@media print{body{background:#fff;padding:0;}.sheet{box-shadow:none;padding:12px;}.btn-print{display:none;}}"
                + "</style></head><body><div class=\"sheet\">"
                + "<button type=\"button\" class=\"btn-print\" onclick=\"window.print()\">In phiếu</button>"
                + "<h1>PHIẾU NHẬP KHO</h1>"
                + "<div class=\"meta\">"
                + "<div><b>Mã phiếu:</b> " + maPN + "</div>"
                + "<div><b>Ngày nhập:</b> " + ngayNhap + "</div>"
                + "<div><b>Nhà cung cấp:</b> " + nccHienThi + "</div>"
                + "<div><b>Nhân viên lập phiếu:</b> " + nvHienThi + "</div>"
                + "<div><b>Trạng thái:</b> " + trangThai + "</div>"
                + "<div><b>Ghi chú:</b> " + ghiChu + "</div>"
                + "</div>"
                + "<table><thead><tr>"
                + "<th>STT</th><th>Mã SP</th><th>Tên sản phẩm</th><th>Đơn vị tính</th>"
                + "<th>SL theo chứng từ</th><th>SL thực nhập</th><th>Giá nhập</th><th>Thành tiền</th>"
                + "</tr></thead><tbody>"
                + "<tr><td>1</td><td>" + maSP + "</td><td>" + tenSP + "</td><td>" + dvt + "</td>"
                + "<td class=\"num\">" + slCT + "</td><td class=\"num\">" + slTT + "</td>"
                + "<td class=\"num\">" + nf.format(giaNhap) + "</td><td class=\"num\">" + nf.format(tongTien) + "</td></tr>"
                + "<tr class=\"total-row\"><td colspan=\"7\" style=\"text-align:right;\">Tổng cộng:</td>"
                + "<td class=\"num\">" + nf.format(tongTien) + "</td></tr>"
                + "</tbody></table>"
                + "<div class=\"sign\">"
                + "<div><b>Người lập phiếu</b><div class=\"sign-sub\">(Ký, ghi rõ họ tên)</div></div>"
                + "<div><b>Người giao hàng</b><div class=\"sign-sub\">(Ký, ghi rõ họ tên)</div></div>"
                + "</div></div></body></html>";

        try {
            java.nio.file.Path thuMuc = java.nio.file.Paths.get("backend", "phieu-nhap-luu-tru");
            java.nio.file.Files.createDirectories(thuMuc);
            java.nio.file.Path fileHtml = thuMuc.resolve(maPN + ".html");
            java.nio.file.Files.writeString(fileHtml, html, java.nio.charset.StandardCharsets.UTF_8);

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(fileHtml.toUri());
            }
            ThongBao.thongTin(this, "Đã mở phiếu nhập " + maPN + " trên trình duyệt để in (Ctrl+P)\n"
                    + "và tự động lưu trữ bản sao tại: " + fileHtml.toString());
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi khi tạo/mở trang in phiếu nhập: " + ex.getMessage());
        }
    }

    private String dinhDangNccHienThi(Map<String, Object> pn) {
        String maNCC = ApiClient.str(pn, "maNCC").trim();
        String tenNCC = ApiClient.str(pn, "tenNCC").trim();
        if (maNCC.isEmpty()) return tenNCC.isEmpty() ? "Chưa xác định NCC" : tenNCC;
        if (tenNCC.isEmpty() || tenNCC.equalsIgnoreCase(maNCC)) {
            String tenTra = traTenNccTuApi(maNCC);
            if (!tenTra.isEmpty()) tenNCC = tenTra;
        }
        return maNCC + (tenNCC.isEmpty() ? "" : " - " + tenNCC);
    }

    private String dinhDangNvHienThi(Map<String, Object> pn) {
        String maNV = ApiClient.str(pn, "maNV").trim();
        String hoTenNV = ApiClient.str(pn, "hoTenNV").trim();
        String tenNV = ApiClient.str(pn, "tenNV").trim();
        if (hoTenNV.isEmpty() && tenNV.contains(" - ")) {
            int idx = tenNV.indexOf(" - ");
            if (maNV.isEmpty()) maNV = tenNV.substring(0, idx).trim();
            hoTenNV = tenNV.substring(idx + 3).trim();
        } else if (hoTenNV.isEmpty() && !tenNV.isEmpty()) {
            hoTenNV = tenNV;
        }
        if (maNV.isEmpty()) return hoTenNV.isEmpty() ? "Chưa xác định nhân viên" : hoTenNV;
        if (hoTenNV.isEmpty() || hoTenNV.equalsIgnoreCase(maNV)) {
            String tenTra = traTenNvTuApi(maNV);
            if (!tenTra.isEmpty()) hoTenNV = tenTra;
        }
        return maNV + (hoTenNV.isEmpty() ? "" : " - " + hoTenNV);
    }

    @SuppressWarnings("unchecked")
    private String traTenNccTuApi(String maNCC) {
        if (maNCC == null || maNCC.trim().isEmpty()) return "";
        String ma = maNCC.trim();
        try {
            KetQuaHttp res = ApiClient.get("/nha-cung-cap");
            if (res != null && res.thanhCong() && res.body != null) {
                for (Object item : ApiClient.parseArray(res.body)) if (item instanceof Map) {
                    Map<String, Object> ncc = (Map<String, Object>) item;
                    if (ma.equalsIgnoreCase(ApiClient.str(ncc, "maNCC").trim())) {
                        String name = ApiClient.str(ncc, "tenNCC").trim();
                        if (!name.isEmpty() && !name.equalsIgnoreCase(ma)) return name;
                    }
                }
            }
        } catch (Exception ignored) { }
        return "";
    }

    @SuppressWarnings("unchecked")
    private String traTenNvTuApi(String maNV) {
        if (maNV == null || maNV.trim().isEmpty()) return "";
        String ma = maNV.trim();
        String[] paths = {"/nhan-vien", "/tai-khoan"};
        for (String path : paths) try {
            KetQuaHttp res = ApiClient.get(path);
            if (res != null && res.thanhCong() && res.body != null) {
                for (Object item : ApiClient.parseArray(res.body)) if (item instanceof Map) {
                    Map<String, Object> nv = (Map<String, Object>) item;
                    String maItem = ApiClient.str(nv, "maNV").trim();
                    if (maItem.isEmpty()) maItem = ApiClient.str(nv, "tenDangNhap").trim();
                    if (maItem.isEmpty()) maItem = ApiClient.str(nv, "username").trim();
                    if (ma.equalsIgnoreCase(maItem)) {
                        String name = ApiClient.str(nv, "hoTenNV").trim();
                        if (name.isEmpty()) name = ApiClient.str(nv, "hoTen").trim();
                        if (name.isEmpty()) name = ApiClient.str(nv, "tenNhanVien").trim();
                        if (!name.isEmpty() && !name.equalsIgnoreCase(ma)) return name;
                    }
                }
            }
        } catch (Exception ignored) { }
        return "";
    }

    private String dinhDangTien(BigDecimal val) {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
        nf.setMaximumFractionDigits(0);
        return nf.format(val) + " đ";
    }
}