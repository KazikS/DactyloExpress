package ru.example.dactylo_express.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.AppDatabase;
import ru.example.dactylo_express.data.database.entity.User;
import ru.example.dactylo_express.ui.auth.LoginActivity;
import ru.example.dactylo_express.util.SessionManager;

/**
 * Экран профиля пользователя.
 */
public class ProfileActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy в HH:mm", Locale.getDefault());

    // Views
    private ImageView btnBack;
    private TextView tvAvatarLetter;
    private TextView tvFullName;
    private TextView tvPosition;
    private TextView tvServiceId;
    private TextView tvDepartment;
    private TextView tvLastLogin;
    private TextView tvCreatedAt;
    private SwitchMaterial switchBiometric;
    private MaterialButton btnChangePassword;
    private MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = SessionManager.getInstance(this);

        initViews();
        setupListeners();
        loadUserData();
    }

    private void initViews() {
        // Header
        btnBack = findViewById(R.id.btn_back);
        TextView tvHeaderTitle = findViewById(R.id.header_title);
        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText("Профиль");
        }

        // Аватар и основная информация
        tvAvatarLetter = findViewById(R.id.tv_avatar_letter);
        tvFullName = findViewById(R.id.tv_full_name);
        tvPosition = findViewById(R.id.tv_position);

        // Детали профиля
        tvServiceId = findViewById(R.id.tv_service_id);
        tvDepartment = findViewById(R.id.tv_department);
        tvLastLogin = findViewById(R.id.tv_last_login);
        tvCreatedAt = findViewById(R.id.tv_created_at);

        // Настройки
        switchBiometric = findViewById(R.id.switch_biometric);

        // Кнопки
        btnChangePassword = findViewById(R.id.btn_change_password);
        btnLogout = findViewById(R.id.btn_logout);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        switchBiometric.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                updateBiometricSetting(isChecked);
            }
        });

        btnChangePassword.setOnClickListener(v -> {
            showChangePasswordDialog();
        });

        btnLogout.setOnClickListener(v -> {
            showLogoutConfirmationDialog();
        });
    }

    private void loadUserData() {
        // Загружаем из SessionManager (быстро)
        String fullName = sessionManager.getFullName();
        String position = sessionManager.getPosition();
        String department = sessionManager.getDepartment();
        String serviceId = sessionManager.getServiceId();
        boolean biometricEnabled = sessionManager.isBiometricEnabled();

        // Устанавливаем данные
        tvFullName.setText(fullName != null && !fullName.isEmpty() ? fullName : "Не указано");
        tvPosition.setText(position != null && !position.isEmpty() ? position : "Не указана");
        tvServiceId.setText(serviceId != null ? serviceId : "—");
        tvDepartment.setText(department != null && !department.isEmpty() ? department : "Не указано");
        switchBiometric.setChecked(biometricEnabled);

        // Аватар — первая буква имени
        if (fullName != null && !fullName.isEmpty()) {
            tvAvatarLetter.setText(String.valueOf(fullName.charAt(0)).toUpperCase());
        } else {
            tvAvatarLetter.setText("?");
        }

        // Загружаем дополнительные данные из БД (асинхронно)
        loadUserFromDatabase(serviceId);
    }

    private void loadUserFromDatabase(String serviceId) {
        if (serviceId == null) return;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);
            User user = db.userDao().getUserByServiceId(serviceId);

            if (user != null) {
                runOnUiThread(() -> {
                    // Последний вход
                    long lastLogin = user.getLastLogin();
                    if (lastLogin > 0) {
                        tvLastLogin.setText(dateFormat.format(new Date(lastLogin)));
                    } else {
                        tvLastLogin.setText("Первый вход");
                    }

                    // Дата регистрации
                    long createdAt = user.getCreatedAt();
                    if (createdAt > 0) {
                        tvCreatedAt.setText(dateFormat.format(new Date(createdAt)));
                    } else {
                        tvCreatedAt.setText("—");
                    }
                });
            }
        });
    }

    private void updateBiometricSetting(boolean enabled) {
        String serviceId = sessionManager.getServiceId();
        if (serviceId == null) return;

        // Обновляем в SessionManager
        sessionManager.setBiometricEnabled(enabled);

        // Обновляем в БД
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);
            db.userDao().setBiometricEnabled(serviceId, enabled);

            runOnUiThread(() -> {
                String message = enabled
                        ? "Вход по отпечатку включён"
                        : "Вход по отпечатку отключён";
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void showChangePasswordDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);

        TextView etCurrentPassword = dialogView.findViewById(R.id.et_current_password);
        TextView etNewPassword = dialogView.findViewById(R.id.et_new_password);
        TextView etConfirmPassword = dialogView.findViewById(R.id.et_confirm_password);

        new AlertDialog.Builder(this)
                .setTitle("Изменить пароль")
                .setView(dialogView)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String currentPassword = etCurrentPassword.getText().toString();
                    String newPassword = etNewPassword.getText().toString();
                    String confirmPassword = etConfirmPassword.getText().toString();

                    if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                        Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!newPassword.equals(confirmPassword)) {
                        Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (newPassword.length() < 6) {
                        Toast.makeText(this, "Пароль должен быть не менее 6 символов", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    changePassword(currentPassword, newPassword);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void changePassword(String currentPassword, String newPassword) {
        String serviceId = sessionManager.getServiceId();
        if (serviceId == null) return;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);
            User user = db.userDao().getUserByServiceId(serviceId);

            if (user == null) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Ошибка: пользователь не найден", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            // Проверяем текущий пароль
            String currentHash = ru.example.dactylo_express.util.PasswordUtils.hashPassword(currentPassword);
            if (!currentHash.equals(user.getPasswordHash())) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Неверный текущий пароль", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            // Обновляем пароль
            String newHash = ru.example.dactylo_express.util.PasswordUtils.hashPassword(newPassword);
            user.setPasswordHash(newHash);
            db.userDao().update(user);

            runOnUiThread(() -> {
                Toast.makeText(this, "Пароль успешно изменён", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Выход")
                .setMessage("Вы уверены, что хотите выйти из аккаунта?")
                .setPositiveButton("Выйти", (dialog, which) -> {
                    logout();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void logout() {
        sessionManager.logout();

        // Переходим на экран авторизации
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}