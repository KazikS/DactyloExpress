package ru.example.dactylo_express.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entity класс представляющий гражданина (фигуранта дела) в базе данных.
 * Это НЕ сотрудники - это подозреваемые, свидетели, потерпевшие и т.д.
 * Таблица: citizens
 */
@Entity(tableName = "citizens")
public class Citizen {

    @PrimaryKey(autoGenerate = true)
    private long id;

    // Основные данные
    @ColumnInfo(name = "last_name")
    private String lastName;  // Фамилия

    @ColumnInfo(name = "first_name")
    private String firstName;  // Имя

    @ColumnInfo(name = "middle_name")
    private String middleName;  // Отчество

    @ColumnInfo(name = "nickname")
    private String nickname;  // Кличка

    @ColumnInfo(name = "birth_date")
    private Long birthDate;  // Дата рождения

    @ColumnInfo(name = "birth_place")
    private String birthPlace;  // Место рождения

    // Документы
    @ColumnInfo(name = "passport_series")
    private String passportSeries;  // Серия паспорта

    @ColumnInfo(name = "passport_number")
    private String passportNumber;  // Номер паспорта

    @ColumnInfo(name = "inn")
    private String inn;  // ИНН

    @ColumnInfo(name = "snils")
    private String snils;  // СНИЛС

    // Адреса
    @ColumnInfo(name = "registration_address")
    private String registrationAddress;  // Адрес прописки

    @ColumnInfo(name = "actual_address")
    private String actualAddress;  // Адрес фактического проживания

    // Контакты
    @ColumnInfo(name = "phone")
    private String phone;  // Телефон

    @ColumnInfo(name = "email")
    private String email;  // Email

    // Криминальная история (хранится как JSON или текст)
    @ColumnInfo(name = "criminal_records")
    private String criminalRecords;  // Судимости (JSON массив)

    @ColumnInfo(name = "administrative_offenses")
    private String administrativeOffenses;  // Административные нарушения (JSON массив)

    @ColumnInfo(name = "criminal_offenses")
    private String criminalOffenses;  // Уголовные нарушения (JSON массив)

    @ColumnInfo(name = "criminal_connections")
    private String criminalConnections;  // Связи с судимыми лицами (JSON массив ID)

    // Статус розыска
    @ColumnInfo(name = "wanted_status")
    private int wantedStatus;  // 0 - нет, 1 - местный, 2 - федеральный, 3 - международный

    @ColumnInfo(name = "wanted_article")
    private String wantedArticle;  // Статья розыска

    @ColumnInfo(name = "wanted_since")
    private Long wantedSince;  // Дата объявления в розыск

    // Фото
    @ColumnInfo(name = "photo_path")
    private String photoPath;  // Путь к основному фото

    // Метаданные
    @ColumnInfo(name = "created_at")
    private long createdAt;  // Дата добавления в систему

    @ColumnInfo(name = "updated_at")
    private long updatedAt;  // Дата обновления

    @ColumnInfo(name = "created_by")
    private String createdBy;  // ID сотрудника, добавившего запись

    @ColumnInfo(name = "notes")
    private String notes;  // Дополнительные заметки

    // Константы статуса розыска
    public static final int WANTED_NONE = 0;
    public static final int WANTED_LOCAL = 1;
    public static final int WANTED_FEDERAL = 2;
    public static final int WANTED_INTERNATIONAL = 3;

    // Конструктор
    public Citizen() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.wantedStatus = WANTED_NONE;
    }

    // Удобный конструктор
    public Citizen(String lastName, String firstName, String middleName) {
        this();
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
    }

    // Геттер для полного ФИО
    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        if (lastName != null) sb.append(lastName);
        if (firstName != null) sb.append(" ").append(firstName);
        if (middleName != null) sb.append(" ").append(middleName);
        return sb.toString().trim();
    }

    // Геттер для краткого ФИО (Фамилия И.О.)
    public String getShortName() {
        StringBuilder sb = new StringBuilder();
        if (lastName != null) sb.append(lastName);
        if (firstName != null && !firstName.isEmpty()) {
            sb.append(" ").append(firstName.charAt(0)).append(".");
        }
        if (middleName != null && !middleName.isEmpty()) {
            sb.append(middleName.charAt(0)).append(".");
        }
        return sb.toString().trim();
    }

    // Геттер для статуса розыска как строки
    public String getWantedStatusText() {
        switch (wantedStatus) {
            case WANTED_LOCAL:
                return "Местный розыск";
            case WANTED_FEDERAL:
                return "Федеральный розыск";
            case WANTED_INTERNATIONAL:
                return "Международный розыск";
            default:
                return "Не в розыске";
        }
    }

    // Проверка, в розыске ли гражданин
    public boolean isWanted() {
        return wantedStatus != WANTED_NONE;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Long getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Long birthDate) {
        this.birthDate = birthDate;
    }

    public String getBirthPlace() {
        return birthPlace;
    }

    public void setBirthPlace(String birthPlace) {
        this.birthPlace = birthPlace;
    }

    public String getPassportSeries() {
        return passportSeries;
    }

    public void setPassportSeries(String passportSeries) {
        this.passportSeries = passportSeries;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    public String getInn() {
        return inn;
    }

    public void setInn(String inn) {
        this.inn = inn;
    }

    public String getSnils() {
        return snils;
    }

    public void setSnils(String snils) {
        this.snils = snils;
    }

    public String getRegistrationAddress() {
        return registrationAddress;
    }

    public void setRegistrationAddress(String registrationAddress) {
        this.registrationAddress = registrationAddress;
    }

    public String getActualAddress() {
        return actualAddress;
    }

    public void setActualAddress(String actualAddress) {
        this.actualAddress = actualAddress;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCriminalRecords() {
        return criminalRecords;
    }

    public void setCriminalRecords(String criminalRecords) {
        this.criminalRecords = criminalRecords;
    }

    public String getAdministrativeOffenses() {
        return administrativeOffenses;
    }

    public void setAdministrativeOffenses(String administrativeOffenses) {
        this.administrativeOffenses = administrativeOffenses;
    }

    public String getCriminalOffenses() {
        return criminalOffenses;
    }

    public void setCriminalOffenses(String criminalOffenses) {
        this.criminalOffenses = criminalOffenses;
    }

    public String getCriminalConnections() {
        return criminalConnections;
    }

    public void setCriminalConnections(String criminalConnections) {
        this.criminalConnections = criminalConnections;
    }

    public int getWantedStatus() {
        return wantedStatus;
    }

    public void setWantedStatus(int wantedStatus) {
        this.wantedStatus = wantedStatus;
    }

    public String getWantedArticle() {
        return wantedArticle;
    }

    public void setWantedArticle(String wantedArticle) {
        this.wantedArticle = wantedArticle;
    }

    public Long getWantedSince() {
        return wantedSince;
    }

    public void setWantedSince(Long wantedSince) {
        this.wantedSince = wantedSince;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}