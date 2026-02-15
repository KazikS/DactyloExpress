package ru.example.dactylo_express.ui.splash;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.AppDatabase;
import ru.example.dactylo_express.ui.auth.LoginActivity;
import ru.example.dactylo_express.ui.main.MainActivity;
import ru.example.dactylo_express.util.SessionManager;

/**
 * Сплешскрин — экран загрузки приложения.
 *
 * Выполняет:
 * 1. Инициализацию базы данных
 * 2. Проверку сессии пользователя
 * 3. Анимированное отображение логотипа
 * 4. Переход на нужный экран (Login или Main)
 */
@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2000; // 2 секунды

    private SessionManager sessionManager;
    private boolean isDataLoaded = false;
    private boolean isMinTimeElapsed = false;

    // Views
    private ImageView ivLogo;
    private TextView tvAppName;
    private TextView tvSlogan;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Устанавливаем сплешскрин ДО super.onCreate() для Android 12+
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Держим системный сплеш пока грузимся (Android 12+)
        splashScreen.setKeepOnScreenCondition(() -> false);

        sessionManager = SessionManager.getInstance(this);

        initViews();
        startAnimations();
        initializeApp();
        startMinTimer();
    }

    private void initViews() {
        ivLogo = findViewById(R.id.iv_logo);
        tvAppName = findViewById(R.id.tv_app_name);
        tvSlogan = findViewById(R.id.tv_slogan);
        progressBar = findViewById(R.id.progress_bar);

        // Начальное состояние — невидимые
        ivLogo.setAlpha(0f);
        tvAppName.setAlpha(0f);
        tvSlogan.setAlpha(0f);
    }

    private void startAnimations() {
        // Анимация появления логотипа
        ivLogo.animate()
                .alpha(1f)
                .setDuration(800)
                .setStartDelay(200)
                .start();

        // Анимация появления названия
        tvAppName.animate()
                .alpha(1f)
                .setDuration(800)
                .setStartDelay(500)
                .start();

        // Анимация появления слогана
        tvSlogan.animate()
                .alpha(1f)
                .setDuration(800)
                .setStartDelay(800)
                .start();
    }

    private void initializeApp() {
        // Инициализируем БД в фоне
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Это заставляет Room создать/открыть базу данных
            AppDatabase db = AppDatabase.getDatabase(this);

            // Простой запрос для "прогрева" базы
            db.userDao().getUserCount();

            runOnUiThread(() -> {
                isDataLoaded = true;
                checkAndProceed();
            });
        });
    }

    private void startMinTimer() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            isMinTimeElapsed = true;
            checkAndProceed();
        }, SPLASH_DURATION);
    }

    private void checkAndProceed() {
        // Переходим только когда и данные загружены, и минимальное время прошло
        if (isDataLoaded && isMinTimeElapsed) {
            navigateToNextScreen();
        }
    }

    private void navigateToNextScreen() {
        Intent intent;

        if (sessionManager.isLoggedIn()) {
            // Пользователь авторизован — на главный экран
            intent = new Intent(this, MainActivity.class);
        } else {
            // Не авторизован — на экран входа
            intent = new Intent(this, LoginActivity.class);
        }

        startActivity(intent);

        // Анимация перехода
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

        finish();
    }
}