package ru.example.dactylo_express.ui.geo;

import android.app.Application;
import android.location.Location;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;

import ru.example.dactylo_express.data.database.entity.GeoMark;
import ru.example.dactylo_express.data.repository.GeoMarkRepository;

/**
 * ViewModel для экрана геолокации.
 */
public class GeoViewModel extends AndroidViewModel {

    private final GeoMarkRepository repository;

    // ID текущего дела
    private final MutableLiveData<Long> caseId = new MutableLiveData<>();

    // Список геометок
    private final LiveData<List<GeoMark>> geoMarks;

    // Текущая локация
    private final MutableLiveData<Location> currentLocation = new MutableLiveData<>();

    // Состояния UI
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isGpsEnabled = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> toastMessage = new MutableLiveData<>();

    // ID текущего пользователя
    private String currentUserId;

    public GeoViewModel(@NonNull Application app) {
        super(app);
        repository = new GeoMarkRepository(app);

        // Геометки загружаются автоматически при изменении caseId
        geoMarks = Transformations.switchMap(caseId, id -> {
            if (id == null || id <= 0) {
                return new MutableLiveData<>();
            }
            return repository.getByCaseId(id);
        });
    }

    // === СЕТТЕРЫ ===

    public void setCaseId(long id) {
        caseId.setValue(id);
    }

    public void setUserId(String userId) {
        this.currentUserId = userId;
    }

    public void setCurrentLocation(Location location) {
        currentLocation.setValue(location);
    }

    public void setGpsEnabled(boolean enabled) {
        isGpsEnabled.setValue(enabled);
    }

    // === ГЕТТЕРЫ ===

    public LiveData<List<GeoMark>> getGeoMarks() {
        return geoMarks;
    }

    public LiveData<Location> getCurrentLocation() {
        return currentLocation;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Boolean> getIsGpsEnabled() {
        return isGpsEnabled;
    }

    public LiveData<Event<String>> getToastMessage() {
        return toastMessage;
    }

    // === ДЕЙСТВИЯ ===

    /**
     * Сохранить текущую геолокацию.
     */
    public void saveCurrentLocation(String title, String description) {
        Location location = currentLocation.getValue();
        Long id = caseId.getValue();

        if (location == null) {
            toastMessage.setValue(new Event<>("Местоположение не определено"));
            return;
        }

        if (id == null || id <= 0) {
            toastMessage.setValue(new Event<>("Ошибка: дело не выбрано"));
            return;
        }

        isLoading.setValue(true);

        GeoMark geoMark = new GeoMark();
        geoMark.setCaseId(id);
        geoMark.setTitle(title != null && !title.isEmpty() ? title : "Геометка");
        geoMark.setDescription(description);
        geoMark.setLatitude(location.getLatitude());
        geoMark.setLongitude(location.getLongitude());
        geoMark.setAccuracy(location.getAccuracy());
        geoMark.setAltitude(location.getAltitude());
        geoMark.setCreatedBy(currentUserId);
        geoMark.setCreatedAt(System.currentTimeMillis());

        repository.insert(geoMark, newId -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                getApplication().getMainExecutor().execute(() -> {
                    isLoading.setValue(false);
                    toastMessage.setValue(new Event<>("Геометка сохранена"));
                });
            }
        });
    }

    /**
     * Удалить геометку.
     */
    public void deleteGeoMark(GeoMark geoMark) {
        repository.delete(geoMark);
        toastMessage.setValue(new Event<>("Геометка удалена"));
    }

    /**
     * Обновить описание геометки.
     */
    public void updateGeoMark(GeoMark geoMark, String newTitle, String newDescription) {
        geoMark.setTitle(newTitle);
        geoMark.setDescription(newDescription);
        repository.update(geoMark);
        toastMessage.setValue(new Event<>("Геометка обновлена"));
    }

    // === EVENT WRAPPER ===

    public static class Event<T> {
        private final T content;
        private boolean handled = false;

        public Event(T content) {
            this.content = content;
        }

        public T getContentIfNotHandled() {
            if (handled) return null;
            handled = true;
            return content;
        }

        public T peekContent() {
            return content;
        }
    }
}