package com.example.quanlythuvien.DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.quanlythuvien.DataBase.DBHelper;
import com.example.quanlythuvien.Model.PhieuMuon;

import java.util.ArrayList;
import java.util.List;

public class PhieuMuonDAO {
    private SQLiteDatabase db;
    public  PhieuMuonDAO(Context context){
        DBHelper dbHelper = new DBHelper(context);
        db = dbHelper.getWritableDatabase();
    }

    //Them PhieuMuon
    public long insertPhieuMuon(PhieuMuon pm){
        ContentValues values = new ContentValues();
        values.put("maTT", pm.getMaTT());
        values.put("maTV", pm.getMaTV());
        values.put("maSach", pm.getMaSach());
        values.put("ngayMuon", pm.getNgayMuon());
        values.put("ngayTra", pm.getNgayTra());
        values.put("traSach", pm.getTraSach());
        return db.insert("PhieuMuon", null, values);
    }

    //Cap nhat TraSach
    public int updateTrangThaiTra(int maPM, int traSach){
        ContentValues values = new ContentValues();
        values.put("traSach", traSach);
        return  db.update("PhieuMuon", values, "maPM = ?",
                new String[]{String.valueOf(maPM)});
    }

    //Sua PhieuMuon
    public int updatePhieuMuon(PhieuMuon pm){
        ContentValues values = new ContentValues();
        values.put("maTT", pm.getMaTT());
        values.put("maTV", pm.getMaTV());
        values.put("maSach", pm.getMaSach());
        values.put("ngayMuon", pm.getNgayMuon());
        values.put("ngayTra", pm.getNgayTra());
        values.put("traSach", pm.getTraSach());
        return db.update("PhieuMuon", values, "maPM = ?",
                new String[]{String.valueOf(pm.getMaPM())});
    }

    //Xoa PhieuMuon
    public int deletePhieuMuon(int maPM){
        return db.delete("PhieuMuon", "maPM = ?",
                new String[]{String.valueOf(maPM)});
    }

    //Lay PhieuMuon tu db
    public List<PhieuMuon> getAllPhieuMuon(){
        List<PhieuMuon> list = new ArrayList<>();
        String sql =
                "SELECT pm.maPM, pm.maTT, pm.maTV, tv.hoTen, pm.maSach, s.tenSach, pm.ngayMuon, pm.ngayTra, pm.traSach " +
                "FROM PhieuMuon pm " +
                "JOIN ThanhVien tv ON pm.maTV = tv.maTV " +
                "JOIN Sach s ON pm.maSach = s.maSach";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor != null){
            if (cursor.moveToFirst()){
                do {
                    PhieuMuon pm = new PhieuMuon();
                    pm.setMaPM(cursor.getInt(cursor.getColumnIndexOrThrow("maPM")));
                    pm.setMaTT(cursor.getString(cursor.getColumnIndexOrThrow("maTT")));
                    pm.setMaTV(cursor.getInt(cursor.getColumnIndexOrThrow("maTV")));
                    pm.setTenTV(cursor.getString(cursor.getColumnIndexOrThrow("hoTen")));
                    pm.setMaSach(cursor.getInt(cursor.getColumnIndexOrThrow("maSach")));
                    pm.setTenSach(cursor.getString(cursor.getColumnIndexOrThrow("tenSach")));
                    pm.setNgayMuon(cursor.getString(cursor.getColumnIndexOrThrow("ngayMuon")));
                    pm.setNgayTra(cursor.getString(cursor.getColumnIndexOrThrow("ngayTra")));
                    pm.setTraSach(cursor.getInt(cursor.getColumnIndexOrThrow("traSach")));
                    list.add(pm);
                }while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }
}
