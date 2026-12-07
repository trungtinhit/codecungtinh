package com.example.quanlythuvien.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlythuvien.DataBase.DBHelper;
import com.example.quanlythuvien.Model.LoaiSach;

import java.util.ArrayList;
import java.util.List;

public class LoaiSachDAO {
    private SQLiteDatabase db;
    public LoaiSachDAO(Context context){
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    //Them LoaiSach
    public long insertLoaiSach(LoaiSach ls){
        ContentValues values = new ContentValues();
        values.put("tenLoai", ls.getTenLoai());
        return db.insert("LoaiSach", null, values);

        /*String sql = "INSERT INTO LoaiSach VALUES(null, "*/
    }

    //Sua LoaiSach
    public int updateLoaiSach(LoaiSach ls){
        ContentValues values = new ContentValues();
        values.put("tenLoai", ls.getTenLoai());
        return db.update("LoaiSach", values, "maLoai = ?",
                new String[]{String.valueOf(ls.getMaLoai())});
    }

    //Xoa LoaiSach
    public int deleteLoaiSach(int maLoai){
        return db.delete("LoaiSach", "maLoai = ?",
                new String[]{String.valueOf(maLoai)});
    }

    //Lay LoaiSach tu db
    public List<LoaiSach> getAllLoaiSach(){
        List<LoaiSach> list = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM LoaiSach", null);
        if (cursor != null){
            if (cursor.moveToFirst()){
                do{
                    LoaiSach ls = new LoaiSach();
                    ls.setMaLoai(cursor.getInt(cursor.getColumnIndexOrThrow("maLoai")));
                    ls.setTenLoai(cursor.getString(cursor.getColumnIndexOrThrow("tenLoai")));
                    list.add(ls);
                }while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }
}
