package ru.example.dactylo_express.ui.currentCase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.Case;
import ru.example.dactylo_express.ui.database.DatabaseActivity;
import ru.example.dactylo_express.ui.geo.GeoActivity;
import ru.example.dactylo_express.ui.notes.NotesActivity;
import ru.example.dactylo_express.ui.photo.PhotoActivity;
import ru.example.dactylo_express.ui.video.VideoActivity;
import ru.example.dactylo_express.util.SessionManager;

/**
 * Экран отдельного дела с инструментами.
 * Использует MVVM архитектуру.
 */
public class CaseActivity extends AppCompatActivity {

    private CaseViewModel viewModel;
    private SessionManager sessionManager;

    // Header
    private TextView tvHeader;
    private ImageView btnBack;

    // Данные дела
    private long caseId;
    private String caseNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_case);

        sessionManager = SessionManager.getInstance(this);

        // Получаем данные из Intent
        caseId = getIntent().getLongExtra("CASE_ID", 0);
        caseNumber = getIntent().getStringExtra("CASE_NUMBER");

        if (caseId == 0) {
            Toast.makeText(this, "Ошибка: дело не найдено", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupViewModel();
        setupClickListeners();
    }

    private void initViews() {
        // Header
        LinearLayout header = findViewById(R.id.header);
        if (header != null) {
            tvHeader = header.findViewById(R.id.header_title);
            btnBack = header.findViewById(R.id.btn_back);
        }

        // Устанавливаем заголовок
        if (tvHeader != null && caseNumber != null) {
            tvHeader.setText(caseNumber);
        }

        // Инструменты - используем существующие ID из твоего layout

        // Эти ID нужно добавить в твой activity_case.xml
        // btnFingerprint = findViewById(R.id.btn_fingerprint);
        // btnPhoto = findViewById(R.id.btn_photo);
        // btnVideo = findViewById(R.id.btn_video);
        // btnGeo = findViewById(R.id.btn_geo);
        // btnDatabase = findViewById(R.id.btn_database);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(CaseViewModel.class);

        // Устанавливаем контекст
        viewModel.setCaseId(caseId);
        viewModel.setCurrentUserId(sessionManager.getServiceId());

        // Подписываемся на данные дела
        viewModel.getCurrentCase().observe(this, caseEntity -> {
            if (caseEntity != null) {
                updateHeader(caseEntity);
            }
        });

        // Toast сообщения
        viewModel.getToastMessage().observe(this, event -> {
            String message = event.getContentIfNotHandled();
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupClickListeners() {
        // Кнопка назад
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Заметки

        findViewById(R.id.btn_note).setOnClickListener(v -> {
            Intent intent = new Intent(this, NotesActivity.class);
            intent.putExtra("CASE_ID", caseId);
            intent.putExtra("CASE_NUMBER", caseNumber);
            intent.putExtra("USER_ID", sessionManager.getServiceId());
            startActivity(intent);
        });

// Кнопка "Фотофиксация"
        findViewById(R.id.btn_photo).setOnClickListener(v -> {
            Intent intent = new Intent(this, PhotoActivity.class);
            intent.putExtra("CASE_ID", caseId);
            intent.putExtra("CASE_NUMBER", caseNumber);
            startActivity(intent);
        });

// Кнопка "Видеофиксация"
        findViewById(R.id.btn_video).setOnClickListener(v -> {
            Intent intent = new Intent(this, VideoActivity.class);
            intent.putExtra("CASE_ID", caseId);
            intent.putExtra("CASE_NUMBER", caseNumber);
            startActivity(intent);
        });

        findViewById(R.id.btn_geo).setOnClickListener(v -> {
            Intent intent = new Intent(this, GeoActivity.class);
            intent.putExtra("CASE_ID", caseId);
            intent.putExtra("CASE_NUMBER", caseNumber);
            startActivity(intent);
        });

        findViewById(R.id.btn_db).setOnClickListener(v -> {
            Intent intent = new Intent(this, DatabaseActivity.class);
            intent.putExtra("CASE_ID", caseId);
            intent.putExtra("CASE_NUMBER", caseNumber);
            startActivity(intent);
        });
    }

    private void updateHeader(Case caseEntity) {
        if (tvHeader != null) {
            tvHeader.setText(caseEntity.getCaseNumber());
        }
    }
}