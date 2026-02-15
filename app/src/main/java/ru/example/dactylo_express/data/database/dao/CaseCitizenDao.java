package ru.example.dactylo_express.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import ru.example.dactylo_express.data.database.entity.CaseCitizen;

import java.util.List;

/**
 * DAO для работы со связующей таблицей дел и граждан.
 */
@Dao
public interface CaseCitizenDao {

    // === INSERT ===

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CaseCitizen caseCitizen);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<CaseCitizen> caseCitizens);

    // === UPDATE ===

    @Update
    void update(CaseCitizen caseCitizen);

    // Обновить роль гражданина в деле
    @Query("UPDATE case_citizens SET role = :role WHERE case_id = :caseId AND citizen_id = :citizenId")
    void updateRole(long caseId, long citizenId, int role);

    // === DELETE ===

    @Delete
    void delete(CaseCitizen caseCitizen);

    // Удалить гражданина из дела
    @Query("DELETE FROM case_citizens WHERE case_id = :caseId AND citizen_id = :citizenId")
    void removeCitizenFromCase(long caseId, long citizenId);

    // Удалить всех граждан из дела
    @Query("DELETE FROM case_citizens WHERE case_id = :caseId")
    void removeAllFromCase(long caseId);

    // === SELECT ===

    // Получить связь
    @Query("SELECT * FROM case_citizens WHERE case_id = :caseId AND citizen_id = :citizenId")
    CaseCitizen get(long caseId, long citizenId);

    // Получить всех по делу
    @Query("SELECT * FROM case_citizens WHERE case_id = :caseId ORDER BY role")
    LiveData<List<CaseCitizen>> getByCaseId(long caseId);

    @Query("SELECT * FROM case_citizens WHERE case_id = :caseId ORDER BY role")
    List<CaseCitizen> getByCaseIdSync(long caseId);

    // Получить все дела гражданина
    @Query("SELECT * FROM case_citizens WHERE citizen_id = :citizenId ORDER BY added_at DESC")
    LiveData<List<CaseCitizen>> getByCitizenId(long citizenId);

    // Получить по роли в деле
    @Query("SELECT * FROM case_citizens WHERE case_id = :caseId AND role = :role")
    LiveData<List<CaseCitizen>> getByCaseAndRole(long caseId, int role);

    // === ПРОВЕРКИ ===

    // Проверить, есть ли гражданин в деле
    @Query("SELECT EXISTS(SELECT 1 FROM case_citizens WHERE case_id = :caseId AND citizen_id = :citizenId)")
    boolean isCitizenInCase(long caseId, long citizenId);

    // === СТАТИСТИКА ===

    // Количество граждан в деле
    @Query("SELECT COUNT(*) FROM case_citizens WHERE case_id = :caseId")
    int getCitizensCountInCase(long caseId);

    // Количество дел у гражданина
    @Query("SELECT COUNT(*) FROM case_citizens WHERE citizen_id = :citizenId")
    int getCasesCountForCitizen(long citizenId);

    // Количество подозреваемых в деле
    @Query("SELECT COUNT(*) FROM case_citizens WHERE case_id = :caseId AND role = 0")
    int getSuspectsCountInCase(long caseId);
}