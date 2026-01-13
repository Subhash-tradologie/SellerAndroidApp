package com.tradologie.supplier.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.tradologie.supplier.other.AccountData;

import java.util.ArrayList;

/**
 * Created by designer3 on 6/1/2017.
 */

public class STradoDB extends SQLiteOpenHelper {
    private static final int DATABASE_VERSION = 7;
    private static final String DATABASE_NAME = "sTradoDB";

    /*Create table user Information*/
    private static final String TABLE_SUPPLIER_LOCAL = "sTrado_SupplierDetails";
    private static final String KEY_VENDERID = "venderID";
    private static final String KEY_VENDERNAME = "VendorName";
    private static final String KEY_USERID = "userID";
    private static final String KEY_SUPPLIER_TOKEN = "token";
    private static final String KEY_SELLER_TIMEZONE = "SellerTimeZone";
    private static final String KEY_REGISTRATION_STATUS = "RegistrationStatus";
    private static final String KEY_CHECKED_STATUS = "checkedStatus";
    private static final String KEY_MOBILE = "mobile";


    /*Create table for notification Status*/
    private static final String TABLE_NOTIFICATION_LOCAL = "tableNegotiation";
    private static final String KEY_NEGOTIATIONCODE = "negotiationCode";
    private static final String KEY_STATUS = "status";


