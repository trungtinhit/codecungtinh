package com.example.quanlythuvien.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.Model.PhieuMuon;
import com.example.quanlythuvien.R;
import com.example.quanlythuvien.ViewHolder.PhieuMuonViewHolder;

import java.util.ArrayList;

public class PhieuMuonAdapter extends RecyclerView.Adapter<PhieuMuonViewHolder> {

    //hiển thị và nhận thao tác click trên từng dòng
    public interface OnPhieuMuonClickListener {
        void onEdit(PhieuMuon phieuMuon);
        void onDelete(PhieuMuon phieuMuon);
        void onToggleTrangThai(PhieuMuon phieuMuon, boolean daTra);
    }

    private ArrayList<PhieuMuon> listPhieuMuon;
    private final Context context;
    private final OnPhieuMuonClickListener listener;

    public PhieuMuonAdapter(ArrayList<PhieuMuon> listPhieuMuon, Context context, OnPhieuMuonClickListener listener) {
        this.listPhieuMuon = listPhieuMuon != null ? new ArrayList<>(listPhieuMuon) : new ArrayList<>();
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PhieuMuonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_phieu_muon, parent, false);
        return new PhieuMuonViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PhieuMuonViewHolder holder, int position) {
        PhieuMuon pm = listPhieuMuon.get(position);

        holder.txtMaPM.setText("Phiếu mượn: #" + pm.getMaPM());
        holder.txtTenSachPM.setText(pm.getTenSach() != null ? pm.getTenSach() : ("Mã sách: #" + pm.getMaSach()));
        holder.txtTenThanhVienPM.setText("Thành viên: " + (pm.getTenTV() != null ? pm.getTenTV() : ("#" + pm.getMaTV())));
        holder.txtNgayMuonTraPM.setText("Mượn: " + pm.getNgayMuon() + "  •  Trả: " + pm.getNgayTra());
        holder.txtThuThuPM.setText("Thủ thư: " + pm.getMaTT());

        boolean daTra = pm.getTraSach() == 1;
        bindTrangThaiBadge(holder.txtTrangThaiPM, daTra);

        holder.chkDaTraItem.setOnCheckedChangeListener(null);
        holder.chkDaTraItem.setChecked(daTra);
        holder.chkDaTraItem.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onToggleTrangThai(pm, isChecked);
            }
        });

        holder.imgEditPM.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEdit(pm);
            }
        });

        holder.imgDeletePM.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(pm);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listPhieuMuon.size();
    }

    public void updateData(ArrayList<PhieuMuon> newList) {
        this.listPhieuMuon = newList != null ? new ArrayList<>(newList) : new ArrayList<>();
        notifyDataSetChanged();
    }

    private void bindTrangThaiBadge(TextView badge, boolean daTra) {
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(24f);
        if (daTra) {
            badge.setText("Đã trả");
            badge.setTextColor(Color.parseColor("#16A34A"));
            background.setColor(Color.parseColor("#DCFCE7"));
        } else {
            badge.setText("Chưa trả");
            badge.setTextColor(Color.parseColor("#DC2626"));
            background.setColor(Color.parseColor("#FEE2E2"));
        }
        badge.setBackground(background);
    }
}
