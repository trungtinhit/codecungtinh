package com.example.quanlythuvien.Fragment;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quanlythuvien.Adapter.PhieuMuonAdapter;
import com.example.quanlythuvien.DAO.PhieuMuonDAO;
import com.example.quanlythuvien.DAO.SachDAO;
import com.example.quanlythuvien.DAO.ThanhVienDAO;
import com.example.quanlythuvien.Model.PhieuMuon;
import com.example.quanlythuvien.Model.Sach;
import com.example.quanlythuvien.Model.ThanhVien;
import com.example.quanlythuvien.R;
import com.example.quanlythuvien.Utils.SearchHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PhieuMuonFragment extends Fragment {
    private static final String DATE_PATTERN = "dd/MM/yyyy";

    private RecyclerView rvPhieuMuon;
    private TextView tvEmptyPhieuMuon;
    private FloatingActionButton fabAddPhieuMuon;

    private PhieuMuonDAO phieuMuonDAO;
    private ThanhVienDAO thanhVienDAO;
    private SachDAO sachDAO;
    private PhieuMuonAdapter adapter;

    private ArrayList<PhieuMuon> listPhieuMuon = new ArrayList<>();
    private String currentQuery = "";
    private final SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_PATTERN, Locale.getDefault());

    public PhieuMuonFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_phieu_muon, container, false);

        rvPhieuMuon = view.findViewById(R.id.rvPhieuMuon);
        tvEmptyPhieuMuon = view.findViewById(R.id.tvEmptyPhieuMuon);
        fabAddPhieuMuon = view.findViewById(R.id.fabAddPhieuMuon);

        phieuMuonDAO = new PhieuMuonDAO(getContext());
        thanhVienDAO = new ThanhVienDAO(getContext());
        sachDAO = new SachDAO(getContext());

        dateFormat.setLenient(false);

        rvPhieuMuon.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PhieuMuonAdapter(new ArrayList<>(), getContext(), new PhieuMuonAdapter.OnPhieuMuonClickListener() {
            @Override
            public void onEdit(PhieuMuon phieuMuon) {
                showDialogThemSua(phieuMuon);
            }

            @Override
            public void onDelete(PhieuMuon phieuMuon) {
                xacNhanXoa(phieuMuon);
            }

            @Override
            public void onToggleTrangThai(PhieuMuon phieuMuon, boolean daTra) {
                int newStatus = daTra ? 1 : 0;
                if (phieuMuonDAO.updateTrangThaiTra(phieuMuon.getMaPM(), newStatus) > 0) {
                    Toast.makeText(getContext(), daTra ? "Đã đánh dấu đã trả" : "Đã chuyển về chưa trả", Toast.LENGTH_SHORT).show();
                    loadData();
                } else {
                    Toast.makeText(getContext(), "Cập nhật trạng thái thất bại!", Toast.LENGTH_SHORT).show();
                    filterPhieuMuon();
                }
            }
        });
        rvPhieuMuon.setAdapter(adapter);

        SearchHelper.setupSearchBar(view, "Tìm kiếm theo tên sách, thành viên hoặc mã phiếu...", query -> {
            currentQuery = query;
            filterPhieuMuon();
        });

        loadData();

        fabAddPhieuMuon.setOnClickListener(v -> showDialogThemSua(null));

        return view;
    }

    private void loadData() {
        listPhieuMuon = new ArrayList<>(phieuMuonDAO.getAllPhieuMuon());
        filterPhieuMuon();
    }

    private void filterPhieuMuon() {
        String normalizedQuery = SearchHelper.normalize(currentQuery);
        ArrayList<PhieuMuon> filteredList = new ArrayList<>();
        for (PhieuMuon pm : listPhieuMuon) {
            String trangThaiText = pm.getTraSach() == 1 ? "Đã trả" : "Chưa trả";
            if (SearchHelper.matchesQuery(
                    normalizedQuery,
                    pm.getTenSach(),
                    pm.getTenTV(),
                    pm.getMaTT(),
                    String.valueOf(pm.getMaPM()),
                    "#" + pm.getMaPM(),
                    trangThaiText)) {
                filteredList.add(pm);
            }
        }
        adapter.updateData(filteredList);

        if (filteredList.isEmpty()) {
            tvEmptyPhieuMuon.setText(listPhieuMuon.isEmpty()
                    ? "Chưa có phiếu mượn nào"
                    : "Không tìm thấy phiếu mượn phù hợp");
            tvEmptyPhieuMuon.setVisibility(View.VISIBLE);
        } else {
            tvEmptyPhieuMuon.setVisibility(View.GONE);
        }
    }

    private void showDialogThemSua(@Nullable PhieuMuon currentPM) {
        ArrayList<ThanhVien> listThanhVien = new ArrayList<>(thanhVienDAO.getAllThanhVien());
        if (listThanhVien.isEmpty()) {
            Toast.makeText(getContext(), "Vui lòng thêm Thành Viên trước khi tạo Phiếu Mượn!", Toast.LENGTH_LONG).show();
            return;
        }

        ArrayList<Sach> listSach = new ArrayList<>(sachDAO.getAllSach());
        if (listSach.isEmpty()) {
            Toast.makeText(getContext(), "Vui lòng thêm Sách trước khi tạo Phiếu Mượn!", Toast.LENGTH_LONG).show();
            return;
        }

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_phieu_muon, null);
        TextView tvDialogTitle = dialogView.findViewById(R.id.tvDialogTitlePM);
        Spinner spnThanhVien = dialogView.findViewById(R.id.spnThanhVienPM);
        Spinner spnSach = dialogView.findViewById(R.id.spnSachPM);
        TextInputEditText edtNgayMuon = dialogView.findViewById(R.id.edtNgayMuonPM);
        TextInputEditText edtNgayTra = dialogView.findViewById(R.id.edtNgayTraPM);
        CheckBox chkTraSach = dialogView.findViewById(R.id.chkTraSachDialog);

        spnThanhVien.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, listThanhVien));
        spnSach.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, listSach));

        edtNgayMuon.setOnClickListener(v -> showDatePicker(edtNgayMuon));
        edtNgayTra.setOnClickListener(v -> showDatePicker(edtNgayTra));

        if (currentPM != null) {
            tvDialogTitle.setText("CẬP NHẬT PHIẾU MƯỢN");
            edtNgayMuon.setText(currentPM.getNgayMuon());
            edtNgayTra.setText(currentPM.getNgayTra());
            chkTraSach.setChecked(currentPM.getTraSach() == 1);

            for (int i = 0; i < listThanhVien.size(); i++) {
                if (listThanhVien.get(i).getMaTV() == currentPM.getMaTV()) {
                    spnThanhVien.setSelection(i);
                    break;
                }
            }
            for (int i = 0; i < listSach.size(); i++) {
                if (listSach.get(i).getMaSach() == currentPM.getMaSach()) {
                    spnSach.setSelection(i);
                    break;
                }
            }
        } else {
            tvDialogTitle.setText("THÊM PHIẾU MƯỢN MỚI");
            Calendar cal = Calendar.getInstance();
            edtNgayMuon.setText(dateFormat.format(cal.getTime()));
            cal.add(Calendar.DAY_OF_MONTH, 7);
            edtNgayTra.setText(dateFormat.format(cal.getTime()));
            chkTraSach.setChecked(false);
        }

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setPositiveButton(currentPM == null ? "Thêm" : "Cập nhật", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String ngayMuon = getTrimmedText(edtNgayMuon);
            String ngayTra = getTrimmedText(edtNgayTra);

            if (ngayMuon.isEmpty() || ngayTra.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng chọn đầy đủ ngày mượn và ngày trả!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!isValidDateRange(ngayMuon, ngayTra)) {
                Toast.makeText(getContext(), "Ngày trả phải lớn hơn hoặc bằng ngày mượn!", Toast.LENGTH_SHORT).show();
                return;
            }

            ThanhVien selectedTV = (ThanhVien) spnThanhVien.getSelectedItem();
            Sach selectedSach = (Sach) spnSach.getSelectedItem();
            int traSach = chkTraSach.isChecked() ? 1 : 0;
            String maTT = getCurrentMaTT();

            if (currentPM == null) {
                PhieuMuon pmMoi = new PhieuMuon(maTT, selectedTV.getMaTV(), selectedSach.getMaSach(), ngayMuon, ngayTra, traSach);
                if (phieuMuonDAO.insertPhieuMuon(pmMoi) > 0) {
                    Toast.makeText(getContext(), "Thêm phiếu mượn thành công!", Toast.LENGTH_SHORT).show();
                    loadData();
                    dialog.dismiss();
                } else {
                    Toast.makeText(getContext(), "Thêm phiếu mượn thất bại!", Toast.LENGTH_SHORT).show();
                }
            } else {
                currentPM.setMaTT(maTT);
                currentPM.setMaTV(selectedTV.getMaTV());
                currentPM.setMaSach(selectedSach.getMaSach());
                currentPM.setNgayMuon(ngayMuon);
                currentPM.setNgayTra(ngayTra);
                currentPM.setTraSach(traSach);
                if (phieuMuonDAO.updatePhieuMuon(currentPM) > 0) {
                    Toast.makeText(getContext(), "Cập nhật phiếu mượn thành công!", Toast.LENGTH_SHORT).show();
                    loadData();
                    dialog.dismiss();
                } else {
                    Toast.makeText(getContext(), "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                }
            }
        }));

        dialog.show();
    }

    private void xacNhanXoa(PhieuMuon pm) {
        String tenSach = pm.getTenSach() != null ? pm.getTenSach() : ("#" + pm.getMaSach());
        new AlertDialog.Builder(getContext())
                .setTitle("Xác Nhận Xóa")
                .setMessage("Bạn có chắc chắn muốn xóa phiếu mượn #" + pm.getMaPM() + " (" + tenSach + ")?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (phieuMuonDAO.deletePhieuMuon(pm.getMaPM()) > 0) {
                        Toast.makeText(getContext(), "Đã xóa phiếu mượn!", Toast.LENGTH_SHORT).show();
                        loadData();
                    } else {
                        Toast.makeText(getContext(), "Xóa phiếu mượn thất bại!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showDatePicker(TextInputEditText targetInput) {
        Calendar cal = Calendar.getInstance();
        String existing = getTrimmedText(targetInput);
        if (!existing.isEmpty()) {
            try {
                Date parsed = dateFormat.parse(existing);
                if (parsed != null) {
                    cal.setTime(parsed);
                }
            } catch (ParseException ignored) {
                // Giữ ngày hiện tại nếu không parse được
            }
        }

        new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.set(year, month, dayOfMonth);
                    targetInput.setText(dateFormat.format(picked.getTime()));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private boolean isValidDateRange(String ngayMuonStr, String ngayTraStr) {
        try {
            Date ngayMuon = dateFormat.parse(ngayMuonStr);
            Date ngayTra = dateFormat.parse(ngayTraStr);
            return ngayMuon != null && ngayTra != null && !ngayTra.before(ngayMuon);
        } catch (ParseException e) {
            return false;
        }
    }

    private String getCurrentMaTT() {
        Context context = getContext();
        if (context == null) {
            return "admin";
        }
        SharedPreferences session = context.getSharedPreferences("SESSION", Context.MODE_PRIVATE);
        return session.getString("CURRENT_MA_TT", "admin");
    }

    private String getTrimmedText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}
