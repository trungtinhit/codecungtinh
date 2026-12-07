package com.example.quanlythuvien.Activity;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.quanlythuvien.DAO.ThuThuDAO;
import com.example.quanlythuvien.Fragment.LoaiSachFragment;
import com.example.quanlythuvien.Fragment.PhieuMuonFragment;
import com.example.quanlythuvien.Fragment.SachFragment;
import com.example.quanlythuvien.Fragment.ThanhVienFragment;
import com.example.quanlythuvien.Model.ThuThu;
import com.example.quanlythuvien.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {
    //Khung bố cục chứa toàn màn hình và ngăn kéo menu bên trái
    private DrawerLayout drawerLayout;

    //Thanh tiêu đề phía trên
    private MaterialToolbar toolbar;

    //Thanh điều hướng 4 tab ở dưới cùng
    private BottomNavigationView bottomNavigationView;

    //Menu trượt bên trái (gồm phần header thông tin thủ thư và các mục hệ thống)
    private NavigationView navigationView;

    private ThuThuDAO thuThuDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        thuThuDAO = new ThuThuDAO(this);

        AddViews();

        SetupToolbarAndDrawer();

        SetupHeaderInfo();

        SetupBottomNavigation();

        SetupDrawerNavigation();

        //Mở màn hình đầu tiên là quản lý phiếu mượn
        if (savedInstanceState == null){
            replaceFragment(new PhieuMuonFragment(), "Quản Lý Phiếu Mượn");
        }
    }

    private void AddViews(){
        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        navigationView = findViewById(R.id.navigationView);
    }

    private void SetupToolbarAndDrawer(){
        setSupportActionBar(toolbar);

        //Tạo ActionBarDrawerToggle liên kết drawerLayout với toolbar,
        // gắn listener và gọi toggle.syncState() để hiển thị biểu tượng 3 gạch (hamburger) và đồng bộ trạng thái đóng/mở Drawer.
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, 0, 0);

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }

    //Hiện tt thủ thư lên header
    private void SetupHeaderInfo(){
        SharedPreferences session = getSharedPreferences("SESSION", MODE_PRIVATE);
        String maTT = session.getString("CURRENT_MA_TT", "admin");

        View headerView = navigationView.getHeaderView(0);
        TextView tvTenThuThuHeader = headerView.findViewById(R.id.tvTenThuThuHeader);
        TextView tvMaThuThuHeader = headerView.findViewById(R.id.tvMaThuThuHeader);

        ThuThu tt = thuThuDAO.getThuThuByID(maTT);
        if (tt != null){
            tvTenThuThuHeader.setText(tt.getHoTen());
            tvMaThuThuHeader.setText(tt.getMaTT());
        }
        else{
            tvTenThuThuHeader.setText("Thủ Thư");
            tvMaThuThuHeader.setText("Tài Khoản: " + maTT);
        }
    }

    //Hàm tiện tích
    private void replaceFragment(Fragment fragment, String title){
        //Thay đổi fragment hiện tại
        getSupportFragmentManager().beginTransaction().replace(R.id.container_fragment, fragment).commit();

        if (getSupportActionBar() != null){
            getSupportActionBar().setTitle(title);
        }
    }

    //SK click bottom navigation
    private void SetupBottomNavigation(){
        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_bottom_phieu_muon){
                    replaceFragment(new PhieuMuonFragment(), "Quản Lý Phiếu Mượn");
                    return true;
                } else if (itemId == R.id.nav_bottom_sach) {
                    replaceFragment(new SachFragment(), "Quản Lý Sách");
                    return true;
                } else if (itemId == R.id.nav_bottom_loai_sach) {
                    replaceFragment(new LoaiSachFragment(), "Quản Lý Loại Sách");
                    return true;
                } else if (itemId == R.id.nav_bottom_thanh_vien) {
                    replaceFragment(new ThanhVienFragment(), "Quản Lý Thành Viên");
                    return true;
                }
                return false;
            }
        });
    }

    //SK click drawer item trong thanh bên
    private void SetupDrawerNavigation(){
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_drawer_doi_mk) {
                    showDialogDoiMatKhau();
                } else if (itemId == R.id.nav_drawer_dang_xuat) {
                    // Hiện hộp thoại xác nhận đăng xuất
                    ShowDialogDangXuat();
                }
                //đóng ngăn kéo menu
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });
    }


    //Ham tien ich
    private String getText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
    private void showDialogDoiMatKhau() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_doi_mat_khau, null);
        TextInputEditText edtMatKhauCu = dialogView.findViewById(R.id.edtMatKhauCu);
        TextInputEditText edtMatKhauMoi = dialogView.findViewById(R.id.edtMatKhauMoi);
        TextInputEditText edtXacNhanMatKhau = dialogView.findViewById(R.id.edtXacNhanMatKhau);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Đổi mật khẩu")
                .setView(dialogView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Cập nhật", null)
                .create();

        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String matKhauCu = getText(edtMatKhauCu);
            String matKhauMoi = getText(edtMatKhauMoi);
            String xacNhan = getText(edtXacNhanMatKhau);
            if (matKhauCu.isEmpty() || matKhauMoi.isEmpty() || xacNhan.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }
            if (matKhauMoi.length() < 6) {
                Toast.makeText(this, "Mật khẩu mới cần ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!matKhauMoi.equals(xacNhan)) {
                Toast.makeText(this, "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show();
                return;
            }
            String maTT = getSharedPreferences("SESSION", MODE_PRIVATE).getString("CURRENT_MA_TT", null);
            if (maTT == null || !thuThuDAO.checkLogin(maTT, matKhauCu)) {
                Toast.makeText(this, "Mật khẩu hiện tại không đúng", Toast.LENGTH_SHORT).show();
                return;
            }

            if (thuThuDAO.updatePass(maTT, matKhauMoi) > 0) {
                Toast.makeText(this, "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(this, "Đổi mật khẩu thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show();
            }
        }));
        dialog.show();
    }

    private void ShowDialogDangXuat(){
        new AlertDialog.Builder(this).setTitle("Đăng Xuất").setMessage("Bạn có muốn đăng xuất").setPositiveButton("Đồng ý", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                SharedPreferences session = getSharedPreferences("SESSION", MODE_PRIVATE);
                session.edit().clear().apply();

                Toast.makeText(MainActivity.this, "Đã đăng xuất", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        }).setNegativeButton("Hủy", null).show();
    }
}
