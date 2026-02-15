package ru.example.dactylo_express.util;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import java.util.concurrent.Executor;

/**
 * Помощник для биометрической аутентификации.
 * Работа с отпечатком пальца и Face ID.
 */
public class BiometricHelper {

    private final Context context;
    private final FragmentActivity activity;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    public interface BiometricCallback {
        void onSuccess();

        void onError(String errorMessage);

        void onFailed();
    }

    public BiometricHelper(FragmentActivity activity) {
        this.activity = activity;
        this.context = activity.getApplicationContext();
    }

    /**
     * Проверить доступность биометрии на устройстве
     *
     * @return true если биометрия доступна
     */
    public boolean isBiometricAvailable() {
        BiometricManager biometricManager = BiometricManager.from(context);
        int result = biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG |
                        BiometricManager.Authenticators.BIOMETRIC_WEAK
        );
        return result == BiometricManager.BIOMETRIC_SUCCESS;
    }

    /**
     * Получить статус биометрии
     *
     * @return Код статуса BiometricManager
     */
    public int getBiometricStatus() {
        BiometricManager biometricManager = BiometricManager.from(context);
        return biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG |
                        BiometricManager.Authenticators.BIOMETRIC_WEAK
        );
    }

    /**
     * Получить описание статуса биометрии
     */
    public String getBiometricStatusMessage() {
        int status = getBiometricStatus();
        switch (status) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                return "Биометрия доступна";
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
                return "На устройстве нет биометрического оборудования";
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
                return "Биометрическое оборудование недоступно";
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                return "Нет зарегистрированных отпечатков пальцев";
            case BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED:
                return "Требуется обновление безопасности";
            default:
                return "Неизвестный статус биометрии";
        }
    }

    /**
     * Показать диалог биометрической аутентификации
     */
    public void authenticate(BiometricCallback callback) {
        if (!isBiometricAvailable()) {
            callback.onError(getBiometricStatusMessage());
            return;
        }

        Executor executor = ContextCompat.getMainExecutor(context);

        biometricPrompt = new BiometricPrompt(activity, executor,
                new BiometricPrompt.AuthenticationCallback() {

                    @Override
                    public void onAuthenticationSucceeded(
                            @NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        callback.onSuccess();
                    }

                    @Override
                    public void onAuthenticationError(int errorCode,
                                                      @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        callback.onError(errString.toString());
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();
                        callback.onFailed();
                    }
                }
        );

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Дактило-Экспресс")
                .setSubtitle("Вход по отпечатку пальца")
                .setDescription("Приложите палец к сканеру для входа в систему")
                .setNegativeButtonText("Отмена")
                .setConfirmationRequired(false)
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    /**
     * Отменить текущую аутентификацию
     */
    public void cancelAuthentication() {
        if (biometricPrompt != null) {
            biometricPrompt.cancelAuthentication();
        }
    }
}
