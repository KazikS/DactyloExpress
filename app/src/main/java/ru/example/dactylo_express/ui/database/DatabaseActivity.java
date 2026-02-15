package ru.example.dactylo_express.ui.database;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.AppDatabase;
import ru.example.dactylo_express.util.SessionManager;

/**
 * Экран состояния базы данных и синхронизации.
 */
public class DatabaseActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy в HH:mm:ss", Locale.getDefault());

    // Views
    private ImageView btnBack;
    private TextView tvLocalRecords;
    private TextView tvLocalUpdated;
    private View connectionIndicator;
    private TextView tvConnectionStatus;
    private TextView tvLastSync;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_database);

        sessionManager = SessionManager.getInstance(this);

        initViews();
        setupListeners();
        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkConnectionStatus();
    }

    private void initViews() {
        // Header
        btnBack = findViewById(R.id.btn_back);
        TextView tvHeaderTitle = findViewById(R.id.header_title);
        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText("База данных");
        }

        // Статистика
        tvLocalRecords = findViewById(R.id.tv_local_records);
        tvLocalUpdated = findViewById(R.id.tv_local_updated);

        // Подключение
        connectionIndicator = findViewById(R.id.connection_indicator);
        tvConnectionStatus = findViewById(R.id.tv_connection_status);

        // Синхронизация
        tvLastSync = findViewById(R.id.tv_last_sync);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadData() {
        checkConnectionStatus();
        loadLocalStats();
        loadSyncStatus();
    }

    private void checkConnectionStatus() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null && activeNetwork.isConnectedOrConnecting();

        if (isConnected) {
            connectionIndicator.setBackgroundResource(R.drawable.circle_indicator_green);
            tvConnectionStatus.setText("Подключение активно");
        } else {
            connectionIndicator.setBackgroundResource(R.drawable.circle_indicator_red);
            tvConnectionStatus.setText("Нет подключения");
        }
    }

    private void loadLocalStats() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(this);

            // Считаем все записи
            int cases = db.caseDao().getTotalCount();
            int citizens = db.citizenDao().getTotalCount();
            int total = cases + citizens;

            // Форматируем число
            String recordsText;
            if (total >= 1000000) {
                recordsText = String.format(Locale.getDefault(), "%.1f миллиона записей", total / 1000000.0);
            } else if (total >= 1000) {
                recordsText = String.format(Locale.getDefault(), "%.1f тысяч записей", total / 1000.0);
            } else {
                recordsText = total + " записей";
            }

            String finalRecordsText = recordsText;
            runOnUiThread(() -> {
                tvLocalRecords.setText(finalRecordsText);
                tvLocalUpdated.setText("Обновлено: " + dateFormat.format(new Date()));
            });
        });
    }

    private void loadSyncStatus() {
        long lastSyncTime = sessionManager.getLastSyncTime();

        if (lastSyncTime > 0) {
            tvLastSync.setText(dateFormat.format(new Date(lastSyncTime)));
        } else {
            tvLastSync.setText("Не выполнялась");
        }
    }
}