package com.example.quanlythuvien.Model;

import androidx.annotation.NonNull;

public class ThanhVien {
    private int maTV;
    private String hoTen;
    private String gioiTinh;
    private String namSinh;

    public ThanhVien() {
    }

    public ThanhVien(String hoTen, String gioiTinh, String namSinh) {
        this.hoTen = hoTen;
        this.gioiTinh = gioiTinh;
        this.namSinh = namSinh;
    }

    public ThanhVien(int maTV, String hoTen, String gioiTinh, String namSinh) {
        this.maTV = maTV;
        this.hoTen = hoTen;
        this.gioiTinh = gioiTinh;
        this.namSinh = namSinh;
    }

    public int getMaTV() {
        return maTV;
    }

    public void setMaTV(int maTV) {
        this.maTV = maTV;
    }

    public String getHoTen() {
        return hoTen;
    }

    public void setHoTen(String hoTen) {
        this.hoTen = hoTen;
    }

    public String getGioiTinh() {
        return gioiTinh;
    }

    public void setGioiTinh(String gioiTinh) {
        this.gioiTinh = gioiTinh;
    }

    public String getNamSinh() {
        return namSinh;
    }

    public void setNamSinh(String namSinh) {
        this.namSinh = namSinh;
    }

    @NonNull
    @Override
    public String toString() {
        return hoTen;
    }
}
