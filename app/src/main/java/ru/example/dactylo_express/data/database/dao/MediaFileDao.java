package ru.example.dactylo_express.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import ru.example.dactylo_express.data.database.entity.MediaFile;

import java.util.List;

/**
 * DAO для работы с таблицей медиафайлов.
 */
@Dao
public interface MediaFileDao {

    // === INSERT ===

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(MediaFile mediaFile);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<MediaFile> mediaFiles);

    // === UPDATE ===

    @Update
    void update(MediaFile mediaFile);

    // Пометить как вещдок
    @Query("UPDATE media_files SET is_evidence = 1, evidence_number = :evidenceNumber WHERE id = :id")
    void markAsEvidence(long id, String evidenceNumber);

    // === DELETE ===

    @Delete
    void delete(MediaFile mediaFile);

    @Query("DELETE FROM media_files WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM media_files WHERE case_id = :caseId")
    void deleteAllByCase(long caseId);

    // === SELECT ===

    @Query("SELECT * FROM media_files WHERE id = :id")
    LiveData<MediaFile> getById(long id);

    @Query("SELECT * FROM media_files WHERE id = :id")
    MediaFile getByIdSync(long id);

    // Все медиа по делу
    @Query("SELECT * FROM media_files WHERE case_id = :caseId ORDER BY created_at DESC")
    LiveData<List<MediaFile>> getByCaseId(long caseId);

    @Query("SELECT * FROM media_files WHERE case_id = :caseId ORDER BY created_at DESC")
    List<MediaFile> getByCaseIdSync(long caseId);

    // Только фото по делу
    @Query("SELECT * FROM media_files WHERE case_id = :caseId AND media_type = 0 ORDER BY created_at DESC")
    LiveData<List<MediaFile>> getPhotosByCaseId(long caseId);

    // Только видео по делу
    @Query("SELECT * FROM media_files WHERE case_id = :caseId AND media_type = 1 ORDER BY created_at DESC")
    LiveData<List<MediaFile>> getVideosByCaseId(long caseId);

    // Вещдоки по делу
    @Query("SELECT * FROM media_files WHERE case_id = :caseId AND is_evidence = 1 ORDER BY evidence_number")
    LiveData<List<MediaFile>> getEvidenceByCaseId(long caseId);

    // По типу
    @Query("SELECT * FROM media_files WHERE case_id = :caseId AND media_type = :mediaType ORDER BY created_at DESC")
    LiveData<List<MediaFile>> getByCaseAndType(long caseId, int mediaType);

    // === СТАТИСТИКА ===

    @Query("SELECT COUNT(*) FROM media_files WHERE case_id = :caseId")
    int getCountByCase(long caseId);

    @Query("SELECT COUNT(*) FROM media_files WHERE case_id = :caseId AND media_type = 0")
    int getPhotosCountByCase(long caseId);

    @Query("SELECT COUNT(*) FROM media_files WHERE case_id = :caseId AND media_type = 1")
    int getVideosCountByCase(long caseId);

    @Query("SELECT COUNT(*) FROM media_files WHERE case_id = :caseId AND is_evidence = 1")
    int getEvidenceCountByCase(long caseId);

    @Query("SELECT SUM(file_size) FROM media_files WHERE case_id = :caseId")
    long getTotalSizeByCase(long caseId);

    // === ПОИСК ===

    @Query("SELECT * FROM media_files WHERE case_id = :caseId AND " +
            "(title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%') " +
            "ORDER BY created_at DESC")
    LiveData<List<MediaFile>> searchInCase(long caseId, String query);
}