package ru.example.dactylo_express.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import ru.example.dactylo_express.data.database.dao.CaseCitizenDao;
import ru.example.dactylo_express.data.database.dao.CaseDao;
import ru.example.dactylo_express.data.database.dao.CitizenDao;
import ru.example.dactylo_express.data.database.dao.GeoMarkDao;
import ru.example.dactylo_express.data.database.dao.MediaFileDao;
import ru.example.dactylo_express.data.database.dao.NoteDao;
import ru.example.dactylo_express.data.database.dao.UserDao;
import ru.example.dactylo_express.data.database.entity.Case;
import ru.example.dactylo_express.data.database.entity.CaseCitizen;
import ru.example.dactylo_express.data.database.entity.Citizen;
import ru.example.dactylo_express.data.database.entity.GeoMark;
import ru.example.dactylo_express.data.database.entity.MediaFile;
import ru.example.dactylo_express.data.database.entity.Note;
import ru.example.dactylo_express.data.database.entity.User;
import ru.example.dactylo_express.util.PasswordUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Главный класс базы данных Room.
 * Singleton паттерн для единственного экземпляра базы.
 */
@Database(
        entities = {User.class, Case.class, CaseCitizen.class, Citizen.class, GeoMark.class, MediaFile.class, Note.class},
        version = 4,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    // Абстрактный метод для получения DAO
    public abstract UserDao userDao();

    public abstract CaseDao caseDao();

    public abstract CaseCitizenDao caseCitizenDao();

    public abstract CitizenDao citizenDao();

    public abstract GeoMarkDao geoMarkDao();

    public abstract MediaFileDao mediaFileDao();

    public abstract NoteDao noteDao();

    // Singleton instance
    private static volatile AppDatabase INSTANCE;

    // Executor для фоновых операций с базой данных
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    /**
     * Получить экземпляр базы данных (Singleton)
     */
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "dactylo_express_db_v2"
                            )
                            .addCallback(sRoomDatabaseCallback)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Callback для инициализации базы данных при первом создании.
     * Здесь можно добавить тестовых пользователей.
     */
    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);

            databaseWriteExecutor.execute(() -> {
                UserDao dao = INSTANCE.userDao();

                // === ТЕСТОВЫЕ ПОЛЬЗОВАТЕЛИ ===
                // ID: 12345, Пароль: password123
                User testUser = new User(
                        "12345",
                        PasswordUtils.hashPassword("password123")
                );
                testUser.setFullName("Иванов Иван Иванович");
                testUser.setPosition("Старший оперуполномоченный");
                testUser.setDepartment("УВД по ЦАО");
                testUser.setBiometricEnabled(true);

                dao.insert(testUser);

                // Второй тестовый пользователь
                User testUser2 = new User(
                        "admin",
                        PasswordUtils.hashPassword("admin")
                );
                testUser2.setFullName("Петров Петр Петрович");
                testUser2.setPosition("Администратор системы");
                testUser2.setDepartment("ИТ отдел");
                testUser2.setBiometricEnabled(false);

                dao.insert(testUser2);

                // === ТЕСТОВЫЕ ДЕЛА ===
                CaseDao caseDao = INSTANCE.caseDao();

                Case testCase1 = new Case("2025-00123");
                testCase1.setTitle("Кража мобильного телефона");
                testCase1.setDescription("Заявитель сообщил о краже смартфона из рюкзака в торговом центре. \" +\n" +
                        "        \"Подозреваемый попал на камеры наблюдения. Требуется анализ видеозаписей.");
                testCase1.setCategory(Case.CATEGORY_THEFT);
                testCase1.setStatus(Case.STATUS_IN_PROGRESS);
                testCase1.setIncidentDate(System.currentTimeMillis() - 1000L * 60 * 60 * 24 * 2);
                testCase1.setIncidentAddress("г. Москва, ТЦ 'Европейский', пл. Киевского вокзала, 2");
                testCase1.setIncidentLatitude(55.744972);
                testCase1.setIncidentLongitude(37.565328);
                testCase1.setArticles("[\"158 УК РФ\"]"); // JSON
                testCase1.setCreatedBy("12345"); // следователь
                testCase1.setInvestigatorId("12345");

                caseDao.insert(testCase1);

                Case testCase2 = new Case("2025-00456");
                testCase2.setTitle("Повреждение автомобиля на парковке");
                testCase2.setDescription("Неизвестный умышленно поцарапал автомобиль на парковке возле жилого дома. " +
                        "Имеются фото повреждений и свидетельские показания.");
                testCase2.setCategory(Case.CATEGORY_VANDALISM); // Вандализм
                testCase2.setStatus(Case.STATUS_OPEN);
                testCase2.setIncidentDate(System.currentTimeMillis() - 1000L * 60 * 60 * 24 * 7); // 7 дней назад
                testCase2.setIncidentAddress("г. Москва, ул. Пушкина, д. 15");
                testCase2.setIncidentLatitude(55.755350);
                testCase2.setIncidentLongitude(37.620120);
                testCase2.setArticles("[\"167 УК РФ\"]"); // JSON
                testCase2.setCreatedBy("admin");
                testCase2.setInvestigatorId("admin");

                caseDao.insert(testCase2);

                // === ТЕСТОВЫЕ ЗАМЕТКИ ===
                NoteDao noteDao = INSTANCE.noteDao();

                Note testNote1 = new Note("testNote1", 1);
                testNote1.setContent("Изучены записи камеры наблюдения. Подозреваемый зафиксирован на выходе из ТЦ.");
                testNote1.setPriority(Note.PRIORITY_HIGH);
                testNote1.setCreatedBy("12345"); // следователь

                noteDao.insert(testNote1);

                Note testNote2 = new Note("testNote2", 1);
                testNote2.setContent("Получено заявление потерпевшего. Описана модель телефона и примерное время происшествия.");
                testNote2.setPriority(Note.PRIORITY_NORMAL);
                testNote2.setCreatedBy("12345");

                noteDao.insert(testNote2);

                Note testNote3 = new Note("testNote3", 2);
                testNote3.setContent("Осмотрены следы на автомобиле. Имеются несколько глубоких царапин.");
                testNote3.setPriority(Note.PRIORITY_HIGH);
                testNote3.setCreatedBy("admin");

                noteDao.insert(testNote3);

                Note testNote4 = new Note("testNote4", 2);
                testNote4.setContent("Опрос соседей. Один из свидетелей сообщил о подозрительном человеке возле автомобиля.");
                testNote4.setPriority(Note.PRIORITY_NORMAL);
                testNote4.setCreatedBy("admin");

                noteDao.insert(testNote4);

                CitizenDao citizenDao = INSTANCE.citizenDao();

                Citizen testCitizen1 = new Citizen();
                testCitizen1.setLastName("Сидоров");
                testCitizen1.setFirstName("Алексей");
                testCitizen1.setMiddleName("Михайлович");
                testCitizen1.setNickname("Сидор");
                testCitizen1.setBirthDate(571996800000L); // 1988-04-12 в миллисекундах
                testCitizen1.setBirthPlace("Москва");
                testCitizen1.setPassportSeries("4501");
                testCitizen1.setPassportNumber("123456");
                testCitizen1.setInn("770123456789");
                testCitizen1.setSnils("112-233-445 95");
                testCitizen1.setRegistrationAddress("г. Москва, ул. Ленина, д. 5");
                testCitizen1.setActualAddress("г. Москва, ул. Ленина, д. 5");
                testCitizen1.setPhone("+7 999 111-22-33");
                testCitizen1.setEmail("sidorov@example.com");
                testCitizen1.setCriminalRecords("[]");
                testCitizen1.setAdministrativeOffenses("[]");
                testCitizen1.setCriminalOffenses("[]");
                testCitizen1.setCriminalConnections("[]");
                testCitizen1.setWantedStatus(Citizen.WANTED_NONE);
                testCitizen1.setCreatedBy("12345");
                testCitizen1.setNotes("Был замечен на камерах в районе происшествия.");

                long citizenId1 = citizenDao.insert(testCitizen1);

                Citizen testCitizen2 = new Citizen();
                testCitizen2.setLastName("Кузнецова");
                testCitizen2.setFirstName("Марина");
                testCitizen2.setMiddleName("Олеговна");
                testCitizen2.setNickname(null);
                testCitizen2.setBirthDate(688262400000L); // 1992-11-02
                testCitizen2.setBirthPlace("Санкт-Петербург");
                testCitizen2.setPassportSeries("4501");
                testCitizen2.setPassportNumber("654321");
                testCitizen2.setInn("780987654321");
                testCitizen2.setSnils("221-334-556 22");
                testCitizen2.setRegistrationAddress("г. СПб, ул. Гагарина, д. 12");
                testCitizen2.setActualAddress("г. СПб, ул. Гагарина, д. 12");
                testCitizen2.setPhone("+7 999 555-66-77");
                testCitizen2.setEmail("kuz@example.com");
                testCitizen2.setCriminalRecords("[]");
                testCitizen2.setAdministrativeOffenses("[]");
                testCitizen2.setCriminalOffenses("[]");
                testCitizen2.setCriminalConnections("[]");
                testCitizen2.setWantedStatus(Citizen.WANTED_NONE);
                testCitizen2.setCreatedBy("12345");
                testCitizen2.setNotes("Свидетель по делу.");

                long citizenId2 = citizenDao.insert(testCitizen2);

                CaseCitizenDao ccDao = INSTANCE.caseCitizenDao();

                CaseCitizen link1 = new CaseCitizen(1, citizenId1, CaseCitizen.ROLE_SUSPECT);
                link1.setAddedBy("12345");
                ccDao.insert(link1);

                CaseCitizen link2 = new CaseCitizen(1, citizenId2, CaseCitizen.ROLE_WITNESS);
                link2.setAddedBy("12345");
                ccDao.insert(link2);


            });
        }
    };
}
