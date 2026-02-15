package ru.example.dactylo_express.ui.notes;

import android.app.Application;
import android.os.Build;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import ru.example.dactylo_express.data.database.entity.Note;
import ru.example.dactylo_express.data.repository.NoteRepository;

import java.util.List;

/**
 * ViewModel для экрана заметок.
 * Управляет данными заметок и состоянием UI.
 */
public class NotesViewModel extends AndroidViewModel {

    private final NoteRepository repository;

    // ID текущего дела (если заметки привязаны к делу)
    private final MutableLiveData<Long> currentCaseId = new MutableLiveData<>();

    // Список заметок (реактивно обновляется при изменении caseId)
    private final LiveData<List<Note>> notes;

    // Состояния UI
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> toastMessage = new MutableLiveData<>();
    private final MutableLiveData<Event<Long>> noteCreated = new MutableLiveData<>();
    private final MutableLiveData<Event<Long>> noteDeleted = new MutableLiveData<>();

    // Текст в поле ввода (для двустороннего биндинга)
    public final MutableLiveData<String> noteTitle = new MutableLiveData<>("");
    public final MutableLiveData<String> noteContent = new MutableLiveData<>("");
    public final MutableLiveData<Integer> notePriority = new MutableLiveData<>(Note.PRIORITY_NORMAL);

    // ID текущего пользователя (для createdBy)
    private String currentUserId;

    public NotesViewModel(@NonNull Application application) {
        super(application);
        repository = new NoteRepository(application);

        // Заметки реактивно обновляются при смене caseId
        notes = Transformations.switchMap(currentCaseId, caseId -> {
            if (caseId == null || caseId <= 0) {
                return new MutableLiveData<>();
            }
            return repository.getNotesByCaseId(caseId);
        });
    }

    // === Установка контекста ===

    /**
     * Установить ID дела для отображения заметок.
     */
    public void setCaseId(long caseId) {
        currentCaseId.setValue(caseId);
    }

    /**
     * Установить текущего пользователя.
     */
    public void setCurrentUserId(String userId) {
        this.currentUserId = userId;
    }

    // === LiveData геттеры ===

    public LiveData<List<Note>> getNotes() {
        return notes;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Event<String>> getToastMessage() {
        return toastMessage;
    }

    public LiveData<Event<Long>> getNoteCreated() {
        return noteCreated;
    }

    public LiveData<Event<Long>> getNoteDeleted() {
        return noteDeleted;
    }

    // === Действия ===

    /**
     * Сохранить новую заметку.
     */
    public void saveNote() {
        String title = noteTitle.getValue();
        String content = noteContent.getValue();
        Integer priority = notePriority.getValue();
        Long caseId = currentCaseId.getValue();

        // Валидация
        if (TextUtils.isEmpty(title) && TextUtils.isEmpty(content)) {
            errorMessage.setValue("Введите заголовок или текст заметки");
            return;
        }

        if (caseId == null || caseId <= 0) {
            errorMessage.setValue("Не выбрано дело");
            return;
        }

        // Очищаем ошибку
        errorMessage.setValue(null);
        isLoading.setValue(true);

        // Создаём заметку
        String noteTitle = !TextUtils.isEmpty(title) ? title : "Без заголовка";
        Note note = new Note(noteTitle, caseId);
        note.setContent(content != null ? content : "");
        note.setPriority(priority != null ? priority : Note.PRIORITY_NORMAL);
        note.setCreatedBy(currentUserId);

        // Сохраняем
        repository.insert(note, id -> {
            // Callback выполняется в фоновом потоке, переключаемся на главный
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                getApplication().getMainExecutor().execute(() -> {
                    isLoading.setValue(false);
                    clearInput();
                    noteCreated.setValue(new Event<>(id));
                    toastMessage.setValue(new Event<>("Заметка сохранена"));
                });
            }
        });
    }

    /**
     * Сохранить заметку с указанным текстом (упрощённый вариант).
     */
    public void saveNote(String text) {
        if (TextUtils.isEmpty(text)) {
            errorMessage.setValue("Введите текст заметки");
            return;
        }

        noteTitle.setValue("");
        noteContent.setValue(text);
        saveNote();
    }

    /**
     * Удалить заметку.
     */
    public void deleteNote(Note note) {
        if (note == null) return;

        repository.delete(note);
        noteDeleted.setValue(new Event<>(note.getId()));
        toastMessage.setValue(new Event<>("Заметка удалена"));
    }

    /**
     * Удалить заметку по ID.
     */
    public void deleteNote(long noteId) {
        repository.deleteById(noteId);
        noteDeleted.setValue(new Event<>(noteId));
        toastMessage.setValue(new Event<>("Заметка удалена"));
    }

    /**
     * Обновить заметку.
     */
    public void updateNote(Note note) {
        if (note == null) return;
        repository.update(note);
        toastMessage.setValue(new Event<>("Заметка обновлена"));
    }

    /**
     * Изменить приоритет заметки.
     */
    public void updatePriority(Note note, int newPriority) {
        if (note == null) return;
        note.setPriority(newPriority);
        repository.update(note);
    }

    /**
     * Очистить поля ввода.
     */
    public void clearInput() {
        noteTitle.setValue("");
        noteContent.setValue("");
        notePriority.setValue(Note.PRIORITY_NORMAL);
    }

    /**
     * Очистить сообщение об ошибке.
     */
    public void clearError() {
        errorMessage.setValue(null);
    }

    /**
     * Установить приоритет для новой заметки.
     */
    public void setSelectedPriority(int priority) {
        notePriority.setValue(priority);
    }

    // === Event wrapper для одноразовых событий ===

    /**
     * Обёртка для событий, которые должны быть обработаны только один раз.
     * Например: показать Toast, перейти на другой экран.
     */
    public static class Event<T> {
        private final T content;
        private boolean hasBeenHandled = false;

        public Event(T content) {
            this.content = content;
        }

        /**
         * Получить содержимое, если ещё не было обработано.
         * @return содержимое или null если уже обработано
         */
        public T getContentIfNotHandled() {
            if (hasBeenHandled) {
                return null;
            }
            hasBeenHandled = true;
            return content;
        }

        /**
         * Получить содержимое в любом случае (для повторного использования).
         */
        public T peekContent() {
            return content;
        }
    }
}