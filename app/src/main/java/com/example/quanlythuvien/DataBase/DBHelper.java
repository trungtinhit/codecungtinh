package com.example.quanlythuvien.DataBase;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_Name = "QLThuVien.db";
    private static final int DB_Version = 1;
    public DBHelper (Context context){
        super(context, DB_Name, null, DB_Version);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        //1. Bảng THủ THư
        String TableThuThu = "CREATE TABLE ThuThu (" +
                "maTT TEXT PRIMARY KEY, " +
                "hoTen TEXT NOT NULL, " +
                "matKhau TEXT NOT NULL)";

        //2. Bảng Loại Sách
        String TableLoaiSach = "CREATE TABLE LoaiSach (" +
                "maLoai INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "tenLoai TEXT NOT NULL)";

        //3. Bảng Sách
        String TableSach = "CREATE TABLE Sach (" +
                "maSach INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "tenSach TEXT NOT NULL, " +
                "maLoai INTEGER NOT NULL, " +
                "hinhAnh TEXT, " +
                "FOREIGN KEY (maLoai) REFERENCES LoaiSach(maLoai) ON DELETE CASCADE)";

        //4. Bảng Thành Viên
        String TableThanhVien = "CREATE TABLE ThanhVien (" +
                "maTV INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "hoTen TEXT NOT NULL, " +
                "gioiTinh TEXT NOT NULL, " +
                "namSinh TEXT NOT NULL)";

        //5. Bảng Phiếu Mượn
        String TablePhieuMuon = "CREATE TABLE PhieuMuon (" +
                "maPM INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "maTT TEXT NOT NULL, " +
                "maTV INTEGER NOT NULL, " +
                "maSach INTEGER NOT NULL, " +
                "ngayMuon TEXT NOT NULL, " +
                "ngayTra TEXT NOT NULL, " +
                "traSach INTEGER NOT NULL DEFAULT 0, " +
                "FOREIGN KEY (maTT) REFERENCES ThuThu(maTT), " +
                "FOREIGN KEY (maTV) REFERENCES ThanhVien(maTV), " +
                "FOREIGN KEY (maSach) REFERENCES Sach(maSach))";

        //Lệnh thực thi
        db.execSQL(TableThuThu);
        db.execSQL(TableLoaiSach);
        db.execSQL(TableSach);
        db.execSQL(TableThanhVien);
        db.execSQL(TablePhieuMuon);
        db.execSQL("INSERT INTO ThuThu VALUES ('admin', 'Thủ Văn Thư', 'admin123')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS PhieuMuon");
        db.execSQL("DROP TABLE IF EXISTS Sach");
        db.execSQL("DROP TABLE IF EXISTS ThanhVien");
        db.execSQL("DROP TABLE IF EXISTS LoaiSach");
        db.execSQL("DROP TABLE IF EXISTS ThuThu");
        onCreate(db);
    }
}
