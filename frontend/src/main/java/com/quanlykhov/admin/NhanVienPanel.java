package com.quanlykhov.admin;

import com.quanlykhov.common.util.StringUtil;
import com.quanlykhov.ui.model.NhanVien;
import com.quanlykhov.ui.service.NhanVienApiClient;
import com.quanlykhov.ui.component.BangModel;
import com.quanlykhov.ui.component.FormDialog;
import com.quanlykhov.ui.component.PanelUtil;
import com.quanlykhov.ui.component.RoundedButton;
import com.quanlykhov.ui.component.ThongBao;
import com.quanlykhov.ui.component.UiTheme;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
 * Trang quan ly ho so nhan vien (ket noi REST API Backend).
 */
public class NhanVienPanel extends JPanel {

    private final NhanVienApiClient apiClient = new NhanVienApiClient();
    private List<NhanVien> danhSachGoc = new ArrayList<NhanVien>();

    private final JTextField txtTimKiem = PanelUtil.oTimKiem(240);
    private final JComboBox<String> cbSapXep = new JComboBox<String>();

    private final BangModel model = new BangModel(
            new String[]{"Mã NV", "Họ tên", "Số điện thoại"}, 0);
    private final JTable bang = new JTable(model);
    private final JLabel lblTong = new JLabel();

