package com.example.quanlythuvien.ViewHolder;

import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.R;

public class PhieuMuonViewHolder extends RecyclerView.ViewHolder {
    public TextView txtMaPM, txtTrangThaiPM, txtTenSachPM, txtTenThanhVienPM, txtNgayMuonTraPM, txtThuThuPM;
    public ImageView imgEditPM, imgDeletePM;
    public CheckBox chkDaTraItem;

    public PhieuMuonViewHolder(@NonNull View itemView) {
        super(itemView);
        txtMaPM = itemView.findViewById(R.id.txtMaPM);
        txtTrangThaiPM = itemView.findViewById(R.id.txtTrangThaiPM);
        txtTenSachPM = itemView.findViewById(R.id.txtTenSachPM);
        txtTenThanhVienPM = itemView.findViewById(R.id.txtTenThanhVienPM);
        txtNgayMuonTraPM = itemView.findViewById(R.id.txtNgayMuonTraPM);
        txtThuThuPM = itemView.findViewById(R.id.txtThuThuPM);
        imgEditPM = itemView.findViewById(R.id.imgEditPM);
        imgDeletePM = itemView.findViewById(R.id.imgDeletePM);
        chkDaTraItem = itemView.findViewById(R.id.chkDaTraItem);
    }
}
