package com.example.quanlythuvien.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.Model.Sach;
import com.example.quanlythuvien.Utils.ImageHelper;
import com.example.quanlythuvien.R;
import com.example.quanlythuvien.ViewHolder.SachViewHolder;

import java.util.ArrayList;
import java.util.Map;

public class SachAdapter extends RecyclerView.Adapter<SachViewHolder>{
    ArrayList<Sach> listSach;
    Context context;
    OnSachClickListener listener;
    // Khai báo Map để ánh xạ mã loại sách với tên loại
    Map<Integer, String> loaiTenMap;

    public interface OnSachClickListener {
        void onEdit(Sach sach);
        void onDelete(Sach sach);
    }

    public SachAdapter(ArrayList<Sach> listSach, Context context, OnSachClickListener listener,
                       Map<Integer, String> loaiTenMap) {
        this.listSach = listSach;
        this.context = context;
        this.listener = listener;
        this.loaiTenMap = loaiTenMap;
    }
    @NonNull
    @Override
    public SachViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        View itemView = inflater.inflate(R.layout.item_sach, parent, false);
        return new SachViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull SachViewHolder holder, int position) {
        Sach sach = listSach.get(position);
        // Đổ chữ: Tên sách và Mã sách
        holder.txtTenSach.setText(sach.getTenSach());
        holder.txtMaSach.setText("Mã sách: #" + sach.getMaSach());

        String tenLoai = loaiTenMap.get(sach.getMaLoai());
        holder.txtLoaiSach.setText("Thể loại: " + (tenLoai != null ? tenLoai : "Không xác định"));
        // XỬ LÝ HIỂN THỊ ẢNH BÌA SÁCH AN TOÀN
        ImageHelper.loadBookCover(context, holder.imgBiaSach, sach.getHinhAnh());
        // Bắt sự kiện bấm nút Sửa
        holder.imgEditSach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onEdit(sach);
            }
        });
        // Bắt sự kiện bấm nút Xóa
        holder.imgDeleteSach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onDelete(sach);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listSach.size();
    }

    //Cập nhật lại toàn bộ danh sách sách trong Adapter khi mới tải từ DB, sau khi thêm/sửa/xóa,
    // hoặc khi người dùng gõ từ khóa tìm kiếm.
    public void updateData(ArrayList<Sach> newList) {
        this.listSach = newList != null ? new ArrayList<>(newList) : new ArrayList<>();
        notifyDataSetChanged();
    }
}
