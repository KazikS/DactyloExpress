package ru.example.dactylo_express.ui.currentCase;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import ru.example.dactylo_express.data.database.AppDatabase;
import ru.example.dactylo_express.data.database.dao.NoteDao;
import ru.example.dactylo_express.data.database.dao.GeoMarkDao;
import ru.example.dactylo_express.data.database.dao.MediaFileDao;
import ru.example.dactylo_express.data.database.entity.Case;
import ru.example.dactylo_express.data.database.entity.Note;
import ru.example.dactylo_express.data.database.entity.GeoMark;
import ru.example.dactylo_express.data.database.entity.MediaFile;
import ru.example.dactylo_express.data.repository.CaseRepository;

import java.util.List;

/**
 * ViewModel для CaseActivity.
 * Управляет данными конкретного дела.
 */
public class CaseViewModel extends AndroidViewModel {

    private final CaseRepository caseRepository;
    private final NoteDao noteDao;
    private final GeoMarkDao geoMarkDao;
    private final MediaFileDao mediaFileDao;

    // ID текущего дела
    private final MutableLiveData<Long> currentCaseId = new MutableLiveData<>();

    // Данные дела
    private final LiveData<Case> currentCase;

    // Связанные данные
    private final LiveData<List<Note>> notes;
    private final LiveData<List<GeoMark>> geoMarks;
    private final LiveData<List<MediaFile>> photos;
    private final LiveData<List<MediaFile>> videos;

    // Счётчики
    private final LiveData<Integer> notesCount;
    private final LiveData<Integer> photosCount;
    private final LiveData<Integer> videosCount;
    private final LiveData<Integer> geoMarksCount;

    // События UI
    private final MutableLiveData<Event<String>> toastMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    // ID текущего пользователя
    private String currentUserId;

    public CaseViewModel(@NonNull Application application) {
        super(application);

        AppDatabase db = AppDatabase.getDatabase(application);
        caseRepository = new CaseRepository(application);
        noteDao = db.noteDao();
        geoMarkDao = db.geoMarkDao();
        mediaFileDao = db.mediaFileDao();

        // Дело реактивно загружается при изменении ID
        currentCase = Transformations.switchMap(currentCaseId, id -> {
            if (id == null || id <= 0) {
                return new MutableLiveData<>();
            }
            return caseRepository.getCaseById(id);
        });

        // Заметки дела
        notes = Transformations.switchMap(currentCaseId, id -> {
            if (id == null || id <= 0) {
                return new MutableLiveData<>();
            }
            return noteDao.getByCaseId(id);
        });

        // Геометки дела
        geoMarks = Transformations.switchMap(currentCaseId, id -> {
            if (id == null || id <= 0) {
                return new MutableLiveData<>();
            }
            return geoMarkDao.getByCaseId(id);
        });

        // Фото дела
        photos = Transformations.switchMap(currentCaseId, id -> {
            if (id == null || id <= 0) {
                return new MutableLiveData<>();
            }
            return mediaFileDao.getPhotosByCaseId(id);
        });

        // Видео дела
        videos = Transformations.switchMap(currentCaseId, id -> {
            if (id == null || id <= 0) {
                return new MutableLiveData<>();
            }
            return mediaFileDao.getVideosByCaseId(id);
        });

        // Счётчики
        notesCount = Transformations.map(notes, list -> list != null ? list.size() : 0);
        photosCount = Transformations.map(photos, list -> list != null ? list.size() : 0);
        videosCount = Transformations.map(videos, list -> list != null ? list.size() : 0);
        geoMarksCount = Transformations.map(geoMarks, list -> list != null ? list.size() : 0);
    }

    // === Установка контекста ===

    public void setCaseId(long caseId) {
        currentCaseId.setValue(caseId);
    }

    public void setCurrentUserId(String userId) {
        this.currentUserId = userId;
    }

    public Long getCaseId() {
        return currentCaseId.getValue();
    }

    // === Геттеры для LiveData ===

    public LiveData<Case> getCurrentCase() {
        return currentCase;
    }

    public LiveData<List<Note>> getNotes() {
        return notes;
    }

    public LiveData<List<GeoMark>> getGeoMarks() {
        return geoMarks;
    }

    public LiveData<List<MediaFile>> getPhotos() {
        return photos;
    }

    public LiveData<List<MediaFile>> getVideos() {
        return videos;
    }

    public LiveData<Integer> getNotesCount() {
        return notesCount;
    }

    public LiveData<Integer> getPhotosCount() {
        return photosCount;
    }

    public LiveData<Integer> getVideosCount() {
        return videosCount;
    }

    public LiveData<Integer> getGeoMarksCount() {
        return geoMarksCount;
    }

    public LiveData<Event<String>> getToastMessage() {
        return toastMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // === Действия с делом ===

    public void updateTitle(String title) {
        Case caseEntity = currentCase.getValue();
        if (caseEntity != null) {
            caseEntity.setTitle(title);
            caseRepository.update(caseEntity);
        }
    }

    public void updateDescription(String description) {
        Case caseEntity = currentCase.getValue();
        if (caseEntity != null) {
            caseEntity.setDescription(description);
            caseRepository.update(caseEntity);
        }
    }

    public void updateStatus(int status) {
        Long id = currentCaseId.getValue();
        if (id != null) {
            caseRepository.updateStatus(id, status);
            toastMessage.setValue(new Event<>("Статус обновлён"));
        }
    }

    public void closeCase(boolean solved) {
        Long id = currentCaseId.getValue();
        if (id != null) {
            int status = solved ? Case.STATUS_CLOSED_SOLVED : Case.STATUS_CLOSED_UNSOLVED;
            caseRepository.closeCase(id, status);
            toastMessage.setValue(new Event<>("Дело закрыто"));
        }
    }

    public void deleteCase() {
        Case caseEntity = currentCase.getValue();
        if (caseEntity != null) {
            caseRepository.delete(caseEntity);
            toastMessage.setValue(new Event<>("Дело удалено"));
        }
    }

    // === Event wrapper ===

    public static class Event<T> {
        private final T content;
        private boolean hasBeenHandled = false;

        public Event(T content) {
            this.content = content;
        }

        public T getContentIfNotHandled() {
            if (hasBeenHandled) {
                return null;
            }
            hasBeenHandled = true;
            return content;
        }

        public T peekContent() {
            return content;
        }
    }
}