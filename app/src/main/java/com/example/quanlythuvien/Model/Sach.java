package com.example.quanlythuvien.Model;

import androidx.annotation.NonNull;

public class Sach {
    private int maSach;
    private  String tenSach;
    private  int maLoai;
    private String hinhAnh;

    public Sach() {
    }

    public Sach(String tenSach, int maLoai, String hinhAnh) {
        this.tenSach = tenSach;
        this.maLoai = maLoai;
        this.hinhAnh = hinhAnh;
    }

    public Sach(int maSach, String tenSach, int maLoai, String hinhAnh) {
        this.maSach = maSach;
        this.tenSach = tenSach;
        this.maLoai = maLoai;
        this.hinhAnh = hinhAnh;
    }

    public int getMaSach() {
        return maSach;
    }

    public void setMaSach(int maSach) {
        this.maSach = maSach;
    }

    public String getTenSach() {
        return tenSach;
    }

    public void setTenSach(String tenSach) {
        this.tenSach = tenSach;
    }
    public int getMaLoai() {
        return maLoai;
    }

    public void setMaLoai(int maLoai) {
        this.maLoai = maLoai;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }

    public void setHinhAnh(String hinhAnh) {
        this.hinhAnh = hinhAnh;
    }

    @NonNull
    @Override
    public String toString() {
        return tenSach;
    }
}
