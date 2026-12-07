package com.example.quanlythuvien.ViewHolder;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.R;

public class LoaiSachViewHolder extends RecyclerView.ViewHolder {
    public TextView txtMaLoaiSach, txtTenLoaiSach;
    public ImageView imgEdit, imgDelete;
    public LoaiSachViewHolder(@NonNull View itemView) {
        super(itemView);
        txtMaLoaiSach = itemView.findViewById(R.id.txtMaLoai);
        txtTenLoaiSach = itemView.findViewById(R.id.txtTenLoai);
        imgEdit = itemView.findViewById(R.id.imgEdit);
        imgDelete = itemView.findViewById(R.id.imgDelete);
    }
}
