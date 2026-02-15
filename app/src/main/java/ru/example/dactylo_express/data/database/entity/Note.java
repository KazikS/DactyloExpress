package ru.example.dactylo_express.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entity класс представляющий заметку к делу.
 * Таблица: notes
 */
@Entity(
        tableName = "notes",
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
public class Note {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "case_id")
    private long caseId;

    @NonNull
    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "content")
    private String content;

    @ColumnInfo(name = "priority")
    private int priority;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @ColumnInfo(name = "updated_at")
    private long updatedAt;

    @ColumnInfo(name = "created_by")
    private String createdBy;

    public static final int PRIORITY_LOW = 0;
    public static final int PRIORITY_NORMAL = 1;
    public static final int PRIORITY_HIGH = 2;
    public static final int PRIORITY_URGENT = 3;

    public Note(@NonNull String title, long caseId) {
        this.title = title;
        this.caseId = caseId;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.priority = PRIORITY_NORMAL;
    }

    public Note() {
        this.title = "";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.priority = PRIORITY_NORMAL;
    }

    public String getPriorityText() {
        switch (priority) {
            case PRIORITY_LOW:
                return "Низкий";
            case PRIORITY_NORMAL:
                return "Обычный";
            case PRIORITY_HIGH:
                return "Высокий";
            case PRIORITY_URGENT:
                return "Срочный";
            default:
                return "Обычный";
        }
    }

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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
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
}