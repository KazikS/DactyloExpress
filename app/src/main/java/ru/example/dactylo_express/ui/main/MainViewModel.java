package ru.example.dactylo_express.ui.main;

import android.app.Application;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import ru.example.dactylo_express.data.database.AppDatabase;
import ru.example.dactylo_express.data.database.entity.Case;
import ru.example.dactylo_express.data.repository.CaseRepository;

import java.util.List;

/**
 * ViewModel для MainActivity.
 * Управляет списком дел и их созданием.
 */
public class MainViewModel extends AndroidViewModel {

    private final CaseRepository repository;

    // Список всех дел
    private final LiveData<List<Case>> allCases;

    // События UI
    private final MutableLiveData<Event<Case>> navigateToCase = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> toastMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    // ID текущего пользователя
    private String currentUserId;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = new CaseRepository(application);

        // Подгружаем все дела из БД
        allCases = repository.getAllCases();
    }

    // === Геттеры для LiveData ===

    public LiveData<List<Case>> getAllCases() {
        return allCases;
    }

    public LiveData<Event<Case>> getNavigateToCase() {
        return navigateToCase;
    }

    public LiveData<Event<String>> getToastMessage() {
        return toastMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    // === Установка пользователя ===

    public void setCurrentUserId(String userId) {
        this.currentUserId = userId;
    }

    // === Действия ===

    /**
     * Создать новое дело с указанной категорией.
     */
    public void createNewCase(int category) {
        isLoading.setValue(true);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Генерируем номер дела
            String caseNumber = repository.generateCaseNumber();

            // Создаём дело
            Case newCase = new Case(caseNumber);
            newCase.setTitle(getCategoryTitle(category));
            newCase.setStatus(Case.STATUS_OPEN);
            newCase.setCategory(category);
            newCase.setCreatedBy(currentUserId);
            newCase.setInvestigatorId(currentUserId);

            // Сохраняем в БД
            repository.insert(newCase, id -> {
                newCase.setId(id);

                // Переключаемся на главный поток
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    getApplication().getMainExecutor().execute(() -> {
                        isLoading.setValue(false);
                        toastMessage.setValue(new Event<>("Дело " + caseNumber + " создано"));
                        navigateToCase.setValue(new Event<>(newCase));
                    });
                }
            });
        });
    }

    /**
     * Создать новое дело (без категории - будет "Другое").
     */
    public void createNewCase() {
        createNewCase(Case.CATEGORY_OTHER);
    }

    /**
     * Получить название дела по категории.
     */
    private String getCategoryTitle(int category) {
        switch (category) {
            case Case.CATEGORY_THEFT: return "Кража";
            case Case.CATEGORY_ROBBERY: return "Грабёж";
            case Case.CATEGORY_FRAUD: return "Мошенничество";
            case Case.CATEGORY_ASSAULT: return "Нападение";
            case Case.CATEGORY_MURDER: return "Убийство";
            case Case.CATEGORY_DRUGS: return "Наркотики";
            case Case.CATEGORY_VANDALISM: return "Вандализм";
            default: return "Новое дело";
        }
    }

    /**
     * Открыть существующее дело.
     */
    public void openCase(Case caseEntity) {
        navigateToCase.setValue(new Event<>(caseEntity));
    }

    /**
     * Удалить дело.
     */
    public void deleteCase(Case caseEntity) {
        repository.delete(caseEntity);
        toastMessage.setValue(new Event<>("Дело удалено"));
    }

    /**
     * Удалить все дела.
     */
    public void deleteAllCases() {
        repository.deleteAll();
        toastMessage.setValue(new Event<>("Все дела удалены"));
    }

    /**
     * Получить дела текущего пользователя.
     */
    public LiveData<List<Case>> getMyCases() {
        if (currentUserId != null) {
            return repository.getCasesByInvestigator(currentUserId);
        }
        return allCases;
    }

    // === Event wrapper ===

    public static class Event<T> {
        private final T content;
        private boolean hasBeenHandled = false;

        public Event(T content) {
            this.content = content;
        }

        public T getContentIfNotHandled() {
            if (hasBeenHandled) {
                return null;
            }
            hasBeenHandled = true;
            return content;
        }

        public T peekContent() {
            return content;
        }
    }
}