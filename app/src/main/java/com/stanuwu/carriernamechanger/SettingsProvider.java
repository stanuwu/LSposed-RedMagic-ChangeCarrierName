package com.stanuwu.carriernamechanger;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

/** Read-only bridge that lets the scoped SystemUI process access module settings. */
public final class SettingsProvider extends ContentProvider {
    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        if (!"getCarrierText".equals(method)) {
            return null;
        }
        Context context = getContext();
        if (context == null) {
            return null;
        }
        SharedPreferences prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
        Bundle result = new Bundle();
        result.putBoolean("enabled", prefs.getBoolean("enabled", false));
        result.putString("carrier_text", prefs.getString("carrier_text", ""));
        return result;
    }

    @Override public String getType(Uri uri) { return null; }
    @Override public Cursor query(Uri uri, String[] projection, String selection,
                                  String[] selectionArgs, String sortOrder) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String selection,
                                String[] selectionArgs) { throw new UnsupportedOperationException(); }
}
