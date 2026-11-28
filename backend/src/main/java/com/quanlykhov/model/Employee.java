package com.quanlykhov.model;

import jakarta.persistence.*;

@Entity
@Table(name = "`NhanVien`")
public class Employee {

    @Id
    @Column(name = "`MaNV`", length = 20)
    private String maNV;

    @Column(name = "`HoTen`", length = 100)
    private String hoTen;

    @Column(name = "`Sdt`", length = 15)
    private String sdt;

    public Employee() {
    }

    public Employee(String maNV, String hoTen, String sdt) {
        this.maNV = maNV;
        this.hoTen = hoTen;
        this.sdt = sdt;
    }

    public String getMaNV() {
        return maNV;
    }

    public void setMaNV(String maNV) {
        this.maNV = maNV;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }
}