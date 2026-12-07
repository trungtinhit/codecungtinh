package com.example.quanlythuvien.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlythuvien.DataBase.DBHelper;
import com.example.quanlythuvien.Model.ThuThu;

public class ThuThuDAO {
    private SQLiteDatabase db;

    public ThuThuDAO(Context context){
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }
    //Kiem tra thuthu
    public boolean checkLogin(String maTT, String matKhau){
        Cursor cursor = db.rawQuery(
                "SELECT * FROM ThuThu WHERE maTT = ? AND matKhau = ?",
                new String[]{maTT, matKhau});
        boolean tonTai = (cursor.getCount() > 0);
        cursor.close();
        return  tonTai;
    }

    //Them thuthu
    public long insertTT(ThuThu tt){
        ContentValues values = new ContentValues();
        values.put("maTT", tt.getMaTT());
        values.put("hoTen", tt.getHoTen());
        values.put("matKhau", tt.getMatKhau());
        return  db.insert("ThuThu",null, values);
    }

    //Doi mk thuthu
    public int updatePass(String maTT, String matKhauMoi){
        ContentValues values = new ContentValues();
        values.put("matKhau", matKhauMoi);
        return db.update("ThuThu", values, "maTT = ?", new String[]{maTT});
    }

    //Lay tt thuthu
    public ThuThu getThuThuByID(String maTT){
        ThuThu tt = null;
        Cursor cursor = db.rawQuery(
                "SELECT * FROM ThuThu WHERE maTT = ?", new String[]{maTT}
        );
        if (cursor != null){
            if (cursor.moveToFirst()){
                tt = new ThuThu();
                tt.setMaTT(cursor.getString(cursor.getColumnIndexOrThrow("maTT")));
                tt.setHoTen(cursor.getString(cursor.getColumnIndexOrThrow("hoTen")));
                tt.setMatKhau(cursor.getString(cursor.getColumnIndexOrThrow("matKhau")));
            }
            cursor.close();
        }
        return tt;
    }

}
