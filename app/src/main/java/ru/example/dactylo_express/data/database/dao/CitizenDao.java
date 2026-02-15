package ru.example.dactylo_express.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import ru.example.dactylo_express.data.database.entity.Citizen;

import java.util.List;

/**
 * DAO для работы с таблицей граждан (фигурантов).
 */
@Dao
public interface CitizenDao {

    // === INSERT ===

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Citizen citizen);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<Citizen> citizens);

    // === UPDATE ===

    @Update
    void update(Citizen citizen);

    // === DELETE ===

    @Delete
    void delete(Citizen citizen);

    @Query("DELETE FROM citizens WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM citizens")
    void deleteAll();

    // === SELECT ===

    @Query("SELECT * FROM citizens WHERE id = :id")
    LiveData<Citizen> getById(long id);

    @Query("SELECT * FROM citizens WHERE id = :id")
    Citizen getByIdSync(long id);

    @Query("SELECT * FROM citizens ORDER BY last_name, first_name")
    LiveData<List<Citizen>> getAll();

    @Query("SELECT * FROM citizens ORDER BY last_name, first_name")
    List<Citizen> getAllSync();

    // === ПОИСК ===

    // Поиск по ФИО
    @Query("SELECT * FROM citizens WHERE " +
            "last_name LIKE '%' || :query || '%' OR " +
            "first_name LIKE '%' || :query || '%' OR " +
            "middle_name LIKE '%' || :query || '%' OR " +
            "nickname LIKE '%' || :query || '%' " +
            "ORDER BY last_name, first_name")
    LiveData<List<Citizen>> searchByName(String query);

    // Поиск по паспорту
    @Query("SELECT * FROM citizens WHERE " +
            "passport_series = :series AND passport_number = :number")
    LiveData<Citizen> findByPassport(String series, String number);

    // Поиск в розыске
    @Query("SELECT * FROM citizens WHERE wanted_status > 0 ORDER BY wanted_status DESC, last_name")
    LiveData<List<Citizen>> getWanted();

    // Поиск по статусу розыска
    @Query("SELECT * FROM citizens WHERE wanted_status = :status ORDER BY last_name, first_name")
    LiveData<List<Citizen>> getByWantedStatus(int status);

    // === СТАТИСТИКА ===

    @Query("SELECT COUNT(*) FROM citizens")
    int getTotalCount();

    @Query("SELECT COUNT(*) FROM citizens WHERE wanted_status > 0")
    int getWantedCount();

    // === СВЯЗАННЫЕ ЗАПРОСЫ (для дел) ===

    // Получить всех граждан по делу
    @Query("SELECT c.* FROM citizens c " +
            "INNER JOIN case_citizens cc ON c.id = cc.citizen_id " +
            "WHERE cc.case_id = :caseId " +
            "ORDER BY cc.role, c.last_name")
    LiveData<List<Citizen>> getCitizensByCase(long caseId);

    @Query("SELECT c.* FROM citizens c " +
            "INNER JOIN case_citizens cc ON c.id = cc.citizen_id " +
            "WHERE cc.case_id = :caseId " +
            "ORDER BY cc.role, c.last_name")
    List<Citizen> getCitizensByCaseSync(long caseId);

    // Получить граждан по роли в деле
    @Query("SELECT c.* FROM citizens c " +
            "INNER JOIN case_citizens cc ON c.id = cc.citizen_id " +
            "WHERE cc.case_id = :caseId AND cc.role = :role " +
            "ORDER BY c.last_name")
    LiveData<List<Citizen>> getCitizensByCaseAndRole(long caseId, int role);
}