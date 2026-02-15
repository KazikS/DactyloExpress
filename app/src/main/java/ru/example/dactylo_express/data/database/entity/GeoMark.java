package ru.example.dactylo_express.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entity класс представляющий геометку к делу.
 * Таблица: geomarks
 */
@Entity(
        tableName = "geomarks",
        foreignKeys = {
                @ForeignKey(
                        entity = Case.class,
                        parentColumns = "id",
                        childColumns = "case_id",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("case_id"),
                @Index("created_at")
        }
)
public class GeoMark {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "case_id")
    private long caseId;  // FK -> cases.id

    @NonNull
    @ColumnInfo(name = "title")
    private String title;  // Название геометки

    @ColumnInfo(name = "description")
    private String description;  // Описание

    @ColumnInfo(name = "latitude")
    private double latitude;  // Широта

    @ColumnInfo(name = "longitude")
    private double longitude;  // Долгота

    @ColumnInfo(name = "address")
    private String address;  // Адрес (текстовый)

    @ColumnInfo(name = "mark_type")
    private int markType;  // Тип метки

    @ColumnInfo(name = "created_at")
    private long createdAt;  // Дата создания

    @ColumnInfo(name = "created_by")
    private String createdBy;  // ID сотрудника

    @ColumnInfo(name = "accuracy")
    private float accuracy;  // Точность GPS в метрах

    @ColumnInfo(name = "altitude")
    private double altitude;  // Высота над уровнем моря

    // Константы типов меток
    public static final int TYPE_CRIME_SCENE = 0;      // Место преступления
    public static final int TYPE_EVIDENCE_FOUND = 1;   // Место обнаружения улик
    public static final int TYPE_WITNESS_LOCATION = 2; // Местоположение свидетеля
    public static final int TYPE_SUSPECT_SEEN = 3;     // Место, где видели подозреваемого
    public static final int TYPE_CAMERA = 4;           // Камера наблюдения
    public static final int TYPE_OTHER = 99;           // Другое

    // Конструктор
    public GeoMark(@NonNull String title, long caseId, double latitude, double longitude) {
        this.title = title;
        this.caseId = caseId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.createdAt = System.currentTimeMillis();
        this.markType = TYPE_OTHER;
    }

    // Пустой конструктор для Room
    public GeoMark() {
        this.title = "";
        this.createdAt = System.currentTimeMillis();
        this.markType = TYPE_OTHER;
    }

    // Получить текст типа метки
    public String getMarkTypeText() {
        switch (markType) {
            case TYPE_CRIME_SCENE:
                return "Место преступления";
            case TYPE_EVIDENCE_FOUND:
                return "Место обнаружения улик";
            case TYPE_WITNESS_LOCATION:
                return "Местоположение свидетеля";
            case TYPE_SUSPECT_SEEN:
                return "Подозреваемый замечен";
            case TYPE_CAMERA:
                return "Камера наблюдения";
            default:
                return "Другое";
        }
    }

    // Получить координаты как строку
    public String getCoordinatesString() {
        return String.format("%.6f, %.6f", latitude, longitude);
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCaseId() {
        return caseId;
    }

    public void setCaseId(long caseId) {
        this.caseId = caseId;
    }

    @NonNull
    public String getTitle() {
        return title;
    }

    public void setTitle(@NonNull String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getLatitude() {
        return latitude;
    }

    public float getAccuracy() { return accuracy; }
    public void setAccuracy(float accuracy) { this.accuracy = accuracy; }

    public double getAltitude() { return altitude; }
    public void setAltitude(double altitude) { this.altitude = altitude; }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getMarkType() {
        return markType;
    }

    public void setMarkType(int markType) {
        this.markType = markType;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}