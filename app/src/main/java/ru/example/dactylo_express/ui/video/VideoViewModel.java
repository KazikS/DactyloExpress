package ru.example.dactylo_express.ui.video;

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
 * ViewModel для экрана видеофиксации.
 */
public class VideoViewModel extends AndroidViewModel {

    private final MediaFileRepository repository;

    // ID текущего дела
    private final MutableLiveData<Long> caseId = new MutableLiveData<>();

    // Список видео (реактивно обновляется)
    private final LiveData<List<MediaFile>> videos;

    // Состояния UI
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Event<String>> toastMessage = new MutableLiveData<>();

    // ID текущего пользователя
    private String currentUserId;

    public VideoViewModel(@NonNull Application app) {
        super(app);
        repository = new MediaFileRepository(app);

        // Видео загружаются автоматически при изменении caseId
        videos = Transformations.switchMap(caseId, id -> {
            if (id == null || id <= 0) {
                return new MutableLiveData<>();
            }
            return repository.getVideosByCaseId(id);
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

    public LiveData<List<MediaFile>> getVideos() {
        return videos;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Event<String>> getToastMessage() {
        return toastMessage;
    }

    // === ДЕЙСТВИЯ ===

    /**
     * Сохранить новое видео.
     */
    public void saveVideo(String filePath, String description) {
        Long id = caseId.getValue();
        if (id == null || id <= 0) {
            toastMessage.setValue(new Event<>("Ошибка: дело не выбрано"));
            return;
        }

        isLoading.setValue(true);

        // Создаём объект MediaFile
        MediaFile video = new MediaFile();
        video.setCaseId(id);
        video.setFilePath(filePath);
        video.setMediaType(MediaFile.TYPE_VIDEO);
        video.setDescription(description != null ? description : "");
        video.setCreatedBy(currentUserId);
        video.setCreatedAt(System.currentTimeMillis());

        // Получаем размер файла
        File file = new File(filePath);
        if (file.exists()) {
            video.setFileSize(file.length());
            video.setFileName(file.getName());
        }

        // Сохраняем в БД
        repository.insert(video, newId -> {
            getApplication().getMainExecutor().execute(() -> {
                isLoading.setValue(false);
                toastMessage.setValue(new Event<>("Видео сохранено"));
            });
        });
    }

    /**
     * Обновить описание видео.
     */
    public void updateDescription(MediaFile video, String newDescription) {
        video.setDescription(newDescription);
        repository.update(video);
        toastMessage.setValue(new Event<>("Описание обновлено"));
    }

    /**
     * Удалить видео.
     */
    public void deleteVideo(MediaFile video) {
        // Удаляем файл с диска
        if (video.getFilePath() != null) {
            File file = new File(video.getFilePath());
            if (file.exists()) {
                file.delete();
            }
        }

        // Удаляем из БД
        repository.delete(video);
        toastMessage.setValue(new Event<>("Видео удалено"));
    }

    /**
     * Пометить как вещдок.
     */
    public void markAsEvidence(MediaFile video, String evidenceNumber) {
        repository.markAsEvidence(video.getId(), evidenceNumber);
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