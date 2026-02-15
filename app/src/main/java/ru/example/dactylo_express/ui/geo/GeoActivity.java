package ru.example.dactylo_express.ui.geo;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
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
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.Locale;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.GeoMark;
import ru.example.dactylo_express.util.SessionManager;

/**
 * Экран геолокации.
 * Позволяет сохранять геометки и привязывать их к делу.
 */
public class GeoActivity extends AppCompatActivity implements GeoAdapter.OnGeoClickListener, LocationListener {

    private GeoViewModel viewModel;
    private GeoAdapter adapter;
    private SessionManager sessionManager;
    private LocationManager locationManager;

    // Данные дела
    private long caseId;
    private String caseNumber;

    // Views
    private ImageView btnBack;
    private TextView tvGeoCount;
    private TextView tvCaseNumber;
    private RecyclerView rvGeoMarks;
    private LinearLayout emptyState;
    private ProgressBar progressBar;
    private ExtendedFloatingActionButton fabAddGeo;

    // Текущая локация
    private TextView tvCurrentLat;
    private TextView tvCurrentLon;
    private TextView tvCurrentAccuracy;
    private TextView tvGpsStatus;
    private View gpsStatusIndicator;

    // Лаунчер для запроса разрешения
    private final ActivityResultLauncher<String[]> requestPermissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);

                if (fineGranted != null && fineGranted) {
                    startLocationUpdates();
                } else if (coarseGranted != null && coarseGranted) {
                    startLocationUpdates();
                } else {
                    Toast.makeText(this, "Для работы нужно разрешение на геолокацию", Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_geo);

        sessionManager = SessionManager.getInstance(this);
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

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
        checkPermissionsAndStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkGpsStatus();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopLocationUpdates();
    }

    private void initViews() {
        // Header
        View headerView = findViewById(R.id.header);
        btnBack = findViewById(R.id.btn_back);
        TextView tvHeaderTitle = findViewById(R.id.header_title);

        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText("Геолокация");
        }

        // Информация о деле
        tvGeoCount = findViewById(R.id.tv_geo_count);
        tvCaseNumber = findViewById(R.id.tv_case_number);
        if (caseNumber != null) {
            tvCaseNumber.setText("Дело №" + caseNumber);
        }

        // Текущая локация
        tvCurrentLat = findViewById(R.id.tv_current_lat);
        tvCurrentLon = findViewById(R.id.tv_current_lon);
        tvCurrentAccuracy = findViewById(R.id.tv_current_accuracy);
        tvGpsStatus = findViewById(R.id.tv_gps_status);
        gpsStatusIndicator = findViewById(R.id.gps_status_indicator);

        // Список и состояния
        rvGeoMarks = findViewById(R.id.rv_geo_marks);
        emptyState = findViewById(R.id.empty_state);
        progressBar = findViewById(R.id.progress_bar);
        fabAddGeo = findViewById(R.id.btn_add_geo);
    }

    private void setupRecyclerView() {
        adapter = new GeoAdapter(this);
        rvGeoMarks.setLayoutManager(new LinearLayoutManager(this));
        rvGeoMarks.setAdapter(adapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(GeoViewModel.class);
        viewModel.setCaseId(caseId);
        viewModel.setUserId(sessionManager.getServiceId());

        // Подписываемся на список геометок
        viewModel.getGeoMarks().observe(this, geoMarks -> {
            if (geoMarks != null) {
                adapter.submitList(geoMarks);

                int count = geoMarks.size();
                tvGeoCount.setText(count + " меток");

                boolean isEmpty = geoMarks.isEmpty();
                emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                rvGeoMarks.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            }
        });

        // Подписываемся на текущую локацию
        viewModel.getCurrentLocation().observe(this, location -> {
            if (location != null) {
                updateLocationUI(location);
            }
        });

        // Подписываемся на статус GPS
        viewModel.getIsGpsEnabled().observe(this, enabled -> {
            updateGpsStatusUI(enabled);
        });

        // Подписываемся на загрузку
        viewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            fabAddGeo.setEnabled(!isLoading);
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
        btnBack.setOnClickListener(v -> finish());

        fabAddGeo.setOnClickListener(v -> {
            if (viewModel.getCurrentLocation().getValue() != null) {
                showAddGeoMarkDialog();
            } else {
                Toast.makeText(this, "Ожидание определения местоположения...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // === LOCATION ===

    private void checkPermissionsAndStart() {
        boolean fineGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
        boolean coarseGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (fineGranted || coarseGranted) {
            startLocationUpdates();
        } else {
            requestPermissionsLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @SuppressLint("MissingPermission")
    private void startLocationUpdates() {
        checkGpsStatus();

        try {
            // Запрашиваем обновления от GPS
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    1000,  // 1 секунда
                    1,     // 1 метр
                    this
            );

            // Также от сети
            locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    1000,
                    1,
                    this
            );

            // Получаем последнюю известную локацию
            Location lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (lastKnown == null) {
                lastKnown = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
            if (lastKnown != null) {
                viewModel.setCurrentLocation(lastKnown);
            }

        } catch (Exception e) {
            Toast.makeText(this, "Ошибка получения геолокации", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopLocationUpdates() {
        locationManager.removeUpdates(this);
    }

    private void checkGpsStatus() {
        boolean gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        viewModel.setGpsEnabled(gpsEnabled);

        if (!gpsEnabled) {
            showEnableGpsDialog();
        }
    }

    private void showEnableGpsDialog() {
        new AlertDialog.Builder(this)
                .setTitle("GPS отключен")
                .setMessage("Для точного определения местоположения включите GPS")
                .setPositiveButton("Настройки", (dialog, which) -> {
                    startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    // === LocationListener ===

    @Override
    public void onLocationChanged(Location location) {
        viewModel.setCurrentLocation(location);
    }

    @Override
    public void onProviderEnabled(String provider) {
        checkGpsStatus();
    }

    @Override
    public void onProviderDisabled(String provider) {
        checkGpsStatus();
    }

    // === UI UPDATES ===

    private void updateLocationUI(Location location) {
        tvCurrentLat.setText(String.format(Locale.US, "%.6f", location.getLatitude()));
        tvCurrentLon.setText(String.format(Locale.US, "%.6f", location.getLongitude()));
        tvCurrentAccuracy.setText(String.format(Locale.US, "±%.0f м", location.getAccuracy()));
    }

    private void updateGpsStatusUI(boolean enabled) {
        if (enabled) {
            tvGpsStatus.setText("GPS активен");
            gpsStatusIndicator.setBackgroundColor(0xFF22C55E); // green
        } else {
            tvGpsStatus.setText("GPS отключен");
            gpsStatusIndicator.setBackgroundColor(0xFFEF4444); // red
        }
    }

    // === DIALOGS ===

    private void showAddGeoMarkDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_geomark, null);
        EditText etTitle = dialogView.findViewById(R.id.et_geo_title);
        EditText etDescription = dialogView.findViewById(R.id.et_geo_description);

        Location location = viewModel.getCurrentLocation().getValue();
        if (location != null) {
            TextView tvCoords = dialogView.findViewById(R.id.tv_geo_coords);
            tvCoords.setText(String.format(Locale.US, "%.6f, %.6f",
                    location.getLatitude(), location.getLongitude()));
        }

        new AlertDialog.Builder(this)
                .setTitle("Добавить геометку")
                .setView(dialogView)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String description = etDescription.getText().toString().trim();
                    viewModel.saveCurrentLocation(title, description);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    // === GeoAdapter.OnGeoClickListener ===

    @Override
    public void onGeoClick(GeoMark geoMark) {
        openInMaps(geoMark);
    }

    @Override
    public void onGeoLongClick(GeoMark geoMark) {
        showGeoOptionsDialog(geoMark);
    }

    @Override
    public void onGeoDelete(GeoMark geoMark) {
        showDeleteConfirmationDialog(geoMark);
    }

    private void openInMaps(GeoMark geoMark) {
        String uri = String.format(Locale.US, "geo:%f,%f?q=%f,%f(%s)",
                geoMark.getLatitude(), geoMark.getLongitude(),
                geoMark.getLatitude(), geoMark.getLongitude(),
                geoMark.getTitle());
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Нет приложения для карт", Toast.LENGTH_SHORT).show();
        }
    }

    private void showGeoOptionsDialog(GeoMark geoMark) {
        String[] options = {"Открыть на карте", "Редактировать", "Удалить"};

        new AlertDialog.Builder(this)
                .setTitle(geoMark.getTitle())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            openInMaps(geoMark);
                            break;
                        case 1:
                            showEditGeoMarkDialog(geoMark);
                            break;
                        case 2:
                            showDeleteConfirmationDialog(geoMark);
                            break;
                    }
                })
                .show();
    }

    private void showEditGeoMarkDialog(GeoMark geoMark) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_geomark, null);
        EditText etTitle = dialogView.findViewById(R.id.et_geo_title);
        EditText etDescription = dialogView.findViewById(R.id.et_geo_description);
        TextView tvCoords = dialogView.findViewById(R.id.tv_geo_coords);

        etTitle.setText(geoMark.getTitle());
        etDescription.setText(geoMark.getDescription());
        tvCoords.setText(String.format(Locale.US, "%.6f, %.6f",
                geoMark.getLatitude(), geoMark.getLongitude()));

        new AlertDialog.Builder(this)
                .setTitle("Редактировать геометку")
                .setView(dialogView)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String title = etTitle.getText().toString().trim();
                    String description = etDescription.getText().toString().trim();
                    viewModel.updateGeoMark(geoMark, title, description);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showDeleteConfirmationDialog(GeoMark geoMark) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить геометку?")
                .setMessage("Геометка \"" + geoMark.getTitle() + "\" будет удалена.")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    viewModel.deleteGeoMark(geoMark);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}