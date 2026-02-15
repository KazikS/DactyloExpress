package ru.example.dactylo_express.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import ru.example.dactylo_express.data.database.entity.Case;

import java.util.List;

/**
 * DAO для работы с таблицей дел.
 */
@Dao
public interface CaseDao {

    // === INSERT ===

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Case caseEntity);

    // === UPDATE ===

    @Update
    void update(Case caseEntity);

    @Query("UPDATE cases SET status = :status, updated_at = :updatedAt WHERE id = :caseId")
    void updateStatus(long caseId, int status, long updatedAt);

    @Query("UPDATE cases SET status = :status, closed_at = :closedAt, updated_at = :updatedAt WHERE id = :caseId")
    void closeCase(long caseId, int status, long closedAt, long updatedAt);

    // === DELETE ===

    @Delete
    void delete(Case caseEntity);

    @Query("DELETE FROM cases WHERE id = :id")
    void deleteById(long id);

    // === SELECT ===

    @Query("SELECT * FROM cases WHERE id = :id")
    LiveData<Case> getById(long id);

    @Query("SELECT * FROM cases WHERE id = :id")
    Case getByIdSync(long id);

    @Query("SELECT * FROM cases WHERE case_number = :caseNumber")
    LiveData<Case> getByCaseNumber(String caseNumber);

    @Query("SELECT * FROM cases ORDER BY created_at DESC")
    LiveData<List<Case>> getAll();

    @Query("SELECT * FROM cases ORDER BY created_at DESC")
    List<Case> getAllSync();

    // === ФИЛЬТРАЦИЯ ===

    // По статусу
    @Query("SELECT * FROM cases WHERE status = :status ORDER BY updated_at DESC")
    LiveData<List<Case>> getByStatus(int status);

    // Открытые дела
    @Query("SELECT * FROM cases WHERE status IN (0, 1) ORDER BY updated_at DESC")
    LiveData<List<Case>> getOpenCases();

    // Закрытые дела
    @Query("SELECT * FROM cases WHERE status IN (3, 4) ORDER BY closed_at DESC")
    LiveData<List<Case>> getClosedCases();

    // По следователю
    @Query("SELECT * FROM cases WHERE investigator_id = :investigatorId ORDER BY updated_at DESC")
    LiveData<List<Case>> getByInvestigator(String investigatorId);

    // По категории
    @Query("SELECT * FROM cases WHERE category = :category ORDER BY created_at DESC")
    LiveData<List<Case>> getByCategory(int category);

    // === ПОИСК ===

    @Query("SELECT * FROM cases WHERE " +
            "case_number LIKE '%' || :query || '%' OR " +
            "title LIKE '%' || :query || '%' OR " +
            "description LIKE '%' || :query || '%' " +
            "ORDER BY created_at DESC")
    LiveData<List<Case>> search(String query);

    // === СТАТИСТИКА ===

    @Query("SELECT COUNT(*) FROM cases")
    int getTotalCount();

    @Query("SELECT COUNT(*) FROM cases WHERE status IN (0, 1)")
    int getOpenCount();

    @Query("SELECT COUNT(*) FROM cases WHERE status = 3")
    int getSolvedCount();

    @Query("SELECT COUNT(*) FROM cases WHERE investigator_id = :investigatorId AND status IN (0, 1)")
    int getOpenCountByInvestigator(String investigatorId);

    // === ПОСЛЕДНИЕ ДЕЛА ===

    @Query("SELECT * FROM cases ORDER BY updated_at DESC LIMIT :limit")
    LiveData<List<Case>> getRecent(int limit);

    @Query("SELECT * FROM cases WHERE investigator_id = :investigatorId ORDER BY updated_at DESC LIMIT :limit")
    LiveData<List<Case>> getRecentByInvestigator(String investigatorId, int limit);
}