    public NhanVienPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        khoiTaoGiaoDien();
        napDuLieuTuApi();
    }

    private void khoiTaoGiaoDien() {
        cbSapXep.addItem("Mã NV (tăng dần)");
        cbSapXep.addItem("Họ tên (A-Z)");
        cbSapXep.setFont(UiTheme.FONT_BODY);
        cbSapXep.setBackground(java.awt.Color.WHITE);
        cbSapXep.setPreferredSize(new Dimension(180, 38));

        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.getColumnModel().getColumn(0).setPreferredWidth(100);
        bang.getColumnModel().getColumn(1).setPreferredWidth(250);
        bang.getColumnModel().getColumn(2).setPreferredWidth(160);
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
        bar.add(new JLabel("Sắp xếp:"));
        bar.add(cbSapXep);
        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                locVaHienThiBang();
            }

            public void removeUpdate(DocumentEvent e) {
                locVaHienThiBang();
            }

            public void changedUpdate(DocumentEvent e) {
                locVaHienThiBang();
            }
        });
        cbSapXep.addActionListener(e -> locVaHienThiBang());
        return bar;
    }

    private JPanel taoThanhNut() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        RoundedButton btnThem = new RoundedButton("+ Thêm nhân viên", RoundedButton.Kieu.CHINH);
        RoundedButton btnSua = new RoundedButton("Sửa", RoundedButton.Kieu.PHU);
        RoundedButton btnXoa = new RoundedButton("Xoá", RoundedButton.Kieu.NGUY_HIEM);
        RoundedButton btnLamMoi = new RoundedButton("Tải lại", RoundedButton.Kieu.PHU);
        btnThem.addActionListener(e -> xuLyThem());
        btnSua.addActionListener(e -> xuLySua());
        btnXoa.addActionListener(e -> xuLyXoa());
        btnLamMoi.addActionListener(e -> napDuLieuTuApi());
        bar.add(btnThem);
        bar.add(btnSua);
        bar.add(btnXoa);
        bar.add(btnLamMoi);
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

    private void napDuLieuTuApi() {
        try {
            danhSachGoc = apiClient.layTatCa();
            locVaHienThiBang();
        } catch (Exception ex) {
            danhSachGoc = new ArrayList<NhanVien>();
            locVaHienThiBang();
            ThongBao.loi(this, "Không thể tải dữ liệu nhân viên từ API: " + ex.getMessage());
        }
    }

    private void locVaHienThiBang() {
        String tuKhoa = txtTimKiem.getText();
        List<NhanVien> ds = new ArrayList<NhanVien>(danhSachGoc);
        int kieu = cbSapXep.getSelectedIndex();
        ds.sort((a, b) -> {
            if (kieu == 1) {
                return a.getHoTen().compareToIgnoreCase(b.getHoTen());
            }
            return a.getMaNV().compareTo(b.getMaNV());
        });

        model.xoaHet();
        int dem = 0;
        for (NhanVien nv : ds) {
            boolean khop = StringUtil.chua(nv.getHoTen(), tuKhoa)
                    || StringUtil.chua(nv.getSdt(), tuKhoa)
                    || StringUtil.chua(nv.getMaNV(), tuKhoa);
            if (!khop) {
                continue;
            }
            model.addRow(new Object[]{
                nv.getMaNV(), nv.getHoTen(), nv.getSdt()
            });
            dem++;
        }
        lblTong.setText("Hiển thị " + dem + " / " + danhSachGoc.size() + " nhân viên");
    }

    private NhanVien nhanVienDangChon() {
        int row = bang.getSelectedRow();
        if (row < 0) {
            return null;
        }
        String maNV = (String) model.getValueAt(row, 0);
        for (NhanVien nv : danhSachGoc) {
            if (nv.getMaNV().equals(maNV)) {
                return nv;
            }
        }
        return null;
    }

    private String sinhMaNhanVienTuDong() {
        int max = 0;
        for (NhanVien nv : danhSachGoc) {
            String ma = nv.getMaNV();
            if (ma != null && ma.toUpperCase().startsWith("NV")) {
                try {
                    int so = Integer.parseInt(ma.substring(2).trim());
                    if (so > max) {
                        max = so;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("NV%02d", max + 1);
    }

    private void xuLyThem() {
        Map<String, String> ketQua = FormDialog.hien(this,
                "Thêm nhân viên", "Nhập thông tin hồ sơ nhân viên mới.",
                FormDialog.ds(
                        FormDialog.readonly("maNV", "Mã nhân viên", sinhMaNhanVienTuDong()),
                        FormDialog.text("hoTen", "Họ tên", "", true),
                        FormDialog.text("sdt", "Số điện thoại", "", true).sdt()));
        if (ketQua == null) {
            return;
        }
        NhanVien nv = new NhanVien(ketQua.get("maNV"), ketQua.get("hoTen"), ketQua.get("sdt"));
        try {
            String loi = apiClient.themNhanVien(nv);
            if (loi != null) {
                ThongBao.loi(this, loi);
                return;
            }
            napDuLieuTuApi();
            ThongBao.thongTin(this, "Đã thêm nhân viên \"" + nv.getHoTen() + "\".");
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi kết nối khi thêm nhân viên: " + ex.getMessage());
        }
    }

    private void xuLySua() {
        NhanVien nv = nhanVienDangChon();
        if (nv == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một nhân viên để sửa.");
            return;
        }
        Map<String, String> ketQua = FormDialog.hien(this,
                "Cập nhật nhân viên", "Chỉnh sửa hồ sơ nhân viên.",
                FormDialog.ds(
                        FormDialog.readonly("maNV", "Mã nhân viên", nv.getMaNV()),
                        FormDialog.text("hoTen", "Họ tên", nv.getHoTen(), true),
                        FormDialog.text("sdt", "Số điện thoại", nv.getSdt(), true).sdt()));
        if (ketQua == null) {
            return;
        }
        NhanVien moi = new NhanVien(nv.getMaNV(), ketQua.get("hoTen"), ketQua.get("sdt"));
        try {
            String loi = apiClient.suaNhanVien(moi);
            if (loi != null) {
                ThongBao.loi(this, loi);
                return;
            }
            napDuLieuTuApi();
            ThongBao.thongTin(this, "Đã cập nhật nhân viên.");
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi kết nối khi cập nhật nhân viên: " + ex.getMessage());
        }
    }

    private void xuLyXoa() {
        NhanVien nv = nhanVienDangChon();
        if (nv == null) {
            ThongBao.canhBao(this, "Vui lòng chọn một nhân viên để xoá.");
            return;
        }
        if (!ThongBao.xacNhan(this, "Bạn có chắc chắn muốn xoá nhân viên \"" + nv.getHoTen() + "\"?")) {
            return;
        }
        try {
            String loi = apiClient.xoaNhanVien(nv.getMaNV());
            if (loi != null) {
                ThongBao.loi(this, loi);
                return;
            }
            napDuLieuTuApi();
            ThongBao.thongTin(this, "Đã xoá nhân viên.");
        } catch (Exception ex) {
            ThongBao.loi(this, "Lỗi kết nối khi xoá nhân viên: " + ex.getMessage());
        }
    }
}