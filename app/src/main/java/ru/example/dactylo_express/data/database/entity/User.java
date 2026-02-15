package ru.example.dactylo_express.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity класс представляющий пользователя в базе данных.
 * Таблица: users
 */
@Entity(tableName = "users")
public class User {

    @PrimaryKey
    @NonNull
    @ColumnInfo(name = "service_id")
    private String serviceId;

    @ColumnInfo(name = "password_hash")
    private String passwordHash;

    @ColumnInfo(name = "full_name")
    private String fullName;

    @ColumnInfo(name = "position")
    private String position;

    @ColumnInfo(name = "department")
    private String department;

    @ColumnInfo(name = "biometric_enabled")
    private boolean biometricEnabled;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @ColumnInfo(name = "last_login")
    private long lastLogin;

    public User(@NonNull String serviceId, String passwordHash) {
        this.serviceId = serviceId;
        this.passwordHash = passwordHash;
        this.createdAt = System.currentTimeMillis();
        this.biometricEnabled = false;
    }

    @NonNull
    public String getServiceId() {
        return serviceId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPosition() {
        return position;
    }

    public String getDepartment() {
        return department;
    }

    public boolean isBiometricEnabled() {
        return biometricEnabled;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public long getLastLogin() {
        return lastLogin;
    }

    public void setServiceId(@NonNull String serviceId) {
        this.serviceId = serviceId;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setBiometricEnabled(boolean biometricEnabled) {
        this.biometricEnabled = biometricEnabled;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public void setLastLogin(long lastLogin) {
        this.lastLogin = lastLogin;
    }
}
