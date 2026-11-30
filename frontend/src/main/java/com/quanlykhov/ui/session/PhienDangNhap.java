package com.quanlykhov.ui.session;

import com.quanlykhov.common.util.ApiClient;
import com.quanlykhov.common.util.ApiClient.KetQuaHttp;
import com.quanlykhov.ui.mock.DuLieuMau;
import com.quanlykhov.ui.model.TaiKhoan;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Luu thong tin phien dang nhap hien tai.
 */
public final class PhienDangNhap {

    private static PhienDangNhap instance;

    private TaiKhoan taiKhoan;

    private PhienDangNhap() {
    }

    public static synchronized PhienDangNhap getInstance() {
        if (instance == null) {
            instance = new PhienDangNhap();
        }
        return instance;
    }

    public void dangNhap(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;
    }

    public void dangXuat() {
        this.taiKhoan = null;
    }

    public TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

    public boolean daDangNhap() {
        return taiKhoan != null;
    }

    public String getTenDangNhap() {
        return taiKhoan == null ? "" : taiKhoan.getTenDangNhap();
    }

    public String getHoTen() {
        if (taiKhoan == null) {
            return "";
        }
        String maNV = taiKhoan.getMaNV();
        if (maNV == null || maNV.trim().isEmpty()) {
            return "";
        }
        try {
            KetQuaHttp res = ApiClient.get("/employees/" + ApiClient.encode(maNV));
            if (res.thanhCong()) {
                List<Object> list = ApiClient.parseArray("[" + res.body + "]");
                if (!list.isEmpty()) {
                    Map<String, Object> m = (Map<String, Object>) list.get(0);
                    String hoTen = ApiClient.str(m, "hoTen");
                    if (!hoTen.isEmpty()) {
                        return hoTen;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return DuLieuMau.getInstance().tenNhanVien(maNV);
    }

    public String getTenVaiTro() {
        if (taiKhoan == null) {
            return "";
        }
        String maVT = taiKhoan.getMaVT();
        if (maVT == null || maVT.trim().isEmpty()) {
            return "";
        }
        try {
            KetQuaHttp res = ApiClient.get("/vai-tro/" + ApiClient.encode(maVT));
            if (res.thanhCong()) {
                List<Object> list = ApiClient.parseArray("[" + res.body + "]");
                if (!list.isEmpty()) {
                    Map<String, Object> m = (Map<String, Object>) list.get(0);
                    String tenVT = ApiClient.str(m, "tenVT");
                    if (!tenVT.isEmpty()) {
                        return tenVT;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return DuLieuMau.getInstance().tenVaiTro(maVT);
    }
}
