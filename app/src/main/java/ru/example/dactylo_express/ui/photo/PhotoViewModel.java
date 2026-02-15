package ru.example.dactylo_express.ui.photo;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.io.File;
import java.util.List;

import ru.example.dactylo_express.data.database.entity.MediaFile;
import ru.example.dactylo_express.data.repository.MediaFileRepository;

/**
 * ViewModel для экрана фотофиксации.
 */
public class PhotoViewModel extends AndroidViewModel {

    private final MediaFileRepository repository;

    // ID текущего дела
    private final MutableLiveData<Long> caseId = new MutableLiveData<>();

    // Список фото (реактивно обновляется)
    private final LiveData<List<MediaFile>> photos;

    // Состояния UI
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> toastMessage = new MutableLiveData<>();

    // ID текущего пользователя
    private String currentUserId;

    public PhotoViewModel(@NonNull Application app) {
        super(app);
        repository = new MediaFileRepository(app);

        // Фото загружаются автоматически при изменении caseId
        photos = Transformations.switchMap(caseId, id -> {
            if (id == null || id <= 0) {
                return new MutableLiveData<>();
            }
            return repository.getPhotosByCaseId(id);
        });
    }

    // === СЕТТЕРЫ ===

    public void setCaseId(long id) {
        caseId.setValue(id);
    }

    public void setUserId(String userId) {
        this.currentUserId = userId;
    }

    // === ГЕТТЕРЫ ===

    public LiveData<List<MediaFile>> getPhotos() {
        return photos;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Event<String>> getToastMessage() {
        return toastMessage;
    }

    // === ДЕЙСТВИЯ ===

    /**
     * Сохранить новое фото.
     */
    public void savePhoto(String filePath, String description) {
        Long id = caseId.getValue();
        if (id == null || id <= 0) {
            toastMessage.setValue(new Event<>("Ошибка: дело не выбрано"));
            return;
        }

        isLoading.setValue(true);

        // Создаём объект MediaFile
        MediaFile photo = new MediaFile();
        photo.setCaseId(id);
        photo.setFilePath(filePath);
        photo.setMediaType(MediaFile.TYPE_PHOTO);
        photo.setDescription(description != null ? description : "");
        photo.setCreatedBy(currentUserId);
        photo.setCreatedAt(System.currentTimeMillis());

        // Получаем размер файла
        File file = new File(filePath);
        if (file.exists()) {
            photo.setFileSize(file.length());
            photo.setFileName(file.getName());
        }

        // Сохраняем в БД
        repository.insert(photo, newId -> {
            getApplication().getMainExecutor().execute(() -> {
                isLoading.setValue(false);
                toastMessage.setValue(new Event<>("Фото сохранено"));
            });
        });
    }

    /**
     * Обновить описание фото.
     */
    public void updateDescription(MediaFile photo, String newDescription) {
        photo.setDescription(newDescription);
        repository.update(photo);
        toastMessage.setValue(new Event<>("Описание обновлено"));
    }

    /**
     * Удалить фото.
     */
    public void deletePhoto(MediaFile photo) {
        // Удаляем файл с диска
        if (photo.getFilePath() != null) {
            File file = new File(photo.getFilePath());
            if (file.exists()) {
                file.delete();
            }
        }

        // Удаляем из БД
        repository.delete(photo);
        toastMessage.setValue(new Event<>("Фото удалено"));
    }

    /**
     * Пометить как вещдок.
     */
    public void markAsEvidence(MediaFile photo, String evidenceNumber) {
        repository.markAsEvidence(photo.getId(), evidenceNumber);
        toastMessage.setValue(new Event<>("Добавлено как вещдок №" + evidenceNumber));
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