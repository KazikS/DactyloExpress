package ru.example.dactylo_express.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import ru.example.dactylo_express.data.database.entity.GeoMark;

import java.util.List;

/**
 * DAO для работы с таблицей геометок.
 */
@Dao
public interface GeoMarkDao {

    // === INSERT ===

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(GeoMark geoMark);

    // === UPDATE ===

    @Update
    void update(GeoMark geoMark);

    // === DELETE ===

    @Delete
    void delete(GeoMark geoMark);

    @Query("DELETE FROM geomarks WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM geomarks WHERE case_id = :caseId")
    void deleteAllByCase(long caseId);

    // === SELECT ===

    @Query("SELECT * FROM geomarks WHERE id = :id")
    LiveData<GeoMark> getById(long id);

    @Query("SELECT * FROM geomarks WHERE id = :id")
    GeoMark getByIdSync(long id);

    // Геометки по делу
    @Query("SELECT * FROM geomarks WHERE case_id = :caseId ORDER BY created_at DESC")
    LiveData<List<GeoMark>> getByCaseId(long caseId);

    @Query("SELECT * FROM geomarks WHERE case_id = :caseId ORDER BY created_at DESC")
    List<GeoMark> getByCaseIdSync(long caseId);

    // По типу метки
    @Query("SELECT * FROM geomarks WHERE case_id = :caseId AND mark_type = :markType ORDER BY created_at DESC")
    LiveData<List<GeoMark>> getByCaseAndType(long caseId, int markType);

    // Все места преступлений
    @Query("SELECT * FROM geomarks WHERE mark_type = 0 ORDER BY created_at DESC")
    LiveData<List<GeoMark>> getAllCrimeScenes();

    // === ПОИСК ===

    @Query("SELECT * FROM geomarks WHERE case_id = :caseId AND " +
            "(title LIKE '%' || :query || '%' OR address LIKE '%' || :query || '%') " +
            "ORDER BY created_at DESC")
    LiveData<List<GeoMark>> searchInCase(long caseId, String query);

    // Поиск по координатам (в радиусе)
    // Примечание: это упрощённая версия, для точного расчёта нужна формула Хаверсина
    @Query("SELECT * FROM geomarks WHERE " +
            "latitude BETWEEN :minLat AND :maxLat AND " +
            "longitude BETWEEN :minLon AND :maxLon " +
            "ORDER BY created_at DESC")
    LiveData<List<GeoMark>> getInBounds(double minLat, double maxLat, double minLon, double maxLon);

    // === СТАТИСТИКА ===

    @Query("SELECT COUNT(*) FROM geomarks WHERE case_id = :caseId")
    int getCountByCase(long caseId);
}