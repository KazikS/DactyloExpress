package ru.example.dactylo_express.data.database.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * Связующая таблица между делами и гражданами (Many-to-Many).
 * Один гражданин может быть фигурантом нескольких дел.
 * В одном деле может быть несколько фигурантов.
 * Таблица: case_citizens
 */
@Entity(
        tableName = "case_citizens",
        primaryKeys = {"case_id", "citizen_id"},
        foreignKeys = {
                @ForeignKey(
                        entity = Case.class,
                        parentColumns = "id",
                        childColumns = "case_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Citizen.class,
                        parentColumns = "id",
                        childColumns = "citizen_id",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("case_id"),
                @Index("citizen_id")
        }
)
public class CaseCitizen {

    @ColumnInfo(name = "case_id")
    private long caseId;  // FK -> cases.id

    @ColumnInfo(name = "citizen_id")
    private long citizenId;  // FK -> citizens.id

    @ColumnInfo(name = "role")
    private int role;  // Роль в деле

    @ColumnInfo(name = "added_at")
    private long addedAt;  // Дата добавления в дело

    @ColumnInfo(name = "added_by")
    private String addedBy;  // Кто добавил (service_id сотрудника)

    @ColumnInfo(name = "notes")
    private String notes;  // Примечания по данному фигуранту в контексте дела

    // Константы ролей
    public static final int ROLE_SUSPECT = 0;      // Подозреваемый
    public static final int ROLE_ACCUSED = 1;       // Обвиняемый
    public static final int ROLE_WITNESS = 2;       // Свидетель
    public static final int ROLE_VICTIM = 3;        // Потерпевший
    public static final int ROLE_ACCOMPLICE = 4;    // Соучастник
    public static final int ROLE_PERSON_OF_INTEREST = 5; // Лицо, представляющее интерес

    // Конструктор
    public CaseCitizen(long caseId, long citizenId, int role) {
        this.caseId = caseId;
        this.citizenId = citizenId;
        this.role = role;
        this.addedAt = System.currentTimeMillis();
    }

    // Пустой конструктор для Room
    public CaseCitizen() {
        this.addedAt = System.currentTimeMillis();
    }

    // Получить текст роли
    public String getRoleText() {
        switch (role) {
            case ROLE_SUSPECT: return "Подозреваемый";
            case ROLE_ACCUSED: return "Обвиняемый";
            case ROLE_WITNESS: return "Свидетель";
            case ROLE_VICTIM: return "Потерпевший";
            case ROLE_ACCOMPLICE: return "Соучастник";
            case ROLE_PERSON_OF_INTEREST: return "Лицо, представляющее интерес";
            default: return "Неизвестно";
        }
    }

    // Getters and Setters
    public long getCaseId() { return caseId; }
    public void setCaseId(long caseId) { this.caseId = caseId; }

    public long getCitizenId() { return citizenId; }
    public void setCitizenId(long citizenId) { this.citizenId = citizenId; }

    public int getRole() { return role; }
    public void setRole(int role) { this.role = role; }

    public long getAddedAt() { return addedAt; }
    public void setAddedAt(long addedAt) { this.addedAt = addedAt; }

    public String getAddedBy() { return addedBy; }
    public void setAddedBy(String addedBy) { this.addedBy = addedBy; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}