package ru.example.dactylo_express.data.repository;
import android.app.Application;

import androidx.lifecycle.LiveData;

import ru.example.dactylo_express.data.database.AppDatabase;
import ru.example.dactylo_express.data.database.dao.UserDao;
import ru.example.dactylo_express.data.database.entity.User;
import ru.example.dactylo_express.util.PasswordUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Репозиторий для работы с пользователями.
 * Абстрагирует источники данных от ViewModel.
 */
public class UserRepository {

    private final UserDao userDao;
    private final ExecutorService executorService;

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    public interface SimpleCallback {
        void onComplete(boolean success);
    }

    public UserRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        userDao = db.userDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Аутентификация пользователя по ID и паролю
     */
    public void authenticate(String serviceId, String password, AuthCallback callback) {
        executorService.execute(() -> {
            try {
                String passwordHash = PasswordUtils.hashPassword(password);
                User user = userDao.authenticate(serviceId, passwordHash);

                if (user != null) {
                    // Обновляем время последнего входа
                    userDao.updateLastLogin(serviceId, System.currentTimeMillis());
                    callback.onSuccess(user);
                } else {
                    callback.onError("Неверный ID или пароль");
                }
            } catch (Exception e) {
                callback.onError("Ошибка аутентификации: " + e.getMessage());
            }
        });
    }

    /**
     * Получить пользователя по ID (для биометрической авторизации)
     */
    public void getUserByServiceId(String serviceId, AuthCallback callback) {
        executorService.execute(() -> {
            try {
                User user = userDao.getUserByServiceId(serviceId);
                if (user != null) {
                    userDao.updateLastLogin(serviceId, System.currentTimeMillis());
                    callback.onSuccess(user);
                } else {
                    callback.onError("Пользователь не найден");
                }
            } catch (Exception e) {
                callback.onError("Ошибка: " + e.getMessage());
            }
        });
    }

    /**
     * Проверить существование пользователя
     */
    public void checkUserExists(String serviceId, SimpleCallback callback) {
        executorService.execute(() -> {
            boolean exists = userDao.userExists(serviceId);
            callback.onComplete(exists);
        });
    }

    /**
     * Включить/выключить биометрию для пользователя
     */
    public void setBiometricEnabled(String serviceId, boolean enabled, SimpleCallback callback) {
        executorService.execute(() -> {
            try {
                userDao.setBiometricEnabled(serviceId, enabled);
                callback.onComplete(true);
            } catch (Exception e) {
                callback.onComplete(false);
            }
        });
    }

    /**
     * Получить всех пользователей (LiveData)
     */
    public LiveData<List<User>> getAllUsers() {
        return userDao.getAllUsers();
    }

    /**
     * Вставить нового пользователя
     */
    public void insert(User user, SimpleCallback callback) {
        executorService.execute(() -> {
            try {
                userDao.insert(user);
                callback.onComplete(true);
            } catch (Exception e) {
                callback.onComplete(false);
            }
        });
    }

    /**
     * Обновить пользователя
     */
    public void update(User user, SimpleCallback callback) {
        executorService.execute(() -> {
            try {
                userDao.update(user);
                callback.onComplete(true);
            } catch (Exception e) {
                callback.onComplete(false);
            }
        });
    }

    /**
     * Изменить пароль пользователя
     */
    public void changePassword(String serviceId, String oldPassword,
                               String newPassword, SimpleCallback callback) {
        executorService.execute(() -> {
            try {
                String oldHash = PasswordUtils.hashPassword(oldPassword);
                User user = userDao.authenticate(serviceId, oldHash);

                if (user != null) {
                    user.setPasswordHash(PasswordUtils.hashPassword(newPassword));
                    userDao.update(user);
                    callback.onComplete(true);
                } else {
                    callback.onComplete(false);
                }
            } catch (Exception e) {
                callback.onComplete(false);
            }
        });
    }
}