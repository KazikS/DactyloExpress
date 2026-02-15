package ru.example.dactylo_express;

import android.app.Application;

import ru.example.dactylo_express.data.database.AppDatabase;

/**
 * Application класс для инициализации глобальных компонентов.
 */
public class DactyloExpressApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Инициализируем базу данных при старте приложения
        // Это создаст базу и добавит тестовых пользователей
        AppDatabase.getDatabase(this);
    }
}