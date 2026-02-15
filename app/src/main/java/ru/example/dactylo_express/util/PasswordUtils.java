package ru.example.dactylo_express.util;

import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Утилита для работы с паролями.
 * Хэширование и проверка паролей.
 */
public class PasswordUtils {

    private static final String SALT = "DactyloExpress_Salt_2025";  // В продакшене использовать уникальную соль для каждого пользователя

    /**
     * Хэширует пароль с использованием SHA-256
     *
     * @param password Исходный пароль
     * @return Хэш пароля в Base64
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String saltedPassword = password + SALT;
            byte[] hash = digest.digest(saltedPassword.getBytes(StandardCharsets.UTF_8));
            // Используем android.util.Base64 вместо java.util.Base64
            return Base64.encodeToString(hash, Base64.NO_WRAP);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }

    /**
     * Проверяет соответствие пароля хэшу
     *
     * @param password   Введенный пароль
     * @param storedHash Хэш из базы данных
     * @return true если пароль верный
     */
    public static boolean verifyPassword(String password, String storedHash) {
        String inputHash = hashPassword(password);
        return inputHash.equals(storedHash);
    }

    /**
     * Генерирует случайную соль (для будущего улучшения)
     *
     * @return Случайная соль в Base64
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        // Используем android.util.Base64
        return Base64.encodeToString(salt, Base64.NO_WRAP);
    }

    /**
     * Проверяет сложность пароля
     *
     * @param password Пароль для проверки
     * @return true если пароль соответствует требованиям
     */
    public static boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        boolean hasDigit = false;
        boolean hasLetter = false;

        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) hasDigit = true;
            if (Character.isLetter(c)) hasLetter = true;
        }

        return hasDigit && hasLetter;
    }
}


