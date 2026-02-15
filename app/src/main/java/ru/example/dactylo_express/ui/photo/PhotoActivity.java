package ru.example.dactylo_express.ui.photo;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.MediaFile;
import ru.example.dactylo_express.util.SessionManager;

/**
 * Экран фотофиксации.
 * Позволяет делать фото и привязывать их к делу.
 */
public class PhotoActivity extends AppCompatActivity implements PhotoAdapter.OnPhotoClickListener {

    private PhotoViewModel viewModel;
    private PhotoAdapter adapter;
    private SessionManager sessionManager;

    // Данные дела
    private long caseId;
    private String caseNumber;

    // Views
    private ImageView btnBack;
    private TextView tvPhotoCount;
    private TextView tvCaseNumber;
    private RecyclerView rvPhotos;
    private LinearLayout emptyState;
    private ProgressBar progressBar;
    private ExtendedFloatingActionButton fabTakePhoto;

    // Для камеры
    private String currentPhotoPath;

    // Лаунчер для запроса разрешения камеры
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, "Для съёмки нужно разрешение камеры", Toast.LENGTH_SHORT).show();
                }
            });

    // Лаунчер для получения фото с камеры
    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && currentPhotoPath != null) {
                    // Фото сделано успешно — показываем диалог для описания
                    showDescriptionDialog(currentPhotoPath);
                } else {
                    // Пользователь отменил или ошибка
                    if (currentPhotoPath != null) {
                        // Удаляем пустой файл
                        new File(currentPhotoPath).delete();
                        currentPhotoPath = null;
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo);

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
        setupRecyclerView();
        setupViewModel();
        setupListeners();
    }

    private void initViews() {
        // Header (из include) - ищем элементы напрямую
        btnBack = findViewById(R.id.btn_back);
        TextView tvHeaderTitle = findViewById(R.id.header_title);

        // Настраиваем хедер
        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText("Фотофиксация");
        }

        // Остальные view
        tvPhotoCount = findViewById(R.id.tv_photo_count);
        tvCaseNumber = findViewById(R.id.tv_case_number);
        rvPhotos = findViewById(R.id.rv_photos);
        emptyState = findViewById(R.id.empty_state);
        progressBar = findViewById(R.id.progress_bar);
        fabTakePhoto = findViewById(R.id.btn_take_photo);

        // Устанавливаем номер дела
        if (caseNumber != null) {
            tvCaseNumber.setText("Дело №" + caseNumber);
        }
    }

    private void setupRecyclerView() {
        adapter = new PhotoAdapter(this);
        rvPhotos.setLayoutManager(new LinearLayoutManager(this));
        rvPhotos.setAdapter(adapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(PhotoViewModel.class);
        viewModel.setCaseId(caseId);
        viewModel.setUserId(sessionManager.getServiceId());

        // Подписываемся на список фото
        viewModel.getPhotos().observe(this, photos -> {
            if (photos != null) {
                adapter.submitList(photos);

                // Обновляем счётчик
                int count = photos.size();
                tvPhotoCount.setText(count + " фото");

                // Показываем/скрываем пустое состояние
                boolean isEmpty = photos.isEmpty();
                emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                rvPhotos.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            }
        });

        // Подписываемся на загрузку
        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            fabTakePhoto.setEnabled(!isLoading);
        });

        // Подписываемся на Toast
        viewModel.getToastMessage().observe(this, event -> {
            String msg = event.getContentIfNotHandled();
            if (msg != null) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupListeners() {
        // Кнопка назад
        btnBack.setOnClickListener(v -> finish());

        // Кнопка "Сделать фото"
        fabTakePhoto.setOnClickListener(v -> checkCameraPermissionAndLaunch());
    }

    // === КАМЕРА ===

    /**
     * Проверяем разрешение и запускаем камеру.
     */
    private void checkCameraPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    /**
     * Запускаем камеру.
     */
    private void launchCamera() {
        try {
            File photoFile = createImageFile();
            currentPhotoPath = photoFile.getAbsolutePath();

            Uri photoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    photoFile
            );

            takePictureLauncher.launch(photoUri);

        } catch (IOException e) {
            Toast.makeText(this, "Ошибка создания файла", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Создаём файл для фото.
     */
    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "PHOTO_" + caseNumber + "_" + timeStamp;

        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }

        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    /**
     * Показываем диалог для ввода описания фото.
     */
    private void showDescriptionDialog(String photoPath) {
        EditText editText = new EditText(this);
        editText.setHint("Описание фото (необязательно)");
        editText.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle("Добавить описание")
                .setView(editText)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String description = editText.getText().toString().trim();
                    viewModel.savePhoto(photoPath, description);
                })
                .setNegativeButton("Пропустить", (dialog, which) -> {
                    viewModel.savePhoto(photoPath, "");
                })
                .setCancelable(false)
                .show();
    }

    // === PhotoAdapter.OnPhotoClickListener ===

    @Override
    public void onPhotoClick(MediaFile photo) {
        // Открыть фото на весь экран
        openPhotoFullscreen(photo);
    }

    @Override
    public void onPhotoLongClick(MediaFile photo) {
        // Показать меню опций
        showPhotoOptionsDialog(photo);
    }

    @Override
    public void onPhotoDelete(MediaFile photo) {
        // Подтверждение удаления
        showDeleteConfirmationDialog(photo);
    }

    // === ДИАЛОГИ ===

    private void openPhotoFullscreen(MediaFile photo) {
        // Открываем фото в галерее или своём просмотрщике
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri photoUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                new File(photo.getFilePath())
        );
        intent.setDataAndType(photoUri, "image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось открыть фото", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPhotoOptionsDialog(MediaFile photo) {
        String[] options = {"Открыть", "Изменить описание", "Удалить"};

        new AlertDialog.Builder(this)
                .setTitle("Фото")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            openPhotoFullscreen(photo);
                            break;
                        case 1:
                            showEditDescriptionDialog(photo);
                            break;
                        case 2:
                            showDeleteConfirmationDialog(photo);
                            break;
                    }
                })
                .show();
    }

    private void showEditDescriptionDialog(MediaFile photo) {
        EditText editText = new EditText(this);
        editText.setText(photo.getDescription());
        editText.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle("Изменить описание")
                .setView(editText)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String newDescription = editText.getText().toString().trim();
                    viewModel.updateDescription(photo, newDescription);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showDeleteConfirmationDialog(MediaFile photo) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить фото?")
                .setMessage("Фото будет удалено безвозвратно.")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    viewModel.deletePhoto(photo);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}