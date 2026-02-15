package ru.example.dactylo_express.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import ru.example.dactylo_express.data.database.AppDatabase;
import ru.example.dactylo_express.data.database.dao.CaseDao;
import ru.example.dactylo_express.data.database.entity.Case;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Репозиторий для работы с делами.
 * Единственный источник данных для ViewModel.
 */
public class CaseRepository {

    private final CaseDao caseDao;

    public CaseRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        caseDao = db.caseDao();
    }

    // === CRUD операции ===

    /**
     * Создать новое дело.
     */
    public void insert(Case caseEntity) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            caseDao.insert(caseEntity);
        });
    }

    /**
     * Создать новое дело с callback.
     */
    public void insert(Case caseEntity, OnCaseInsertedCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = caseDao.insert(caseEntity);
            if (callback != null) {
                callback.onInserted(id);
            }
        });
    }

    /**
     * Обновить дело.
     */
    public void update(Case caseEntity) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            caseEntity.setUpdatedAt(System.currentTimeMillis());
            caseDao.update(caseEntity);
        });
    }

    /**
     * Удалить дело.
     */
    public void delete(Case caseEntity) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            caseDao.delete(caseEntity);
        });
    }

    /**
     * Удалить дело по ID.
     */
    public void deleteById(long id) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            caseDao.deleteById(id);
        });
    }

    /**
     * Удалить все дела.
     */
    public void deleteAll() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Case> all = caseDao.getAllSync();
            for (Case c : all) {
                caseDao.delete(c);
            }
        });
    }

    /**
     * Обновить статус дела.
     */
    public void updateStatus(long caseId, int status) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            caseDao.updateStatus(caseId, status, System.currentTimeMillis());
        });
    }

    /**
     * Закрыть дело.
     */
    public void closeCase(long caseId, int status) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long now = System.currentTimeMillis();
            caseDao.closeCase(caseId, status, now, now);
        });
    }

    // === Запросы с LiveData ===

    /**
     * Получить дело по ID (LiveData).
     */
    public LiveData<Case> getCaseById(long id) {
        return caseDao.getById(id);
    }

    /**
     * Получить дело по номеру (LiveData).
     */
    public LiveData<Case> getCaseByNumber(String caseNumber) {
        return caseDao.getByCaseNumber(caseNumber);
    }

    /**
     * Получить все дела (LiveData).
     */
    public LiveData<List<Case>> getAllCases() {
        return caseDao.getAll();
    }

    /**
     * Получить открытые дела (LiveData).
     */
    public LiveData<List<Case>> getOpenCases() {
        return caseDao.getOpenCases();
    }

    /**
     * Получить закрытые дела (LiveData).
     */
    public LiveData<List<Case>> getClosedCases() {
        return caseDao.getClosedCases();
    }

    /**
     * Получить дела следователя (LiveData).
     */
    public LiveData<List<Case>> getCasesByInvestigator(String investigatorId) {
        return caseDao.getByInvestigator(investigatorId);
    }

    /**
     * Получить последние дела (LiveData).
     */
    public LiveData<List<Case>> getRecentCases(int limit) {
        return caseDao.getRecent(limit);
    }

    /**
     * Получить последние дела следователя (LiveData).
     */
    public LiveData<List<Case>> getRecentCasesByInvestigator(String investigatorId, int limit) {
        return caseDao.getRecentByInvestigator(investigatorId, limit);
    }

    /**
     * Поиск дел (LiveData).
     */
    public LiveData<List<Case>> searchCases(String query) {
        return caseDao.search(query);
    }

    // === Синхронные запросы ===

    /**
     * Получить дело по ID синхронно.
     */
    public Case getCaseByIdSync(long id) {
        return caseDao.getByIdSync(id);
    }

    /**
     * Получить все дела синхронно.
     */
    public List<Case> getAllCasesSync() {
        return caseDao.getAllSync();
    }

    // === Генерация номера дела ===

    /**
     * Генерирует уникальный номер дела в формате: ГГГГ-ННННН
     */
    public String generateCaseNumber() {
        SimpleDateFormat yearFormat = new SimpleDateFormat("yyyy", Locale.getDefault());
        String year = yearFormat.format(new Date());

        List<Case> allCases = caseDao.getAllSync();
        int count = 0;
        for (Case c : allCases) {
            if (c.getCaseNumber() != null && c.getCaseNumber().startsWith(year)) {
                count++;
            }
        }

        return String.format(Locale.getDefault(), "%s-%05d", year, count + 1);
    }

    // === Callbacks ===

    public interface OnCaseInsertedCallback {
        void onInserted(long id);
    }
}