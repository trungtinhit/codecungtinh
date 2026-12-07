package com.example.quanlythuvien.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlythuvien.DataBase.DBHelper;
import com.example.quanlythuvien.Model.ThanhVien;

import java.util.ArrayList;
import java.util.List;

public class ThanhVienDAO {
    private SQLiteDatabase db;
    public ThanhVienDAO(Context context){
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    //Them ThanhVien
    public long insertThanhVien(ThanhVien tv){
        ContentValues values = new ContentValues();
        values.put("hoTen", tv.getHoTen());
        values.put("gioiTinh", tv.getGioiTinh());
        values.put("namSinh", tv.getNamSinh());
        return db.insert("ThanhVien",null, values);
    }

    //Sua ThanhVien
    public int updateThanhVien(ThanhVien tv){
        ContentValues values = new ContentValues();
        values.put("hoTen", tv.getHoTen());
        values.put("gioiTinh", tv.getGioiTinh());
        values.put("namSinh", tv.getNamSinh());
        return db.update("ThanhVien", values, "maTV = ?",
                new String[]{String.valueOf(tv.getMaTV())});
    }

    //Xoa ThanhVien
    public int deleteThanhVien(int maTV){
        return db.delete("ThanhVien", "maTV = ?",
                new String[]{String.valueOf(maTV)});
    }

    //Lay ThanhVien tu DB
    public List<ThanhVien> getAllThanhVien(){
        List<ThanhVien> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM ThanhVien", null);
        if (cursor != null){
            if (cursor.moveToFirst()){
               do{
                   ThanhVien tv = new ThanhVien();
                   tv.setMaTV(cursor.getInt(cursor.getColumnIndexOrThrow("maTV")));
                   tv.setHoTen(cursor.getString(cursor.getColumnIndexOrThrow("hoTen")));
                   tv.setGioiTinh(cursor.getString(cursor.getColumnIndexOrThrow("gioiTinh")));
                   tv.setNamSinh(cursor.getString(cursor.getColumnIndexOrThrow("namSinh")));
                   list.add(tv);
               }while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }
}