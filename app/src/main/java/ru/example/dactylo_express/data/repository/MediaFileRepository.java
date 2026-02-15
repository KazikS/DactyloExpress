package ru.example.dactylo_express.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

import ru.example.dactylo_express.data.database.AppDatabase;
import ru.example.dactylo_express.data.database.dao.MediaFileDao;
import ru.example.dactylo_express.data.database.entity.MediaFile;

/**
 * Репозиторий для работы с медиафайлами (фото и видео).
 * Единственный источник данных для ViewModel.
 */
public class MediaFileRepository {

    private final MediaFileDao dao;

    public MediaFileRepository(Application app) {
        AppDatabase db = AppDatabase.getDatabase(app);
        dao = db.mediaFileDao();
    }

    // === ЗАПРОСЫ (LiveData) ===

    /**
     * Получить все фото по делу.
     */
    public LiveData<List<MediaFile>> getPhotosByCaseId(long caseId) {
        return dao.getPhotosByCaseId(caseId);
    }

    /**
     * Получить все видео по делу.
     */
    public LiveData<List<MediaFile>> getVideosByCaseId(long caseId) {
        return dao.getVideosByCaseId(caseId);
    }

    /**
     * Получить все медиафайлы по делу.
     */
    public LiveData<List<MediaFile>> getAllByCaseId(long caseId) {
        return dao.getByCaseId(caseId);
    }

    /**
     * Получить вещдоки по делу.
     */
    public LiveData<List<MediaFile>> getEvidenceByCaseId(long caseId) {
        return dao.getEvidenceByCaseId(caseId);
    }

    /**
     * Получить медиафайл по ID.
     */
    public LiveData<MediaFile> getById(long id) {
        return dao.getById(id);
    }

    // === ДЕЙСТВИЯ ===

    /**
     * Добавить медиафайл.
     */
    public void insert(MediaFile file, OnInsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = dao.insert(file);
            if (callback != null) {
                callback.onInserted(id);
            }
        });
    }

    /**
     * Добавить медиафайл без callback.
     */
    public void insert(MediaFile file) {
        insert(file, null);
    }

    /**
     * Обновить медиафайл.
     */
    public void update(MediaFile file) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.update(file));
    }

    /**
     * Удалить медиафайл.
     */
    public void delete(MediaFile file) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.delete(file));
    }

    /**
     * Удалить медиафайл по ID.
     */
    public void deleteById(long id) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.deleteById(id));
    }

    /**
     * Пометить как вещдок.
     */
    public void markAsEvidence(long id, String evidenceNumber) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.markAsEvidence(id, evidenceNumber));
    }

    // === CALLBACK ===

    public interface OnInsertCallback {
        void onInserted(long id);
    }
}