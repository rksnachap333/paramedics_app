package com.cloud.paramedics.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages session data storage using Android SharedPreferences.
 *
 * Provides methods to save, retrieve, and remove String, Int, and Boolean values,
 * as well as clearing all session entries.
 */
object SessionHandler {
    private val KEYNAME = "session"

    fun sharedPreferencesInstance(mContext: Context): SharedPreferences? {
        return mContext.getSharedPreferences(KEYNAME, Context.MODE_PRIVATE)
    }


    fun save(mContext: Context, key: String?, value: String?) {
        mContext.getSharedPreferences(KEYNAME, Context.MODE_PRIVATE).edit().putString(key, value)
            .apply()
    }


    fun saveInt(mContext: Context, key: String?, value: Int) {
        mContext.getSharedPreferences(KEYNAME, Context.MODE_PRIVATE).edit().putInt(key, value)
            .commit()
    }

    fun saveBoolean(mContext: Context, key: String?, value: Boolean) {
        mContext.getSharedPreferences(KEYNAME, Context.MODE_PRIVATE).edit().putBoolean(key, value)
            .commit()
    }

    fun getBoolean(mContext: Context, key: String?): Boolean {
        return mContext.getSharedPreferences(KEYNAME, Context.MODE_PRIVATE).getBoolean(key, false)
    }

    fun get(mContext: Context, key: String?): String? {
        return mContext.getSharedPreferences(KEYNAME, Context.MODE_PRIVATE).getString(key, null)
    }

    fun getInt(mContext: Context, key: String?): Int {
        return mContext.getSharedPreferences(KEYNAME, Context.MODE_PRIVATE).getInt(key, 0)
    }

    fun remove(mContext: Context, key: String?) {
        mContext.getSharedPreferences(KEYNAME, Context.MODE_PRIVATE).edit().remove(key).commit()
    }

    fun removeAll(mContext: Context) {
        mContext.getSharedPreferences(KEYNAME, Context.MODE_PRIVATE).edit().clear().commit()
    }

}