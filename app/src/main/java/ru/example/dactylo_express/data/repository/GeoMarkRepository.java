package ru.example.dactylo_express.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

import ru.example.dactylo_express.data.database.AppDatabase;
import ru.example.dactylo_express.data.database.dao.GeoMarkDao;
import ru.example.dactylo_express.data.database.entity.GeoMark;

/**
 * Репозиторий для работы с геометками.
 */
public class GeoMarkRepository {

    private final GeoMarkDao dao;

    public GeoMarkRepository(Application app) {
        AppDatabase db = AppDatabase.getDatabase(app);
        dao = db.geoMarkDao();
    }

    // === ЗАПРОСЫ ===

    public LiveData<List<GeoMark>> getByCaseId(long caseId) {
        return dao.getByCaseId(caseId);
    }

    public LiveData<GeoMark> getById(long id) {
        return dao.getById(id);
    }

    // === ДЕЙСТВИЯ ===

    public void insert(GeoMark geoMark, OnInsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = dao.insert(geoMark);
            if (callback != null) {
                callback.onInserted(id);
            }
        });
    }

    public void insert(GeoMark geoMark) {
        insert(geoMark, null);
    }

    public void update(GeoMark geoMark) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.update(geoMark));
    }

    public void delete(GeoMark geoMark) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.delete(geoMark));
    }

    public void deleteById(long id) {
        AppDatabase.databaseWriteExecutor.execute(() -> dao.deleteById(id));
    }

    public interface OnInsertCallback {
        void onInserted(long id);
    }
}