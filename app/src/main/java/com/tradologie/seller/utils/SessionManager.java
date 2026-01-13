package com.tradologie.supplier.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Created by android on 28/03/18.
 */

public class SessionManager {

    public static String TradoAPI = "https://api.tradologie.com/Supplier/";

    private static final String SHARED_PREF_NAME = "MyPref";

    private static final String KEY_DOCUMENTURL = "documentURl";
    private static final String KEY_DOCUMENT_EXTENSION = "documentExtension";
    private static final String KEY_DOCUMENT_NAME = "documentName";

    public static void setDocumentUrl(Context context, String vendorDocument) {
        SharedPreferences preferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_DOCUMENTURL, vendorDocument);
        editor.apply();
    }

    public static String getDocumentUrl(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        return preferences.getString(KEY_DOCUMENTURL, "");
    }

    public static void setDocumentExtension(Context context, String extension) {
        SharedPreferences preferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_DOCUMENT_EXTENSION, extension);
        editor.apply();
    }

    public static String getDocumentExtension(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        return preferences.getString(KEY_DOCUMENT_EXTENSION, "");
    }
    public static void setDocumentName(Context context, String docName) {
        SharedPreferences preferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString(KEY_DOCUMENT_NAME, docName);
        editor.apply();
    }

    public static String getDocumentName(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(SHARED_PREF_NAME, Context.MODE_PRIVATE);
        return preferences.getString(KEY_DOCUMENT_NAME, "");
    }
}
