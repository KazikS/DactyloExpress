package ru.example.dactylo_express.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import ru.example.dactylo_express.data.database.entity.User;

import java.util.List;

/**
 * Data Access Object для работы с таблицей пользователей.
 * Содержит все SQL-запросы для CRUD операций.
 */
@Dao
public interface UserDao {

    /**
     * Вставка нового пользователя
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(User user);

    /**
     * Обновление данных пользователя
     */
    @Update
    void update(User user);

    /**
     * Удаление пользователя
     */
    @Delete
    void delete(User user);

    /**
     * Получить пользователя по служебному ID
     */
    @Query("SELECT * FROM users WHERE service_id = :serviceId LIMIT 1")
    User getUserByServiceId(String serviceId);

    /**
     * Получить пользователя по служебному ID (LiveData для наблюдения)
     */
    @Query("SELECT * FROM users WHERE service_id = :serviceId LIMIT 1")
    LiveData<User> getUserByServiceIdLive(String serviceId);

    /**
     * Проверка существования пользователя
     */
    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE service_id = :serviceId)")
    boolean userExists(String serviceId);

    /**
     * Аутентификация: проверка ID и хэша пароля
     */
    @Query("SELECT * FROM users WHERE service_id = :serviceId AND password_hash = :passwordHash LIMIT 1")
    User authenticate(String serviceId, String passwordHash);

    /**
     * Обновить время последнего входа
     */
    @Query("UPDATE users SET last_login = :timestamp WHERE service_id = :serviceId")
    void updateLastLogin(String serviceId, long timestamp);

    /**
     * Включить/выключить биометрию для пользователя
     */
    @Query("UPDATE users SET biometric_enabled = :enabled WHERE service_id = :serviceId")
    void setBiometricEnabled(String serviceId, boolean enabled);

    /**
     * Получить всех пользователей (для админки, если понадобится)
     */
    @Query("SELECT * FROM users ORDER BY full_name ASC")
    LiveData<List<User>> getAllUsers();

    /**
     * Получить количество пользователей
     */
    @Query("SELECT COUNT(*) FROM users")
    int getUserCount();

    /**
     * Удалить всех пользователей (для тестирования)
     */
    @Query("DELETE FROM users")
    void deleteAll();
}
