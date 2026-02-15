package ru.example.dactylo_express.util;

import android.content.Context;
import android.content.SharedPreferences;

public class CaseManager {

    private static final String PREF_NAME = "cases_pref";
    private static final String KEY_LAST_ID = "last_case_id";

    private SharedPreferences prefs;

    public CaseManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public int getLastCaseId() {
        return prefs.getInt(KEY_LAST_ID, 0);
    }

    public int createNewCase() {
        int newId = getLastCaseId() + 1;
        prefs.edit().putInt(KEY_LAST_ID, newId).apply();
        return newId;
    }
    public void resetCases() {
        prefs.edit().putInt(KEY_LAST_ID, 0).apply();
    }
}
