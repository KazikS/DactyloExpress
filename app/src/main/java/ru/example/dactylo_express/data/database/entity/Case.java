package ru.example.dactylo_express.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entity класс представляющий дело в базе данных.
 * Таблица: cases
 *
 * Примечание: Foreign Key на users убран для упрощения.
 * investigator_id и created_by хранят service_id пользователя как строку.
 */
@Entity(
        tableName = "cases",
        indices = {
                @Index("investigator_id"),
                @Index("case_number"),
                @Index("status")
        }
)
public class Case {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @NonNull
    @ColumnInfo(name = "case_number")
    private String caseNumber;  // Номер дела (уникальный)

    @ColumnInfo(name = "title")
    private String title;  // Название/краткое описание дела

    @ColumnInfo(name = "description")
    private String description;  // Полное описание

    @ColumnInfo(name = "status")
    private int status;  // Статус дела

    @ColumnInfo(name = "category")
    private int category;  // Категория дела

    @ColumnInfo(name = "investigator_id")
    private String investigatorId;  // ID следователя (service_id из users)

    @ColumnInfo(name = "incident_date")
    private Long incidentDate;  // Дата происшествия

    @ColumnInfo(name = "incident_address")
    private String incidentAddress;  // Адрес происшествия

    @ColumnInfo(name = "incident_latitude")
    private Double incidentLatitude;  // Широта места происшествия

    @ColumnInfo(name = "incident_longitude")
    private Double incidentLongitude;  // Долгота места происшествия

    @ColumnInfo(name = "articles")
    private String articles;  // Статьи УК (JSON массив)

    @ColumnInfo(name = "created_at")
    private long createdAt;  // Дата создания дела

    @ColumnInfo(name = "updated_at")
    private long updatedAt;  // Дата обновления

    @ColumnInfo(name = "closed_at")
    private Long closedAt;  // Дата закрытия дела

    @ColumnInfo(name = "created_by")
    private String createdBy;  // ID сотрудника, создавшего дело

    // Константы статусов
    public static final int STATUS_OPEN = 0;           // Открыто
    public static final int STATUS_IN_PROGRESS = 1;    // В работе
    public static final int STATUS_SUSPENDED = 2;      // Приостановлено
    public static final int STATUS_CLOSED_SOLVED = 3;  // Закрыто (раскрыто)
    public static final int STATUS_CLOSED_UNSOLVED = 4; // Закрыто (не раскрыто)
    public static final int STATUS_TRANSFERRED = 5;    // Передано

    // Константы категорий
    public static final int CATEGORY_THEFT = 0;        // Кража
    public static final int CATEGORY_ROBBERY = 1;      // Грабёж
    public static final int CATEGORY_FRAUD = 2;        // Мошенничество
    public static final int CATEGORY_ASSAULT = 3;      // Нападение
    public static final int CATEGORY_MURDER = 4;       // Убийство
    public static final int CATEGORY_DRUGS = 5;        // Наркотики
    public static final int CATEGORY_VANDALISM = 6;    // Вандализм
    public static final int CATEGORY_OTHER = 99;       // Другое

    // Конструктор
    public Case(@NonNull String caseNumber) {
        this.caseNumber = caseNumber;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.status = STATUS_OPEN;
        this.category = CATEGORY_OTHER;
    }

    // Пустой конструктор для Room
    public Case() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.status = STATUS_OPEN;
        this.category = CATEGORY_OTHER;
    }

    // Получить текст статуса
    public String getStatusText() {
        switch (status) {
            case STATUS_OPEN: return "Открыто";
            case STATUS_IN_PROGRESS: return "В работе";
            case STATUS_SUSPENDED: return "Приостановлено";
            case STATUS_CLOSED_SOLVED: return "Закрыто (раскрыто)";
            case STATUS_CLOSED_UNSOLVED: return "Закрыто (не раскрыто)";
            case STATUS_TRANSFERRED: return "Передано";
            default: return "Неизвестно";
        }
    }

    // Получить текст категории
    public String getCategoryText() {
        switch (category) {
            case CATEGORY_THEFT: return "Кража";
            case CATEGORY_ROBBERY: return "Грабёж";
            case CATEGORY_FRAUD: return "Мошенничество";
            case CATEGORY_ASSAULT: return "Нападение";
            case CATEGORY_MURDER: return "Убийство";
            case CATEGORY_DRUGS: return "Наркотики";
            case CATEGORY_VANDALISM: return "Вандализм";
            default: return "Другое";
        }
    }

    // Проверка, закрыто ли дело
    public boolean isClosed() {
        return status == STATUS_CLOSED_SOLVED || status == STATUS_CLOSED_UNSOLVED;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    @NonNull
    public String getCaseNumber() { return caseNumber; }
    public void setCaseNumber(@NonNull String caseNumber) { this.caseNumber = caseNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public int getCategory() { return category; }
    public void setCategory(int category) { this.category = category; }

    public String getInvestigatorId() { return investigatorId; }
    public void setInvestigatorId(String investigatorId) { this.investigatorId = investigatorId; }

    public Long getIncidentDate() { return incidentDate; }
    public void setIncidentDate(Long incidentDate) { this.incidentDate = incidentDate; }

    public String getIncidentAddress() { return incidentAddress; }
    public void setIncidentAddress(String incidentAddress) { this.incidentAddress = incidentAddress; }

    public Double getIncidentLatitude() { return incidentLatitude; }
    public void setIncidentLatitude(Double incidentLatitude) { this.incidentLatitude = incidentLatitude; }

    public Double getIncidentLongitude() { return incidentLongitude; }
    public void setIncidentLongitude(Double incidentLongitude) { this.incidentLongitude = incidentLongitude; }

    public String getArticles() { return articles; }
    public void setArticles(String articles) { this.articles = articles; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public Long getClosedAt() { return closedAt; }
    public void setClosedAt(Long closedAt) { this.closedAt = closedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}