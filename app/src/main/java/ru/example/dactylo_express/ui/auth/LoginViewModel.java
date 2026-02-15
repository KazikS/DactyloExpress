package ru.example.dactylo_express.ui.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import ru.example.dactylo_express.data.database.entity.User;
import ru.example.dactylo_express.data.repository.UserRepository;

/**
 * ViewModel для экрана авторизации.
 * Управляет логикой аутентификации и состоянием UI.
 */
public class LoginViewModel extends AndroidViewModel {

    private final UserRepository userRepository;

    // LiveData для состояния UI
    private final MutableLiveData<LoginState> loginState = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    // Результат успешной авторизации
    private final MutableLiveData<User> authenticatedUser = new MutableLiveData<>();

    public LoginViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
    }

    /**
     * Выполнить авторизацию по ID и паролю
     */
    public void login(String serviceId, String password) {
        // Валидация
        if (serviceId == null || serviceId.trim().isEmpty()) {
            errorMessage.postValue("Введите служебный ID");
            loginState.postValue(LoginState.ERROR);
            return;
        }

        if (password == null || password.isEmpty()) {
            errorMessage.postValue("Введите пароль");
            loginState.postValue(LoginState.ERROR);
            return;
        }

        isLoading.postValue(true);
        loginState.postValue(LoginState.LOADING);

        userRepository.authenticate(serviceId.trim(), password,
                new UserRepository.AuthCallback() {
                    @Override
                    public void onSuccess(User user) {
                        isLoading.postValue(false);
                        authenticatedUser.postValue(user);
                        loginState.postValue(LoginState.SUCCESS);
                    }

                    @Override
                    public void onError(String message) {
                        isLoading.postValue(false);
                        errorMessage.postValue(message);
                        loginState.postValue(LoginState.ERROR);
                    }
                }
        );
    }

    /**
     * Авторизация по биометрии (после успешной проверки отпечатка)
     */
    public void loginWithBiometric(String serviceId) {
        if (serviceId == null || serviceId.isEmpty()) {
            errorMessage.postValue("Ошибка биометрической авторизации");
            loginState.postValue(LoginState.ERROR);
            return;
        }

        isLoading.postValue(true);
        loginState.postValue(LoginState.LOADING);

        userRepository.getUserByServiceId(serviceId,
                new UserRepository.AuthCallback() {
                    @Override
                    public void onSuccess(User user) {
                        if (user.isBiometricEnabled()) {
                            isLoading.postValue(false);
                            authenticatedUser.postValue(user);
                            loginState.postValue(LoginState.SUCCESS);
                        } else {
                            isLoading.postValue(false);
                            errorMessage.postValue("Биометрия не активирована для этого пользователя");
                            loginState.postValue(LoginState.ERROR);
                        }
                    }

                    @Override
                    public void onError(String message) {
                        isLoading.postValue(false);
                        errorMessage.postValue(message);
                        loginState.postValue(LoginState.ERROR);
                    }
                }
        );
    }

    /**
     * Сбросить состояние ошибки
     */
    public void clearError() {
        errorMessage.postValue(null);
        loginState.postValue(LoginState.IDLE);
    }

    // Getters для LiveData
    public LiveData<LoginState> getLoginState() {
        return loginState;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<User> getAuthenticatedUser() {
        return authenticatedUser;
    }

    /**
     * Состояния процесса авторизации
     */
    public enum LoginState {
        IDLE,       // Начальное состояние
        LOADING,    // Загрузка
        SUCCESS,    // Успешная авторизация
        ERROR       // Ошибка
    }
}
