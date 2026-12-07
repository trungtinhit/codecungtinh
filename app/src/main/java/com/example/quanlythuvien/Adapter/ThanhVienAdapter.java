package com.example.quanlythuvien.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.Model.ThanhVien;
import com.example.quanlythuvien.R;
import com.example.quanlythuvien.ViewHolder.ThanhVienViewHolder;

import java.util.ArrayList;

public class ThanhVienAdapter extends RecyclerView.Adapter<ThanhVienViewHolder> {

    public interface OnThanhVienClickListener {
        void onEdit(ThanhVien thanhVien);
        void onDelete(ThanhVien thanhVien);
    }

    private ArrayList<ThanhVien> listThanhVien;
    private final Context context;
    private final OnThanhVienClickListener listener;

    public ThanhVienAdapter(ArrayList<ThanhVien> listThanhVien, Context context, OnThanhVienClickListener listener) {
        this.listThanhVien = listThanhVien != null ? new ArrayList<>(listThanhVien) : new ArrayList<>();
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ThanhVienViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_thanh_vien, parent, false);
        return new ThanhVienViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ThanhVienViewHolder holder, int position) {
        ThanhVien tv = listThanhVien.get(position);

        holder.txtTenTV.setText(tv.getHoTen());
        holder.txtMaTV.setText("Mã thành viên: #" + tv.getMaTV());
        holder.txtThongTinTV.setText("Giới tính: " + tv.getGioiTinh() + "  •  Năm sinh: " + tv.getNamSinh());

        holder.imgEditTV.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(tv);
            }
        });

        holder.imgDeleteTV.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(tv);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listThanhVien.size();
    }

    public void updateData(ArrayList<ThanhVien> newList) {
        this.listThanhVien = newList != null ? new ArrayList<>(newList) : new ArrayList<>();
        notifyDataSetChanged();
    }
}
