package com.example.quanlythuvien.Fragment;

import android.app.AlertDialog;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.quanlythuvien.Adapter.LoaiSachAdapter;
import com.example.quanlythuvien.DAO.LoaiSachDAO;
import com.example.quanlythuvien.DAO.SachDAO;
import com.example.quanlythuvien.Model.LoaiSach;
import com.example.quanlythuvien.R;
import com.example.quanlythuvien.Utils.ImageHelper;
import com.example.quanlythuvien.Utils.SearchHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class LoaiSachFragment extends Fragment {
    RecyclerView recyclerLoaiSach;
    TextView tvEmptyLoaiSach;
    FloatingActionButton fabAddLoaiSach;
    LoaiSachDAO loaiSachDAO;
    SachDAO sachDAO;
    LoaiSachAdapter loaiSachAdapter;
    ArrayList<LoaiSach> listLoaiSach = new ArrayList<>();
    String currentQuery = "";

    public LoaiSachFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState){
        View view = inflater.inflate(R.layout.fragment_loai_sach, container, false);

        recyclerLoaiSach = view.findViewById(R.id.rvLoaiSach);
        tvEmptyLoaiSach = view.findViewById(R.id.tvEmptyLoaiSach);
        fabAddLoaiSach = view.findViewById(R.id.fabAddLoaiSach);

        loaiSachDAO = new LoaiSachDAO(getContext());
        sachDAO = new SachDAO(getContext());

        recyclerLoaiSach.setLayoutManager(new LinearLayoutManager(getContext()));
        loaiSachAdapter = new LoaiSachAdapter(new ArrayList<>(), getContext(), new LoaiSachAdapter.OnLoaiSachClickListener() {
            @Override
            public void onEdit(LoaiSach loaiSach) {
                // Khi người dùng bấm nút Sửa trên 1 dòng
                showDialogThemSua(loaiSach);
            }
            @Override
            public void onDelete(LoaiSach loaiSach) {
                // Khi người dùng bấm nút Xóa trên 1 dòng
                xacNhanXoa(loaiSach);
            }
        });
        // Gắn Adapter vào RecyclerView
        recyclerLoaiSach.setAdapter(loaiSachAdapter);

        SearchHelper.setupSearchBar(view, "Tìm kiếm theo tên hoặc mã loại sách...", query -> {
            currentQuery = query;
            filterLoaiSach();
        });

        loadData();

        fabAddLoaiSach.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialogThemSua(null); // null = Chế độ Thêm mới
            }
        });

        return view;
    }

    private void loadData(){
        listLoaiSach = new ArrayList<>(loaiSachDAO.getAllLoaiSach());
        filterLoaiSach();
    }

    private void filterLoaiSach() {
        String normalizedQuery = SearchHelper.normalize(currentQuery);
        ArrayList<LoaiSach> filteredList = new ArrayList<>();
        for (LoaiSach ls : listLoaiSach) {
            if (SearchHelper.matchesQuery(
                    normalizedQuery,
                    ls.getTenLoai(),
                    String.valueOf(ls.getMaLoai()),
                    "#" + ls.getMaLoai())) {
                filteredList.add(ls);
            }
        }
        loaiSachAdapter.updateData(filteredList);

        if (filteredList.isEmpty()) {
            tvEmptyLoaiSach.setText(listLoaiSach.isEmpty()
                    ? "Chưa có loại sách nào"
                    : "Không tìm thấy loại sách phù hợp");
            tvEmptyLoaiSach.setVisibility(View.VISIBLE);
        } else {
            tvEmptyLoaiSach.setVisibility(View.GONE);
        }
    }

    // Hộp thoại nhập liệu dùng chung cho cả THÊM MỚI và CẬP NHẬT
    private void showDialogThemSua(@Nullable LoaiSach currentLoaiSach) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_loai_sach, null);
        builder.setView(dialogView);

        // Ánh xạ View trong dialog_loai_sach.xml
        TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitle);
        TextInputEditText edtTenLoai = dialogView.findViewById(R.id.edtTenLoai);
        if (currentLoaiSach != null) {
            // Chế độ SỬA
            tvDialogTitle.setText("CẬP NHẬT LOẠI SÁCH");
            edtTenLoai.setText(currentLoaiSach.getTenLoai());
        } else {
            // Chế độ THÊM MỚI
            tvDialogTitle.setText("THÊM LOẠI SÁCH MỚI");
        }
        AlertDialog dialog = builder
                .setPositiveButton(currentLoaiSach == null ? "Thêm" : "Cập nhật", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String tenLoai = edtTenLoai.getText() != null ? edtTenLoai.getText().toString().trim() : "";
            if (tenLoai.isEmpty()) {
                Toast.makeText(getContext(), "Tên loại sách không được để trống!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentLoaiSach == null) {
                // Thêm mới vào SQLite
                LoaiSach lsMoi = new LoaiSach(tenLoai);
                if (loaiSachDAO.insertLoaiSach(lsMoi) > 0) {
                    Toast.makeText(getContext(), "Thêm thành công!", Toast.LENGTH_SHORT).show();
                    loadData(); // Tải lại danh sách
                    dialog.dismiss();
                } else {
                    Toast.makeText(getContext(), "Thêm thất bại!", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Cập nhật vào SQLite
                currentLoaiSach.setTenLoai(tenLoai);
                if (loaiSachDAO.updateLoaiSach(currentLoaiSach) > 0) {
                    Toast.makeText(getContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                    loadData(); // Tải lại danh sách
                    dialog.dismiss();
                } else {
                    Toast.makeText(getContext(), "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                }
            }
        }));

        dialog.show();
    }
    // Hộp thoại xác nhận trước khi xóa
    private void xacNhanXoa(LoaiSach loaiSach) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xác Nhận Xóa")
                .setMessage("Bạn có chắc chắn muốn xóa: " + loaiSach.getTenLoai() + "?\n(Lưu ý: Tất cả các cuốn sách thuộc loại này cũng sẽ bị xóa)")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    List<String> coverPaths = sachDAO.getCoverPathsByLoai(loaiSach.getMaLoai());
                    try {
                        if (loaiSachDAO.deleteLoaiSach(loaiSach.getMaLoai()) > 0) {
                            for (String path : coverPaths) {
                                ImageHelper.deleteInternalCover(getContext(), path);
                            }
                            Toast.makeText(getContext(), "Đã xóa thành công!", Toast.LENGTH_SHORT).show();
                            loadData(); // Tải lại danh sách
                        } else {
                            Toast.makeText(getContext(), "Xóa thất bại!", Toast.LENGTH_SHORT).show();
                        }
                    } catch (SQLiteConstraintException e) {
                        Toast.makeText(getContext(), "Không thể xóa loại sách có sách đang được mượn trong phiếu mượn!", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}