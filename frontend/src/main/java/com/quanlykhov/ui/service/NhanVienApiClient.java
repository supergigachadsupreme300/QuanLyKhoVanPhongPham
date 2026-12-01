package com.quanlykhov.ui.service;

import com.quanlykhov.ui.model.NhanVien;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NhanVienApiClient {

    private static final String BASE_URL = resolveBaseUrl();

    private static String resolveBaseUrl() {
        String base = System.getenv("API_URL");
        if (base == null || base.trim().isEmpty()) {
            base = System.getProperty("api.url");
        }
        if (base == null || base.trim().isEmpty()) {
            base = "http://localhost:8080/api";
        }
        base = base.trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base + "/employees";
    }
    private final HttpClient client = HttpClient.newHttpClient();

    public List<NhanVien> layTatCa() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new RuntimeException("Lỗi tải danh sách nhân viên (HTTP " + response.statusCode() + ")");
        }
        return parseDanhSachJson(response.body());
    }

    public String themNhanVien(NhanVien nv) throws Exception {
        String json = toJson(nv);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() == 200 || response.statusCode() == 201) {
            return null;
        }
        return response.body().isBlank() ? "Thêm nhân viên thất bại (HTTP " + response.statusCode() + ")" : response.body();
    }

    public String suaNhanVien(NhanVien nv) throws Exception {
        String encodedId = URLEncoder.encode(nv.getMaNV(), StandardCharsets.UTF_8);
        String json = toJson(nv);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + encodedId))
                .header("Content-Type", "application/json; charset=UTF-8")
                .PUT(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() == 200) {
            return null;
        }
        if (response.statusCode() == 404) {
            return "Không tìm thấy nhân viên mã " + nv.getMaNV();
        }
        return "Cập nhật thất bại (HTTP " + response.statusCode() + ")";
    }

    public String xoaNhanVien(String maNV) throws Exception {
        String encodedId = URLEncoder.encode(maNV, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/" + encodedId))
                .DELETE()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() == 200 || response.statusCode() == 204) {
            return null;
        }
        if (response.statusCode() == 404) {
            return "Nhân viên không tồn tại hoặc đã bị xoá.";
        }
        return response.body().isBlank() ? "Xoá nhân viên thất bại (HTTP " + response.statusCode() + ")" : response.body();
    }

    private String toJson(NhanVien nv) {
        return "{"
                + "\"maNV\":\"" + escapeJson(nv.getMaNV()) + "\","
                + "\"hoTen\":\"" + escapeJson(nv.getHoTen()) + "\","
                + "\"sdt\":\"" + escapeJson(nv.getSdt()) + "\""
                + "}";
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

    private List<NhanVien> parseDanhSachJson(String json) {
        List<NhanVien> list = new ArrayList<NhanVien>();
        if (json == null || json.isBlank()) {
            return list;
        }
        boolean inQuotes = false;
        int depth = 0;
        int start = -1;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inQuotes = !inQuotes;
            }
            if (!inQuotes) {
                if (c == '{') {
                    if (depth == 0) {
                        start = i;
                    }
                    depth++;
                } else if (c == '}') {
                    depth--;
                    if (depth == 0 && start >= 0) {
                        String objStr = json.substring(start, i + 1);
                        list.add(parseMotNhanVien(objStr));
                        start = -1;
                    }
                }
            }
        }
        return list;
    }

    private NhanVien parseMotNhanVien(String objJson) {
        String maNV = layGiaTriChuoi(objJson, "maNV");
        String hoTen = layGiaTriChuoi(objJson, "hoTen");
        String sdt = layGiaTriChuoi(objJson, "sdt");
        return new NhanVien(maNV, hoTen, sdt);
    }

    private String layGiaTriChuoi(String json, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(null|\"((?:\\\\.|[^\"\\\\])*)\")");
        Matcher m = p.matcher(json);
        if (m.find()) {
            if ("null".equals(m.group(1))) {
                return "";
            }
            String val = m.group(2);
            return val.replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\n", "\n")
                    .replace("\\r", "\r")
                    .replace("\\t", "\t");
        }
        return "";
    }
}