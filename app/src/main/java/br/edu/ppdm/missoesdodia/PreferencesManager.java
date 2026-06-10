package br.edu.ppdm.missoesdodia;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferencesManager {
    private final SharedPreferences sharedPreferences;

    public PreferencesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(AppConstants.PREFS_NAME, Context.MODE_PRIVATE);
    }

    public String getOperatorName() {
        return sharedPreferences.getString(AppConstants.PREF_OPERATOR_NAME, "Operador");
    }

    public void setOperatorName(String operatorName) {
        sharedPreferences.edit().putString(AppConstants.PREF_OPERATOR_NAME, operatorName).apply();
    }

    public int getSortMode() {
        return sharedPreferences.getInt(AppConstants.PREF_SORT_MODE, AppConstants.SORT_RECENT);
    }

    public void setSortMode(int sortMode) {
        sharedPreferences.edit().putInt(AppConstants.PREF_SORT_MODE, sortMode).apply();
    }

    public boolean isAutoRadarEnabled() {
        return sharedPreferences.getBoolean(AppConstants.PREF_AUTO_RADAR, false);
    }

    public void setAutoRadarEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean(AppConstants.PREF_AUTO_RADAR, enabled).apply();
    }

    public long getLastSignalAt() {
        return sharedPreferences.getLong(AppConstants.PREF_LAST_SIGNAL_AT, 0L);
    }

    public void setLastSignalAt(long timestamp) {
        sharedPreferences.edit().putLong(AppConstants.PREF_LAST_SIGNAL_AT, timestamp).apply();
    }
}

