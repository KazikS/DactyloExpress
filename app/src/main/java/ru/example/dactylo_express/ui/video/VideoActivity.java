package ru.example.dactylo_express.ui.video;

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
 * Экран видеофиксации.
 * Позволяет записывать видео и привязывать их к делу.
 */
public class VideoActivity extends AppCompatActivity implements VideoAdapter.OnVideoClickListener {

    private VideoViewModel viewModel;
    private VideoAdapter adapter;
    private SessionManager sessionManager;

    // Данные дела
    private long caseId;
    private String caseNumber;

    // Views
    private ImageView btnBack;
    private TextView tvVideoCount;
    private TextView tvCaseNumber;
    private RecyclerView rvVideos;
    private LinearLayout emptyState;
    private ProgressBar progressBar;
    private ExtendedFloatingActionButton fabRecordVideo;

    // Для камеры
    private String currentVideoPath;

    // Лаунчер для запроса разрешений
    private final ActivityResultLauncher<String[]> requestPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean cameraGranted = result.getOrDefault(Manifest.permission.CAMERA, false);
                Boolean audioGranted = result.getOrDefault(Manifest.permission.RECORD_AUDIO, false);

                if (cameraGranted != null && cameraGranted) {
                    launchVideoRecorder();
                } else {
                    Toast.makeText(this, "Для записи видео нужны разрешения камеры и микрофона", Toast.LENGTH_SHORT).show();
                }
            });

    // Лаунчер для записи видео
    private final ActivityResultLauncher<Uri> recordVideoLauncher =
            registerForActivityResult(new ActivityResultContracts.CaptureVideo(), success -> {
                if (success && currentVideoPath != null) {
                    // Видео записано успешно — показываем диалог для описания
                    showDescriptionDialog(currentVideoPath);
                } else {
                    // Пользователь отменил или ошибка
                    if (currentVideoPath != null) {
                        new File(currentVideoPath).delete();
                        currentVideoPath = null;
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video);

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
        View headerView = findViewById(R.id.header);
        btnBack = findViewById(R.id.btn_back);
        TextView tvHeaderTitle = findViewById(R.id.header_title);

        // Настраиваем хедер
        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText("Видеофиксация");
        }

        // Остальные view
        tvVideoCount = findViewById(R.id.tv_video_count);
        tvCaseNumber = findViewById(R.id.tv_case_number);
        rvVideos = findViewById(R.id.rv_videos);
        emptyState = findViewById(R.id.empty_state);
        progressBar = findViewById(R.id.progress_bar);
        fabRecordVideo = findViewById(R.id.btn_record_video);

        // Устанавливаем номер дела
        if (caseNumber != null) {
            tvCaseNumber.setText("Дело №" + caseNumber);
        }
    }

    private void setupRecyclerView() {
        adapter = new VideoAdapter(this);
        rvVideos.setLayoutManager(new LinearLayoutManager(this));
        rvVideos.setAdapter(adapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(VideoViewModel.class);
        viewModel.setCaseId(caseId);
        viewModel.setUserId(sessionManager.getServiceId());

        // Подписываемся на список видео
        viewModel.getVideos().observe(this, videos -> {
            if (videos != null) {
                adapter.submitList(videos);

                // Обновляем счётчик
                int count = videos.size();
                tvVideoCount.setText(count + " видео");

                // Показываем/скрываем пустое состояние
                boolean isEmpty = videos.isEmpty();
                emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                rvVideos.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            }
        });

        // Подписываемся на загрузку
        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            fabRecordVideo.setEnabled(!isLoading);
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

        // Кнопка "Записать видео"
        fabRecordVideo.setOnClickListener(v -> checkPermissionsAndLaunch());
    }

    // === КАМЕРА ===

    /**
     * Проверяем разрешения и запускаем запись.
     */
    private void checkPermissionsAndLaunch() {
        boolean cameraGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
        boolean audioGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED;

        if (cameraGranted && audioGranted) {
            launchVideoRecorder();
        } else {
            requestPermissionsLauncher.launch(new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
            });
        }
    }

    /**
     * Запускаем запись видео.
     */
    private void launchVideoRecorder() {
        try {
            File videoFile = createVideoFile();
            currentVideoPath = videoFile.getAbsolutePath();

            Uri videoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    videoFile
            );

            recordVideoLauncher.launch(videoUri);

        } catch (IOException e) {
            Toast.makeText(this, "Ошибка создания файла", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Создаём файл для видео.
     */
    private File createVideoFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String videoFileName = "VIDEO_" + caseNumber + "_" + timeStamp;

        File storageDir = getExternalFilesDir(Environment.DIRECTORY_MOVIES);
        if (storageDir != null && !storageDir.exists()) {
            storageDir.mkdirs();
        }

        return File.createTempFile(videoFileName, ".mp4", storageDir);
    }

    /**
     * Показываем диалог для ввода описания видео.
     */
    private void showDescriptionDialog(String videoPath) {
        EditText editText = new EditText(this);
        editText.setHint("Описание видео (необязательно)");
        editText.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle("Добавить описание")
                .setView(editText)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String description = editText.getText().toString().trim();
                    viewModel.saveVideo(videoPath, description);
                })
                .setNegativeButton("Пропустить", (dialog, which) -> {
                    viewModel.saveVideo(videoPath, "");
                })
                .setCancelable(false)
                .show();
    }

    // === VideoAdapter.OnVideoClickListener ===

    @Override
    public void onVideoClick(MediaFile video) {
        playVideo(video);
    }

    @Override
    public void onVideoLongClick(MediaFile video) {
        showVideoOptionsDialog(video);
    }

    @Override
    public void onVideoDelete(MediaFile video) {
        showDeleteConfirmationDialog(video);
    }

    // === ДИАЛОГИ ===

    private void playVideo(MediaFile video) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri videoUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                new File(video.getFilePath())
        );
        intent.setDataAndType(videoUri, "video/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось воспроизвести видео", Toast.LENGTH_SHORT).show();
        }
    }

    private void showVideoOptionsDialog(MediaFile video) {
        String[] options = {"Воспроизвести", "Изменить описание", "Удалить"};

        new AlertDialog.Builder(this)
                .setTitle("Видео")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            playVideo(video);
                            break;
                        case 1:
                            showEditDescriptionDialog(video);
                            break;
                        case 2:
                            showDeleteConfirmationDialog(video);
                            break;
                    }
                })
                .show();
    }

    private void showEditDescriptionDialog(MediaFile video) {
        EditText editText = new EditText(this);
        editText.setText(video.getDescription());
        editText.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle("Изменить описание")
                .setView(editText)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String newDescription = editText.getText().toString().trim();
                    viewModel.updateDescription(video, newDescription);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showDeleteConfirmationDialog(MediaFile video) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить видео?")
                .setMessage("Видео будет удалено безвозвратно.")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    viewModel.deleteVideo(video);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}