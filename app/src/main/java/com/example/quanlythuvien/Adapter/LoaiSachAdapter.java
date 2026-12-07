package com.example.quanlythuvien.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.Model.LoaiSach;
import com.example.quanlythuvien.R;
import com.example.quanlythuvien.ViewHolder.LoaiSachViewHolder;

import java.util.ArrayList;

public class LoaiSachAdapter extends RecyclerView.Adapter<LoaiSachViewHolder> {

    //Khai bao bien
    ArrayList<LoaiSach> listLoaiSach;
    Context context;
    OnLoaiSachClickListener listener;

    // Interface truyền sự kiện Sửa/Xóa về Fragment
    public interface OnLoaiSachClickListener {
        void onEdit(LoaiSach loaiSach);
        void onDelete(LoaiSach loaiSach);
    }

    //Ham khoi tao
    public LoaiSachAdapter(ArrayList<LoaiSach> listLoaiSach, Context context, OnLoaiSachClickListener listener){
        this.listLoaiSach = listLoaiSach;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LoaiSachViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //Lấy ra bộ công cụ chuyển đổi LayoutInflater từ môi trường (Context) của màn hình hiện tại
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        //Gắn layout item_loai_sach vào view
        View itemView = inflater.inflate(R.layout.item_loai_sach, parent, false);
        return new LoaiSachViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull LoaiSachViewHolder holder, int position) {
        LoaiSach loaiSach = listLoaiSach.get(position);

        // Đổ tên và mã loại vào 2 TextView
        holder.txtTenLoaiSach.setText(loaiSach.getTenLoai());
        holder.txtMaLoaiSach.setText("Mã loại: #" + loaiSach.getMaLoai());

        // Bắt sự kiện khi bấm vào nút Sửa
        holder.imgEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onEdit(loaiSach);
            }
        });

        holder.imgDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onDelete(loaiSach);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listLoaiSach.size();
    }

    public void updateData(ArrayList<LoaiSach> newList) {
        this.listLoaiSach = newList != null ? new ArrayList<>(newList) : new ArrayList<>();
        notifyDataSetChanged();
    }
}
