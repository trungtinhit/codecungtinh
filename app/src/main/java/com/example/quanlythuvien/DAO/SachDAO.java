package com.example.quanlythuvien.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlythuvien.DataBase.DBHelper;
import com.example.quanlythuvien.Model.Sach;

import java.util.ArrayList;
import java.util.List;

public class SachDAO {
    private SQLiteDatabase db;

    public SachDAO(Context context) {
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    //Them Sach
    public long insertSach(Sach s){
        ContentValues values = new ContentValues();
        values.put("tenSach", s.getTenSach());
        values.put("maLoai", s.getMaLoai());
        values.put("hinhAnh", s.getHinhAnh());
        return db.insert("Sach", null, values);
    }

    //Sua Sach
    public int updateSach(Sach s){
        ContentValues values = new ContentValues();
        values.put("tenSach", s.getTenSach());
        values.put("maLoai", s.getMaLoai());
        values.put("hinhAnh", s.getHinhAnh());
        return db.update("Sach", values, "maSach = ?",
                new String[]{String.valueOf(s.getMaSach())});
    }

    //Xoa Sach
    public int deleteSach(int maSach){
        return db.delete("Sach", "maSach = ?",
                new String[]{String.valueOf(maSach)});
    }

    //Lay danh sach duong dan anh bia theo maLoai
    public List<String> getCoverPathsByLoai(int maLoai){
        List<String> paths = new ArrayList<>();
        Cursor cursor = db.rawQuery(
                "SELECT hinhAnh FROM Sach WHERE maLoai = ? AND hinhAnh IS NOT NULL AND hinhAnh != ''",
                new String[]{String.valueOf(maLoai)});
        if (cursor != null){
            if (cursor.moveToFirst()){
                do {
                    paths.add(cursor.getString(0));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return paths;
    }

    //Lay Sach tu db
    public List<Sach> getAllSach(){
        List<Sach> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM Sach", null);
        if (cursor != null){
            if (cursor.moveToFirst()){
                do {
                    Sach s = new Sach();
                    s.setMaSach(cursor.getInt(cursor.getColumnIndexOrThrow("maSach")));
                    s.setTenSach(cursor.getString(cursor.getColumnIndexOrThrow("tenSach")));
                    s.setMaLoai(cursor.getInt(cursor.getColumnIndexOrThrow("maLoai")));
                    s.setHinhAnh(cursor.getString(cursor.getColumnIndexOrThrow("hinhAnh")));
                    list.add(s);
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }
}