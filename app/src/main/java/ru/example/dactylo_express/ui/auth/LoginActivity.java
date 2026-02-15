package ru.example.dactylo_express.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.User;
import ru.example.dactylo_express.ui.main.MainActivity;
import ru.example.dactylo_express.util.BiometricHelper;
import ru.example.dactylo_express.util.SessionManager;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Activity для экрана авторизации.
 * Поддерживает вход по паролю и биометрии.
 */
public class LoginActivity extends AppCompatActivity {

    private LoginViewModel viewModel;
    private SessionManager sessionManager;
    private BiometricHelper biometricHelper;

    // UI элементы
    private TextInputEditText inputId;
    private TextInputEditText inputPwd;
    private MaterialButton btnLogin;
    private MaterialButton btnBiometric;
    private ProgressBar progressBar;
    private View rootView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Инициализация
        sessionManager = SessionManager.getInstance(this);
        biometricHelper = new BiometricHelper(this);
        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        // Проверяем, авторизован ли уже пользователь
        if (sessionManager.isLoggedIn()) {
            navigateToMain();
            return;
        }

        initViews();
        setupClickListeners();
        observeViewModel();
    }

    /**
     * Инициализация UI элементов
     */
    private void initViews() {
        rootView = findViewById(android.R.id.content);
        inputId = findViewById(R.id.input_id);
        inputPwd = findViewById(R.id.input_pwd);
        btnLogin = findViewById(R.id.btn_login);
        btnBiometric = findViewById(R.id.btn_biometric);

        // Добавьте ProgressBar в ваш layout, если его нет
        // progressBar = findViewById(R.id.progress_bar);

        // Проверяем доступность биометрии
        if (!biometricHelper.isBiometricAvailable()) {
            btnBiometric.setEnabled(false);
            btnBiometric.setAlpha(0.5f);
        }

        // Если есть сохраненный ID для биометрии, подставляем его
        String savedId = sessionManager.getServiceId();
        if (savedId != null && sessionManager.isBiometricEnabled()) {
            inputId.setText(savedId);
        }
    }

    /**
     * Настройка обработчиков нажатий
     */
    private void setupClickListeners() {
        // Кнопка "Войти"
        btnLogin.setOnClickListener(v -> {
            String serviceId = inputId.getText() != null ?
                    inputId.getText().toString() : "";
            String password = inputPwd.getText() != null ?
                    inputPwd.getText().toString() : "";

            viewModel.login(serviceId, password);
        });

        // Кнопка "Войти по отпечатку"
        btnBiometric.setOnClickListener(v -> {
            String serviceId = inputId.getText() != null ?
                    inputId.getText().toString().trim() : "";

            // Сначала проверяем, введен ли ID
            if (serviceId.isEmpty()) {
                // Проверяем, есть ли сохраненный ID
                String savedId = sessionManager.getServiceId();
                if (savedId != null && !savedId.isEmpty()) {
                    serviceId = savedId;
                    inputId.setText(savedId);
                } else {
                    showError("Сначала введите служебный ID");
                    return;
                }
            }

            final String finalServiceId = serviceId;

            biometricHelper.authenticate(new BiometricHelper.BiometricCallback() {
                @Override
                public void onSuccess() {
                    viewModel.loginWithBiometric(finalServiceId);
                }

                @Override
                public void onError(String errorMessage) {
                    showError(errorMessage);
                }

                @Override
                public void onFailed() {
                    showError("Отпечаток не распознан");
                }
            });
        });
    }

    /**
     * Подписка на изменения ViewModel
     */
    private void observeViewModel() {
        // Наблюдаем за состоянием загрузки
        viewModel.getIsLoading().observe(this, isLoading -> {
            btnLogin.setEnabled(!isLoading);
            btnBiometric.setEnabled(!isLoading && biometricHelper.isBiometricAvailable());

            if (progressBar != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });

        // Наблюдаем за ошибками
        viewModel.getErrorMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                showError(message);
                viewModel.clearError();
            }
        });

        // Наблюдаем за успешной авторизацией
        viewModel.getAuthenticatedUser().observe(this, user -> {
            if (user != null) {
                onLoginSuccess(user);
            }
        });
    }

    /**
     * Обработка успешной авторизации
     */
    private void onLoginSuccess(User user) {
        // Сохраняем сессию
        sessionManager.createSession(
                user.getServiceId(),
                user.getFullName(),
                user.getPosition(),
                user.getDepartment(),
                user.isBiometricEnabled()
        );

        Toast.makeText(this,
                "Добро пожаловать, " + user.getFullName(),
                Toast.LENGTH_SHORT).show();

        navigateToMain();
    }

    /**
     * Переход на главный экран
     */
    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Показать сообщение об ошибке
     */
    private void showError(String message) {
        Snackbar.make(rootView, message, Snackbar.LENGTH_LONG)
                .setBackgroundTint(getResources().getColor(R.color.error_main, getTheme()))
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (biometricHelper != null) {
            biometricHelper.cancelAuthentication();
        }
    }
}