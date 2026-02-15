package ru.example.dactylo_express.data.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import ru.example.dactylo_express.data.database.entity.Note;

import java.util.List;

/**
 * DAO для работы с таблицей заметок.
 */
@Dao
public interface NoteDao {

    // === INSERT ===

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Note note);

    // === UPDATE ===

    @Update
    void update(Note note);

    // === DELETE ===

    @Delete
    void delete(Note note);

    @Query("DELETE FROM notes WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM notes WHERE case_id = :caseId")
    void deleteAllByCase(long caseId);

    // === SELECT ===

    @Query("SELECT * FROM notes WHERE id = :id")
    LiveData<Note> getById(long id);

    @Query("SELECT * FROM notes WHERE id = :id")
    Note getByIdSync(long id);

    // Заметки по делу
    @Query("SELECT * FROM notes WHERE case_id = :caseId ORDER BY priority DESC, created_at DESC")
    LiveData<List<Note>> getByCaseId(long caseId);

    @Query("SELECT * FROM notes WHERE case_id = :caseId ORDER BY priority DESC, created_at DESC")
    List<Note> getByCaseIdSync(long caseId);

    // Заметки по приоритету
    @Query("SELECT * FROM notes WHERE case_id = :caseId AND priority = :priority ORDER BY created_at DESC")
    LiveData<List<Note>> getByCaseAndPriority(long caseId, int priority);

    // Срочные заметки
    @Query("SELECT * FROM notes WHERE priority = 3 ORDER BY created_at DESC")
    LiveData<List<Note>> getUrgent();

    // === ПОИСК ===

    @Query("SELECT * FROM notes WHERE case_id = :caseId AND " +
            "(title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%') " +
            "ORDER BY created_at DESC")
    LiveData<List<Note>> searchInCase(long caseId, String query);

    // === СТАТИСТИКА ===

    @Query("SELECT COUNT(*) FROM notes WHERE case_id = :caseId")
    int getCountByCase(long caseId);
}