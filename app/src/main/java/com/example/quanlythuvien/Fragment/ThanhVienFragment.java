package com.example.quanlythuvien.Fragment;

import android.app.AlertDialog;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.Adapter.ThanhVienAdapter;
import com.example.quanlythuvien.DAO.ThanhVienDAO;
import com.example.quanlythuvien.Model.ThanhVien;
import com.example.quanlythuvien.R;
import com.example.quanlythuvien.Utils.SearchHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;

public class ThanhVienFragment extends Fragment {
    private RecyclerView rvThanhVien;
    private TextView tvEmptyThanhVien;
    private FloatingActionButton fabAddThanhVien;

    private ThanhVienDAO thanhVienDAO;
    private ThanhVienAdapter adapter;
    private ArrayList<ThanhVien> listThanhVien = new ArrayList<>();
    private String currentQuery = "";

    public ThanhVienFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_thanh_vien, container, false);

        rvThanhVien = view.findViewById(R.id.rvThanhVien);
        tvEmptyThanhVien = view.findViewById(R.id.tvEmptyThanhVien);
        fabAddThanhVien = view.findViewById(R.id.fabAddThanhVien);

        thanhVienDAO = new ThanhVienDAO(getContext());

        rvThanhVien.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ThanhVienAdapter(new ArrayList<>(), getContext(), new ThanhVienAdapter.OnThanhVienClickListener() {
            @Override
            public void onEdit(ThanhVien thanhVien) {
                showDialogThemSua(thanhVien);
            }

            @Override
            public void onDelete(ThanhVien thanhVien) {
                xacNhanXoa(thanhVien);
            }
        });
        rvThanhVien.setAdapter(adapter);

        SearchHelper.setupSearchBar(view, "Tìm kiếm theo tên, mã, giới tính hoặc năm sinh...", query -> {
            currentQuery = query;
            filterThanhVien();
        });

        loadData();

        fabAddThanhVien.setOnClickListener(v -> showDialogThemSua(null));

        return view;
    }

    private void loadData() {
        listThanhVien = new ArrayList<>(thanhVienDAO.getAllThanhVien());
        filterThanhVien();
    }

    private void filterThanhVien() {
        String normalizedQuery = SearchHelper.normalize(currentQuery);
        ArrayList<ThanhVien> filteredList = new ArrayList<>();
        for (ThanhVien tv : listThanhVien) {
            if (SearchHelper.matchesQuery(
                    normalizedQuery,
                    tv.getHoTen(),
                    String.valueOf(tv.getMaTV()),
                    "#" + tv.getMaTV(),
                    tv.getGioiTinh(),
                    tv.getNamSinh())) {
                filteredList.add(tv);
            }
        }
        adapter.updateData(filteredList);

        if (filteredList.isEmpty()) {
            tvEmptyThanhVien.setText(listThanhVien.isEmpty()
                    ? "Chưa có thành viên nào"
                    : "Không tìm thấy thành viên phù hợp");
            tvEmptyThanhVien.setVisibility(View.VISIBLE);
        } else {
            tvEmptyThanhVien.setVisibility(View.GONE);
        }
    }

    private void showDialogThemSua(@Nullable ThanhVien currentTV) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_thanh_vien, null);

        TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitleTV);
        TextInputEditText edtHoTen = dialogView.findViewById(R.id.edtHoTenTV);
        RadioGroup rgGioiTinh = dialogView.findViewById(R.id.rgGioiTinhTV);
        RadioButton rbNam = dialogView.findViewById(R.id.rbNamTV);
        RadioButton rbNu = dialogView.findViewById(R.id.rbNuTV);
        RadioButton rbKhac = dialogView.findViewById(R.id.rbKhacTV);
        TextInputEditText edtNamSinh = dialogView.findViewById(R.id.edtNamSinhTV);

        if (currentTV != null) {
            tvDialogTitle.setText("CẬP NHẬT THÀNH VIÊN");
            edtHoTen.setText(currentTV.getHoTen());
            edtNamSinh.setText(currentTV.getNamSinh());

            String gioiTinh = currentTV.getGioiTinh() != null ? currentTV.getGioiTinh().trim() : "";
            if ("Nữ".equalsIgnoreCase(gioiTinh)) {
                rbNu.setChecked(true);
            } else if ("Khác".equalsIgnoreCase(gioiTinh)) {
                rbKhac.setChecked(true);
            } else {
                rbNam.setChecked(true);
            }
        } else {
            tvDialogTitle.setText("THÊM THÀNH VIÊN MỚI");
            rbNam.setChecked(true);
        }

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setPositiveButton(currentTV == null ? "Thêm" : "Cập nhật", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String hoTen = getTrimmedText(edtHoTen);
            String namSinh = getTrimmedText(edtNamSinh);

            if (hoTen.isEmpty()) {
                Toast.makeText(getContext(), "Họ tên thành viên không được để trống!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isValidBirthYear(namSinh)) {
                Toast.makeText(getContext(), "Vui lòng nhập năm sinh hợp lệ (4 chữ số)!", Toast.LENGTH_SHORT).show();
                return;
            }

            int checkedId = rgGioiTinh.getCheckedRadioButtonId();
            RadioButton selectedRadio = dialogView.findViewById(checkedId);
            String gioiTinh = selectedRadio != null ? selectedRadio.getText().toString() : "Nam";

            if (currentTV == null) {
                ThanhVien tvMoi = new ThanhVien(hoTen, gioiTinh, namSinh);
                if (thanhVienDAO.insertThanhVien(tvMoi) > 0) {
                    Toast.makeText(getContext(), "Thêm thành viên thành công!", Toast.LENGTH_SHORT).show();
                    loadData();
                    dialog.dismiss();
                } else {
                    Toast.makeText(getContext(), "Thêm thành viên thất bại!", Toast.LENGTH_SHORT).show();
                }
            } else {
                currentTV.setHoTen(hoTen);
                currentTV.setGioiTinh(gioiTinh);
                currentTV.setNamSinh(namSinh);
                if (thanhVienDAO.updateThanhVien(currentTV) > 0) {
                    Toast.makeText(getContext(), "Cập nhật thành viên thành công!", Toast.LENGTH_SHORT).show();
                    loadData();
                    dialog.dismiss();
                } else {
                    Toast.makeText(getContext(), "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                }
            }
        }));

        dialog.show();
    }

    private void xacNhanXoa(ThanhVien thanhVien) {
        new AlertDialog.Builder(getContext())
                .setTitle("Xác Nhận Xóa")
                .setMessage("Bạn có chắc chắn muốn xóa thành viên: " + thanhVien.getHoTen() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    try {
                        if (thanhVienDAO.deleteThanhVien(thanhVien.getMaTV()) > 0) {
                            Toast.makeText(getContext(), "Đã xóa thành viên!", Toast.LENGTH_SHORT).show();
                            loadData();
                        } else {
                            Toast.makeText(getContext(), "Xóa thành viên thất bại!", Toast.LENGTH_SHORT).show();
                        }
                    } catch (SQLiteConstraintException e) {
                        Toast.makeText(getContext(), "Không thể xóa thành viên đang có phiếu mượn!", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private boolean isValidBirthYear(String namSinh) {
        if (namSinh.length() != 4) {
            return false;
        }
        try {
            int year = Integer.parseInt(namSinh);
            int currentYear = Calendar.getInstance().get(Calendar.YEAR);
            return year >= 1900 && year <= currentYear;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String getTrimmedText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}
