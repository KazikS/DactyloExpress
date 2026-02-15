package ru.example.dactylo_express.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entity класс для хранения информации о медиафайлах (фото и видео).
 * ВАЖНО: Сами файлы хранятся в файловой системе, а в БД только метаданные и путь!
 * Это правильный подход, потому что:
 * 1. SQLite не оптимизирован для хранения больших BLOB
 * 2. Файлы легче бэкапить, синхронизировать, кэшировать
 * 3. Можно использовать стандартные инструменты Android для работы с медиа
 * Структура хранения файлов:
 * /data/data/com.example.dactyloexpress/files/
 * └── cases/
 * └── {case_id}/
 * ├── photos/
 * │   └── {media_id}.jpg
 * └── videos/
 * └── {media_id}.mp4
 * <p>
 * Таблица: media_files
 */
@Entity(
        tableName = "media_files",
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
                @Index("media_type"),
                @Index("created_at")
        }
)
public class MediaFile {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "case_id")
    private long caseId;

    @NonNull
    @ColumnInfo(name = "file_path")
    private String filePath;

    @ColumnInfo(name = "file_name")
    private String fileName;

    @ColumnInfo(name = "media_type")
    private int mediaType;

    @ColumnInfo(name = "title")
    private String title;

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "file_size")
    private long fileSize;

    @ColumnInfo(name = "mime_type")
    private String mimeType;

    @ColumnInfo(name = "width")
    private int width;

    @ColumnInfo(name = "height")
    private int height;

    @ColumnInfo(name = "duration")
    private Long duration;

    @ColumnInfo(name = "thumbnail_path")
    private String thumbnailPath;

    @ColumnInfo(name = "latitude")
    private Double latitude;

    @ColumnInfo(name = "longitude")
    private Double longitude;

    @ColumnInfo(name = "location_address")
    private String locationAddress;

    @ColumnInfo(name = "taken_at")
    private Long takenAt;

    @ColumnInfo(name = "created_at")
    private long createdAt;
    @ColumnInfo(name = "created_by")
    private String createdBy;

    @ColumnInfo(name = "is_evidence")
    private boolean isEvidence;

    @ColumnInfo(name = "evidence_number")
    private String evidenceNumber;


    public static final int TYPE_PHOTO = 0;
    public static final int TYPE_VIDEO = 1;
    public static final int TYPE_AUDIO = 2;  // На будущее
    public static final int TYPE_DOCUMENT = 3;  // На будущее

    public MediaFile(@NonNull String filePath, int mediaType, long caseId) {
        this.filePath = filePath;
        this.mediaType = mediaType;
        this.caseId = caseId;
        this.createdAt = System.currentTimeMillis();
        this.isEvidence = false;
    }

    public MediaFile() {
        this.filePath = "";
        this.createdAt = System.currentTimeMillis();
        this.isEvidence = false;
    }


    public boolean isPhoto() {
        return mediaType == TYPE_PHOTO;
    }

    public boolean isVideo() {
        return mediaType == TYPE_VIDEO;
    }

    public String getMediaTypeText() {
        switch (mediaType) {
            case TYPE_PHOTO:
                return "Фотография";
            case TYPE_VIDEO:
                return "Видеозапись";
            case TYPE_AUDIO:
                return "Аудиозапись";
            case TYPE_DOCUMENT:
                return "Документ";
            default:
                return "Неизвестно";
        }
    }


    public String getFileSizeFormatted() {
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024)
            return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.1f GB", fileSize / (1024.0 * 1024 * 1024));
    }


    public String getDurationFormatted() {
        if (duration == null) return "";
        long seconds = duration / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        if (minutes >= 60) {
            long hours = minutes / 60;
            minutes = minutes % 60;
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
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
    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(@NonNull String filePath) {
        this.filePath = filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public int getMediaType() {
        return mediaType;
    }

    public void setMediaType(int mediaType) {
        this.mediaType = mediaType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public Long getDuration() {
        return duration;
    }

    public void setDuration(Long duration) {
        this.duration = duration;
    }

    public String getThumbnailPath() {
        return thumbnailPath;
    }

    public void setThumbnailPath(String thumbnailPath) {
        this.thumbnailPath = thumbnailPath;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getLocationAddress() {
        return locationAddress;
    }

    public void setLocationAddress(String locationAddress) {
        this.locationAddress = locationAddress;
    }

    public Long getTakenAt() {
        return takenAt;
    }

    public void setTakenAt(Long takenAt) {
        this.takenAt = takenAt;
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

    public boolean isEvidence() {
        return isEvidence;
    }

    public void setEvidence(boolean evidence) {
        isEvidence = evidence;
    }

    public String getEvidenceNumber() {
        return evidenceNumber;
    }

    public void setEvidenceNumber(String evidenceNumber) {
        this.evidenceNumber = evidenceNumber;
    }
}