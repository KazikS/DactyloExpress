package ru.example.dactylo_express.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Менеджер сессий пользователя.
 * Сохраняет данные авторизации в SharedPreferences.
 */
public class SessionManager {

    private static final String PREF_NAME = "DactyloExpressSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_SERVICE_ID = "serviceId";
    private static final String KEY_FULL_NAME = "fullName";
    private static final String KEY_POSITION = "position";
    private static final String KEY_DEPARTMENT = "department";
    private static final String KEY_BIOMETRIC_ENABLED = "biometricEnabled";
    private static final String KEY_LOGIN_TIME = "loginTime";

    // Ключи для синхронизации
    private static final String KEY_LAST_SYNC_TIME = "lastSyncTime";
    private static final String KEY_LOCAL_RECORDS_COUNT = "localRecordsCount";
    private static final String KEY_LAST_UPDATE_TIME = "lastUpdateTime";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    private static SessionManager instance;

    private SessionManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Получить экземпляр SessionManager (Singleton)
     */
    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    /**
     * Создать сессию после успешной авторизации
     */
    public void createSession(String serviceId, String fullName,
                              String position, String department,
                              boolean biometricEnabled) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_SERVICE_ID, serviceId);
        editor.putString(KEY_FULL_NAME, fullName);
        editor.putString(KEY_POSITION, position);
        editor.putString(KEY_DEPARTMENT, department);
        editor.putBoolean(KEY_BIOMETRIC_ENABLED, biometricEnabled);
        editor.putLong(KEY_LOGIN_TIME, System.currentTimeMillis());
        editor.apply();
    }

    /**
     * Проверить, авторизован ли пользователь
     */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Получить служебный ID текущего пользователя
     */
    public String getServiceId() {
        return prefs.getString(KEY_SERVICE_ID, null);
    }

    /**
     * Получить ФИО текущего пользователя
     */
    public String getFullName() {
        return prefs.getString(KEY_FULL_NAME, "");
    }

    /**
     * Получить должность
     */
    public String getPosition() {
        return prefs.getString(KEY_POSITION, "");
    }

    /**
     * Получить подразделение
     */
    public String getDepartment() {
        return prefs.getString(KEY_DEPARTMENT, "");
    }

    /**
     * Проверить, включена ли биометрия для пользователя
     */
    public boolean isBiometricEnabled() {
        return prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false);
    }

    /**
     * Установить флаг биометрии
     */
    public void setBiometricEnabled(boolean enabled) {
        editor.putBoolean(KEY_BIOMETRIC_ENABLED, enabled);
        editor.apply();
    }

    /**
     * Время последнего входа
     */
    public long getLoginTime() {
        return prefs.getLong(KEY_LOGIN_TIME, 0);
    }

    // ========== МЕТОДЫ ДЛЯ СИНХРОНИЗАЦИИ ==========

    /**
     * Получить время последней синхронизации
     */
    public long getLastSyncTime() {
        return prefs.getLong(KEY_LAST_SYNC_TIME, 0);
    }

    /**
     * Установить время последней синхронизации
     */
    public void setLastSyncTime(long time) {
        editor.putLong(KEY_LAST_SYNC_TIME, time);
        editor.apply();
    }

    /**
     * Отметить синхронизацию как выполненную (текущее время)
     */
    public void markSyncCompleted() {
        setLastSyncTime(System.currentTimeMillis());
    }

    /**
     * Получить количество записей в локальном кэше
     */
    public int getLocalRecordsCount() {
        return prefs.getInt(KEY_LOCAL_RECORDS_COUNT, 0);
    }

    /**
     * Установить количество записей в локальном кэше
     */
    public void setLocalRecordsCount(int count) {
        editor.putInt(KEY_LOCAL_RECORDS_COUNT, count);
        editor.apply();
    }

    /**
     * Получить время последнего обновления локальных данных
     */
    public long getLastUpdateTime() {
        return prefs.getLong(KEY_LAST_UPDATE_TIME, 0);
    }

    /**
     * Установить время последнего обновления локальных данных
     */
    public void setLastUpdateTime(long time) {
        editor.putLong(KEY_LAST_UPDATE_TIME, time);
        editor.apply();
    }

    /**
     * Отметить обновление локальных данных (текущее время)
     */
    public void markDataUpdated() {
        setLastUpdateTime(System.currentTimeMillis());
    }

    // ========== ЗАВЕРШЕНИЕ СЕССИИ ==========

    /**
     * Завершить сессию (выход)
     */
    public void logout() {
        // Сохраняем serviceId для биометрии
        String savedServiceId = getServiceId();
        boolean biometricEnabled = isBiometricEnabled();

        // Сохраняем данные синхронизации (не теряются при выходе)
        long lastSyncTime = getLastSyncTime();
        int localRecordsCount = getLocalRecordsCount();
        long lastUpdateTime = getLastUpdateTime();

        editor.clear();

        // Оставляем данные для биометрической авторизации
        if (biometricEnabled && savedServiceId != null) {
            editor.putString(KEY_SERVICE_ID, savedServiceId);
            editor.putBoolean(KEY_BIOMETRIC_ENABLED, true);
        }

        // Восстанавливаем данные синхронизации
        editor.putLong(KEY_LAST_SYNC_TIME, lastSyncTime);
        editor.putInt(KEY_LOCAL_RECORDS_COUNT, localRecordsCount);
        editor.putLong(KEY_LAST_UPDATE_TIME, lastUpdateTime);

        editor.apply();
    }

    /**
     * Полная очистка всех данных
     */
    public void clearAll() {
        editor.clear();
        editor.apply();
    }
}