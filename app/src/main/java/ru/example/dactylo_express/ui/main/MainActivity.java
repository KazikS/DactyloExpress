package ru.example.dactylo_express.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.Case;
import ru.example.dactylo_express.ui.auth.LoginActivity;
import ru.example.dactylo_express.ui.currentCase.CaseActivity;
import ru.example.dactylo_express.ui.profile.ProfileActivity;
import ru.example.dactylo_express.util.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Главный экран приложения после авторизации.
 * Использует MVVM архитектуру.
 */
public class MainActivity extends AppCompatActivity implements CaseAdapter.OnCaseClickListener {

    private SessionManager sessionManager;
    private MainViewModel viewModel;

    // Header
    private TextView tvUserName;
    private TextView tvUserInfo;
    private ImageView btnProfile;
    private TextView tvSyncStatus;

    // Content
    private LinearLayout btnNewCase;
    private LinearLayout emptyState;
    private RecyclerView rvCases;
    private TextView tvRecentCasesHeader;

    // Footer
    private MaterialButton btnClearCases;
    private MaterialButton btnLogout;

    // Adapter
    private CaseAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = SessionManager.getInstance(this);

        // Проверяем авторизацию
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin();
            return;
        }

        initViews();
        setupRecyclerView();
        setupViewModel();
        setupClickListeners();
        displayUserInfo();
    }

    private void initViews() {
        // Header
        tvUserName = findViewById(R.id.tv_user_name);
        tvUserInfo = findViewById(R.id.tv_user_info);
        btnProfile = findViewById(R.id.btn_profile);
        tvSyncStatus = findViewById(R.id.tv_sync_status);

        // Content
        btnNewCase = findViewById(R.id.btn_new_case);
        emptyState = findViewById(R.id.empty_state);
        rvCases = findViewById(R.id.rv_cases);
        tvRecentCasesHeader = findViewById(R.id.recent_cases_header);

        // Footer
        btnClearCases = findViewById(R.id.btn_clear_cases);
        btnLogout = findViewById(R.id.btn_logout);
    }

    private void setupRecyclerView() {
        adapter = new CaseAdapter(this);
        rvCases.setLayoutManager(new LinearLayoutManager(this));
        rvCases.setAdapter(adapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        // Устанавливаем текущего пользователя
        viewModel.setCurrentUserId(sessionManager.getServiceId());

        // Подписываемся на список дел
        viewModel.getAllCases().observe(this, cases -> {
            if (cases != null && !cases.isEmpty()) {
                adapter.submitList(cases);
                rvCases.setVisibility(View.VISIBLE);
                emptyState.setVisibility(View.GONE);
                tvRecentCasesHeader.setText("Недавние дела (" + cases.size() + ")");
            } else {
                rvCases.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
                tvRecentCasesHeader.setText("Недавние дела");
            }
        });

        // Подписываемся на навигацию к делу
        viewModel.getNavigateToCase().observe(this, event -> {
            Case caseEntity = event.getContentIfNotHandled();
            if (caseEntity != null) {
                navigateToCase(caseEntity);
            }
        });

        viewModel.getToastMessage().observe(this, event -> {
            String message = event.getContentIfNotHandled();
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupClickListeners() {
        // Кнопка профиля
        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });

        // Кнопка нового дела - показываем выбор категории
        btnNewCase.setOnClickListener(v -> showCategorySelectionDialog());

        // Кнопка очистки всех дел
        btnClearCases.setOnClickListener(v -> showClearAllConfirmation());

        // Кнопка выхода
        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
    }

    /**
     * Показать диалог выбора категории дела.
     */
    private void showCategorySelectionDialog() {
        String[] categories = {
                "Кража",
                "Грабёж",
                "Мошенничество",
                "Нападение",
                "Убийство",
                "Наркотики",
                "Вандализм",
                "Другое"
        };

        new AlertDialog.Builder(this)
                .setTitle("Выберите категорию дела")
                .setItems(categories, (dialog, which) -> {
                    int category;
                    switch (which) {
                        case 0: category = Case.CATEGORY_THEFT; break;
                        case 1: category = Case.CATEGORY_ROBBERY; break;
                        case 2: category = Case.CATEGORY_FRAUD; break;
                        case 3: category = Case.CATEGORY_ASSAULT; break;
                        case 4: category = Case.CATEGORY_MURDER; break;
                        case 5: category = Case.CATEGORY_DRUGS; break;
                        case 6: category = Case.CATEGORY_VANDALISM; break;
                        default: category = Case.CATEGORY_OTHER; break;
                    }
                    viewModel.createNewCase(category);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    // === CaseAdapter.OnCaseClickListener ===

    @Override
    public void onCaseClick(Case caseEntity) {
        viewModel.openCase(caseEntity);
    }

    @Override
    public void onCaseLongClick(Case caseEntity) {
        showCaseOptionsDialog(caseEntity);
    }

    // === UI методы ===

    private void displayUserInfo() {
        String fullName = sessionManager.getFullName();
        String serviceId = sessionManager.getServiceId();
        long loginTime = sessionManager.getLoginTime();

        if (tvUserName != null && fullName != null) {
            String position = sessionManager.getPosition();
            if (position != null && !position.isEmpty()) {
                tvUserName.setText(position + " " + formatName(fullName));
            } else {
                tvUserName.setText(fullName);
            }
        }

        if (tvUserInfo != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            String formattedDate = sdf.format(new Date(loginTime));
            tvUserInfo.setText("ID " + serviceId + " • " + formattedDate);
        }

        updateSyncStatus();
    }

    private String formatName(String fullName) {
        if (fullName == null || fullName.isEmpty()) return "";

        String[] parts = fullName.split(" ");
        if (parts.length >= 3) {
            return parts[0] + " " + parts[1].charAt(0) + "." + parts[2].charAt(0) + ".";
        } else if (parts.length == 2) {
            return parts[0] + " " + parts[1].charAt(0) + ".";
        }
        return fullName;
    }

    private void updateSyncStatus() {
        if (tvSyncStatus != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            String now = sdf.format(new Date());
            tvSyncStatus.setText("База синхронизирована • " + now);
        }
    }

    // === Навигация ===

    private void navigateToCase(Case caseEntity) {
        Intent intent = new Intent(this, CaseActivity.class);
        intent.putExtra("CASE_ID", caseEntity.getId());
        intent.putExtra("CASE_NUMBER", caseEntity.getCaseNumber());
        startActivity(intent);
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // === Диалоги ===

    private void showCaseOptionsDialog(Case caseEntity) {
        String[] options = {"Открыть", "Удалить"};

        new AlertDialog.Builder(this)
                .setTitle("Дело №" + caseEntity.getCaseNumber())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            viewModel.openCase(caseEntity);
                            break;
                        case 1:
                            showDeleteCaseConfirmation(caseEntity);
                            break;
                    }
                })
                .show();
    }

    private void showDeleteCaseConfirmation(Case caseEntity) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить дело?")
                .setMessage("Дело №" + caseEntity.getCaseNumber() + " и все связанные данные будут удалены безвозвратно.")
                .setPositiveButton("Удалить", (dialog, which) -> viewModel.deleteCase(caseEntity))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showClearAllConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Очистить все дела?")
                .setMessage("Все дела и связанные данные будут удалены безвозвратно.")
                .setPositiveButton("Очистить", (dialog, which) -> viewModel.deleteAllCases())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Выход")
                .setMessage("Вы уверены, что хотите выйти из системы?")
                .setPositiveButton("Выйти", (dialog, which) -> logout())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void logout() {
        sessionManager.logout();
        navigateToLogin();
    }
}