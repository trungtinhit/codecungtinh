package com.example.quanlythuvien.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.quanlythuvien.DAO.ThuThuDAO;
import com.example.quanlythuvien.R;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {
    //Khai bao bien toan cuc cac view
    TextInputEditText edtTaiKhoan, edtMatKhau;
    CheckBox chkLuu;
    TextView tvTaoTaiKhoan;
    Button btnDangNhap;

    ThuThuDAO thuThuDAO;

    String preferName = "ThongTinDangNhap";
    private String pendingRegisteredMaTT = null;

    //Lấy dữ liệu từ màn hình đăng ký
    private final ActivityResultLauncher<Intent> registerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    pendingRegisteredMaTT = result.getData().getStringExtra(RegisterActivity.EXTRA_REGISTERED_MA_TT);
                }
            }
    );
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        //Khoi tao thuThuDAO
        thuThuDAO = new ThuThuDAO(this);
        AddViews();
        AddEvents();
    }
    private void AddViews(){
        edtTaiKhoan = findViewById(R.id.edtTaiKhoan);
        edtMatKhau = findViewById(R.id.edtMatKhau);
        chkLuu = findViewById(R.id.chkLuu);
        tvTaoTaiKhoan = findViewById(R.id.tvTaoTaiKhoan);
        btnDangNhap = findViewById(R.id.btnDangNhap);
    }

    private void AddEvents(){
        btnDangNhap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String taiKhoan = edtTaiKhoan.getText().toString().trim();
                String matKhau = edtMatKhau.getText().toString().trim();

                if (taiKhoan.isEmpty() || matKhau.isEmpty()){
                    Toast.makeText(LoginActivity.this, "Nhập đầy đủ tài khoản và mật khẩu", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (thuThuDAO.checkLogin(taiKhoan, matKhau)){
                    Toast.makeText(LoginActivity.this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();

                    SharedPreferences session = getSharedPreferences("SESSION", MODE_PRIVATE);
                    session.edit().putString("CURRENT_MA_TT", taiKhoan).apply();

                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(intent);
                    finish();
                }
                else {
                    Toast.makeText(LoginActivity.this, "Tài khoản hoặc mật khẩu không đúng", Toast.LENGTH_SHORT).show();
                }
            }
        });
        //
        tvTaoTaiKhoan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                registerLauncher.launch(intent);
            }
        });
    }

    private void SavePreference() {
        SharedPreferences preferences = getSharedPreferences(preferName, MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        if (chkLuu.isChecked() == true)
        {
            // Lưu vào editor
            editor.putString("putUser", edtTaiKhoan.getText().toString().trim());
            editor.putString("putPass", edtMatKhau.getText().toString().trim());
            editor.putBoolean("putSave", chkLuu.isChecked());
        }
        else
            editor.clear();
        editor.commit();
    }

    @Override
    protected void onPause() {
        super.onPause();
        SavePreference();
    }

    private void RestorePreference(){
        SharedPreferences preferences = getSharedPreferences(preferName, MODE_PRIVATE);

        boolean luuThongTin = preferences.getBoolean("putSave", false);
        if (luuThongTin){
            String taiKhoan = preferences.getString("putUser", "");
            String matKhau = preferences.getString("putPass", "");
            edtTaiKhoan.setText(taiKhoan);
            edtMatKhau.setText(matKhau);
        }
        chkLuu.setChecked(luuThongTin);
    }

    @Override
    protected void onResume() {
        super.onResume();
        RestorePreference();
        if (pendingRegisteredMaTT != null) {
            edtTaiKhoan.setText(pendingRegisteredMaTT);
            edtMatKhau.setText("");
            chkLuu.setChecked(false);
            pendingRegisteredMaTT = null;
        }
    }
}
