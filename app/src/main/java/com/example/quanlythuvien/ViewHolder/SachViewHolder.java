package com.example.quanlythuvien.ViewHolder;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.R;

public class SachViewHolder extends RecyclerView.ViewHolder{
    public ImageView imgBiaSach, imgEditSach, imgDeleteSach;
    public TextView txtTenSach, txtMaSach, txtLoaiSach;
    public SachViewHolder(@NonNull View itemView) {
        super(itemView);
        imgBiaSach = itemView.findViewById(R.id.imgBiaSach);
        txtTenSach = itemView.findViewById(R.id.txtTenSach);
        txtMaSach = itemView.findViewById(R.id.txtMaSach);
        txtLoaiSach = itemView.findViewById(R.id.txtLoaiSach);
        imgEditSach = itemView.findViewById(R.id.imgEditSach);
        imgDeleteSach = itemView.findViewById(R.id.imgDeleteSach);
    }
}
