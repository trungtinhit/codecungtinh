package com.example.quanlythuvien.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuvien.DAO.ThuThuDAO;
import com.example.quanlythuvien.Model.ThuThu;
import com.example.quanlythuvien.R;
import com.google.android.material.textfield.TextInputEditText;

public class RegisterActivity extends AppCompatActivity {
    public static final String EXTRA_REGISTERED_MA_TT = "REGISTERED_MA_TT";

    private TextInputEditText edtMaTT;
    private TextInputEditText edtHoTen;
    private TextInputEditText edtMatKhau;
    private TextInputEditText edtNhapLaiMatKhau;
    private Button btnDangKy;
    private TextView tvQuayLaiDangNhap;

    private ThuThuDAO thuThuDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        thuThuDAO = new ThuThuDAO(this);
        addViews();
        addEvents();
    }

    private void addViews() {
        edtMaTT = findViewById(R.id.edtMaTT);
        edtHoTen = findViewById(R.id.edtHoTen);
        edtMatKhau = findViewById(R.id.edtMatKhauDK);
        edtNhapLaiMatKhau = findViewById(R.id.edtNhapLaiMatKhau);
        btnDangKy = findViewById(R.id.btnDangKy);
        tvQuayLaiDangNhap = findViewById(R.id.tvQuayLaiDangNhap);
    }

    private void addEvents() {
        btnDangKy.setOnClickListener(v -> handleRegister());
        tvQuayLaiDangNhap.setOnClickListener(v -> finish());
    }

    private void handleRegister() {
        String maTT = getTrimmedText(edtMaTT);
        String hoTen = getTrimmedText(edtHoTen);
        String matKhau = getTrimmedText(edtMatKhau);
        String nhapLaiMatKhau = getTrimmedText(edtNhapLaiMatKhau);

        if (maTT.isEmpty() || hoTen.isEmpty() || matKhau.isEmpty() || nhapLaiMatKhau.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (matKhau.length() < 6) {
            Toast.makeText(this, "Mật khẩu cần ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!matKhau.equals(nhapLaiMatKhau)) {
            Toast.makeText(this, "Mật khẩu nhập lại không khớp", Toast.LENGTH_SHORT).show();
            return;
        }

        if (thuThuDAO.getThuThuByID(maTT) != null) {
            Toast.makeText(this, "Tài khoản đã tồn tại", Toast.LENGTH_SHORT).show();
            return;
        }

        ThuThu thuThu = new ThuThu(maTT, hoTen, matKhau);
        long result = thuThuDAO.insertTT(thuThu);
        if (result > 0) {
            Toast.makeText(this, "Đăng ký tài khoản thành công", Toast.LENGTH_SHORT).show();
            Intent resultIntent = new Intent();
            resultIntent.putExtra(EXTRA_REGISTERED_MA_TT, maTT);
            setResult(RESULT_OK, resultIntent);
            finish();
        } else {
            Toast.makeText(this, "Đăng ký tài khoản thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private String getTrimmedText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}
