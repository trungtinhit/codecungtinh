package com.example.quanlythuvien.ViewHolder;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.R;

public class ThanhVienViewHolder extends RecyclerView.ViewHolder {
    public TextView txtTenTV, txtMaTV, txtThongTinTV;
    public ImageView imgEditTV, imgDeleteTV;

    public ThanhVienViewHolder(@NonNull View itemView) {
        super(itemView);
        txtTenTV = itemView.findViewById(R.id.txtTenTV);
        txtMaTV = itemView.findViewById(R.id.txtMaTV);
        txtThongTinTV = itemView.findViewById(R.id.txtThongTinTV);
        imgEditTV = itemView.findViewById(R.id.imgEditTV);
        imgDeleteTV = itemView.findViewById(R.id.imgDeleteTV);
    }
}