    public STradoDB(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        //1
        String CREATE_TABLE_USER = "CREATE TABLE IF NOT EXISTS  " + TABLE_SUPPLIER_LOCAL + "("
                + KEY_VENDERID + " TEXT,"
                + KEY_VENDERNAME + " TEXT,"
                + KEY_USERID + " TEXT,"
                + KEY_SUPPLIER_TOKEN + " TEXT,"
                + KEY_SELLER_TIMEZONE + " TEXT,"
                + KEY_REGISTRATION_STATUS + " TEXT,"
                + KEY_CHECKED_STATUS + " TEXT,"
                + KEY_MOBILE + " TEXT"
                + ")";

        db.execSQL(CREATE_TABLE_USER);

        // 2
        String CREATE_TABLE_NOTIFICATION = "CREATE TABLE IF NOT EXISTS " + TABLE_NOTIFICATION_LOCAL + "("
                + KEY_NEGOTIATIONCODE + " TEXT,"
                + KEY_STATUS + " TEXT"
                + ")";
        db.execSQL(CREATE_TABLE_NOTIFICATION);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldversion, int newversion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUPPLIER_LOCAL);
        onCreate(db);
    }

    public void deleteUserDetails() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUPPLIER_LOCAL);
        onCreate(db);
        db.close();
    }


    public void deleteNegotiationDetails() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATION_LOCAL);
        onCreate(db);
        db.close();
    }

    public void insertUserInfo(String vendorID, String vendorName, String userID, String APIVerificationCode,
                               String sellerTimeZone, String registrationStatus,String checkedStatus, String mobile) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues value = new ContentValues();
        value.put(KEY_VENDERID, vendorID);
        value.put(KEY_VENDERNAME, vendorName);
        value.put(KEY_USERID, userID);
        value.put(KEY_SUPPLIER_TOKEN, APIVerificationCode);
        value.put(KEY_SELLER_TIMEZONE, sellerTimeZone);
        value.put(KEY_REGISTRATION_STATUS, registrationStatus);
        value.put(KEY_CHECKED_STATUS,checkedStatus);
        value.put(KEY_MOBILE, mobile);
        db.insert(TABLE_SUPPLIER_LOCAL, null, value);
        db.close();
    }

    public void updateRegistrationStatus(String VendorID, String registrationStatus ){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues value = new ContentValues();
        value.put(KEY_REGISTRATION_STATUS, registrationStatus);
        db.update(TABLE_SUPPLIER_LOCAL,value,KEY_VENDERID + " = '" +VendorID +"'",null);
    }

    public void updateMobileNumber(String vendorId, String mobile) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(KEY_MOBILE, mobile);
        db.update(TABLE_SUPPLIER_LOCAL, cv, KEY_VENDERID + " = '" + vendorId + "'", null);
    }

    public String getRegistrationStatus() {
        String regStatus = "";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + KEY_REGISTRATION_STATUS + " FROM " + TABLE_SUPPLIER_LOCAL + " WHERE " + KEY_CHECKED_STATUS +" = 'true'", null);
        if (cursor.moveToFirst()) {
            do {
                regStatus = cursor.getString(cursor.getColumnIndex(KEY_REGISTRATION_STATUS));
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return regStatus;
    }

    public String getSupplierName() {
        String supplierName = null;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + KEY_VENDERNAME + " FROM " + TABLE_SUPPLIER_LOCAL + " WHERE " + KEY_CHECKED_STATUS +" = 'true'", null);
        if (cursor.moveToFirst()) {
            do {
                supplierName = cursor.getString(cursor.getColumnIndex(KEY_VENDERNAME));
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return supplierName;
    }

    public String getMobile() {
        String mobile = "";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + KEY_MOBILE + " FROM " + TABLE_SUPPLIER_LOCAL + " WHERE " + KEY_CHECKED_STATUS +" = 'true'", null);
        if (cursor.moveToFirst()) {
            do {
                mobile = cursor.getString(cursor.getColumnIndex(KEY_MOBILE));
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return mobile;
    }


    public String getVenderID() {
        String venderID = "";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + KEY_VENDERID + " FROM " + TABLE_SUPPLIER_LOCAL+ " WHERE " + KEY_CHECKED_STATUS +" = 'true'", null);
        if (cursor.moveToFirst()) {
            do {
                venderID = cursor.getString(cursor.getColumnIndex(KEY_VENDERID));
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return venderID;
    }

    public String getToken() {
        String logstatus = "";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + KEY_SUPPLIER_TOKEN + " FROM " + TABLE_SUPPLIER_LOCAL + " WHERE " + KEY_CHECKED_STATUS + "= 'true'" , null);
        if (cursor.moveToFirst()) {
            do {
                logstatus = cursor.getString(cursor.getColumnIndex(KEY_SUPPLIER_TOKEN));
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return logstatus;
    }

    public String getTimeZone() {
        String logstatus = "";
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + KEY_SELLER_TIMEZONE + " FROM " + KEY_SUPPLIER_TOKEN, null);
        if (cursor.moveToFirst()) {
            do {
                logstatus = cursor.getString(cursor.getColumnIndex(KEY_SELLER_TIMEZONE));
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return logstatus;
    }

    public int countSupplier() {
        SQLiteDatabase db = this.getWritableDatabase();
        int count = 0;
        String selectQuery = "SELECT * FROM " + TABLE_SUPPLIER_LOCAL;
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                count = cursor.getCount();
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        ////db.close();

        return count;
    }

    public int countVender(String code) {
        int countValue = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT COUNT (*) FROM " + TABLE_SUPPLIER_LOCAL + " WHERE " + KEY_VENDERID + " = '" + code + "'";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (null != cursor) {
            if (cursor.moveToFirst() && 0 < cursor.getCount()) {
                countValue = cursor.getInt(0);
            }
        }
        cursor.close();
        db.close();
        return countValue;
    }

    public int countNegotiation(String code) {
        int countValue = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT COUNT (*) FROM " + TABLE_NOTIFICATION_LOCAL + " WHERE " + KEY_NEGOTIATIONCODE + " = '" + code + "'";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (null != cursor) {
            if (cursor.moveToFirst() && 0 < cursor.getCount()) {
                countValue = cursor.getInt(0);
            }
        }
        cursor.close();
        db.close();
        return countValue;
    }

    public void insertNotificationStaus(String Code, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(KEY_NEGOTIATIONCODE, Code);
        cv.put(KEY_STATUS, status);
        db.insert(TABLE_NOTIFICATION_LOCAL, null, cv);
        db.close();
    }

    public void updateNotificationStaus(String Code, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(KEY_STATUS, status);
        db.update(TABLE_NOTIFICATION_LOCAL, cv, KEY_NEGOTIATIONCODE + " = '" + Code + "'", null);
        db.close();
    }

    public String getNegotiationStatus(String code) {
        String values = "";
        SQLiteDatabase db = this.getWritableDatabase();
        String SelectQury = "SELECT " + KEY_STATUS + " FROM " + TABLE_NOTIFICATION_LOCAL + " WHERE " + KEY_NEGOTIATIONCODE + " ='" + code + "'";
        Cursor cursor = db.rawQuery(SelectQury, null);
        if (cursor.moveToFirst()) {
            do {
                values = cursor.getString(cursor.getColumnIndex(KEY_STATUS));
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        return values;
    }

    public ArrayList<AccountData> getAccountDetails() {
        String selectQuery = "SELECT  * FROM " + TABLE_SUPPLIER_LOCAL;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        ArrayList<AccountData> datalist = new ArrayList<AccountData>();
        if (cursor.moveToFirst()) {
            AccountData pd = null;
            do {
                pd = new AccountData(cursor.getString(cursor.getColumnIndex(KEY_VENDERID)),
                        cursor.getString(cursor.getColumnIndex(KEY_VENDERNAME)),
                        cursor.getString(cursor.getColumnIndex(KEY_USERID)),
                        Boolean.parseBoolean(cursor.getString(cursor.getColumnIndex(KEY_CHECKED_STATUS))));
                datalist.add(pd);
            }
            while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return datalist;
    }
    public void updateCheckedStatus(String values, String whrValue) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(KEY_CHECKED_STATUS, values);
        db.update(TABLE_SUPPLIER_LOCAL, cv, KEY_CHECKED_STATUS + " = '" + whrValue + "'", null);
        db.close();
    }

    public void updateCheckedStatusByID(String values) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(KEY_CHECKED_STATUS, "true");
        db.update(TABLE_SUPPLIER_LOCAL, cv, KEY_VENDERID + " = '" + values + "'", null);
        db.close();
    }
    public void deleteActiveAccount(String value){
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SUPPLIER_LOCAL, KEY_CHECKED_STATUS + " = '" + value + "'", null);
    }
}
