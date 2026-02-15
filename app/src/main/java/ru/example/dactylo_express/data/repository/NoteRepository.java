package ru.example.dactylo_express.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import ru.example.dactylo_express.data.database.AppDatabase;
import ru.example.dactylo_express.data.database.dao.NoteDao;
import ru.example.dactylo_express.data.database.entity.Note;

import java.util.List;

/**
 * Репозиторий для работы с заметками.
 * Единственный источник данных для ViewModel.
 */
public class NoteRepository {

    private final NoteDao noteDao;

    public NoteRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        noteDao = db.noteDao();
    }

    // === CRUD операции ===

    /**
     * Добавить заметку.
     */
    public void insert(Note note) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            noteDao.insert(note);
        });
    }

    /**
     * Добавить заметку с callback.
     */
    public void insert(Note note, OnInsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = noteDao.insert(note);
            if (callback != null) {
                callback.onInserted(id);
            }
        });
    }

    /**
     * Обновить заметку.
     */
    public void update(Note note) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            note.setUpdatedAt(System.currentTimeMillis());
            noteDao.update(note);
        });
    }

    /**
     * Удалить заметку.
     */
    public void delete(Note note) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            noteDao.delete(note);
        });
    }

    /**
     * Удалить заметку по ID.
     */
    public void deleteById(long noteId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            noteDao.deleteById(noteId);
        });
    }

    // === Запросы с LiveData ===

    /**
     * Получить заметку по ID (LiveData).
     */
    public LiveData<Note> getNoteById(long noteId) {
        return noteDao.getById(noteId);
    }

    /**
     * Получить все заметки дела (LiveData).
     */
    public LiveData<List<Note>> getNotesByCaseId(long caseId) {
        return noteDao.getByCaseId(caseId);
    }

    /**
     * Получить срочные заметки.
     */
    public LiveData<List<Note>> getUrgentNotes() {
        return noteDao.getUrgent();
    }

    // === Синхронные запросы ===

    /**
     * Получить заметку синхронно.
     */
    public Note getNoteByIdSync(long noteId) {
        return noteDao.getByIdSync(noteId);
    }

    /**
     * Поиск заметок в деле.
     */
    public List<Note> searchInCase(long caseId, String query) {
        return noteDao.searchInCase(caseId, "%" + query + "%").getValue();
    }

    /**
     * Количество заметок в деле.
     */
    public int getCountByCase(long caseId) {
        return noteDao.getCountByCase(caseId);
    }

    // === Callbacks ===

    public interface OnInsertCallback {
        void onInserted(long id);
    }
}