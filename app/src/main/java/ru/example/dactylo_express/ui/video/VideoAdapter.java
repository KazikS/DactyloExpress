package ru.example.dactylo_express.ui.video;

import android.graphics.Bitmap;
import android.media.ThumbnailUtils;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Size;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executors;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.MediaFile;

/**
 * Адаптер для отображения списка видео.
 */
public class VideoAdapter extends ListAdapter<MediaFile, VideoAdapter.VideoViewHolder> {

    private final OnVideoClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public VideoAdapter(OnVideoClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<MediaFile> DIFF_CALLBACK = new DiffUtil.ItemCallback<MediaFile>() {
        @Override
        public boolean areItemsTheSame(@NonNull MediaFile oldItem, @NonNull MediaFile newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull MediaFile oldItem, @NonNull MediaFile newItem) {
            boolean pathEqual = (oldItem.getFilePath() == null && newItem.getFilePath() == null) ||
                    (oldItem.getFilePath() != null && oldItem.getFilePath().equals(newItem.getFilePath()));
            return pathEqual && oldItem.getCreatedAt() == newItem.getCreatedAt();
        }
    };

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        MediaFile video = getItem(position);
        holder.bind(video);
    }

    class VideoViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivThumbnail;
        private final ImageView ivPlayIcon;
        private final TextView tvDescription;
        private final TextView tvDate;
        private final TextView tvDuration;
        private final ImageButton btnDelete;

        VideoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.iv_video_thumbnail);
            ivPlayIcon = itemView.findViewById(R.id.iv_play_icon);
            tvDescription = itemView.findViewById(R.id.tv_video_description);
            tvDate = itemView.findViewById(R.id.tv_video_date);
            tvDuration = itemView.findViewById(R.id.tv_video_duration);
            btnDelete = itemView.findViewById(R.id.btn_delete_video);
        }

        void bind(MediaFile video) {
            // Загружаем превью видео
            loadVideoThumbnail(video.getFilePath());

            // Описание
            if (video.getDescription() != null && !video.getDescription().isEmpty()) {
                tvDescription.setText(video.getDescription());
            } else {
                tvDescription.setText("Без описания");
            }

            // Дата
            tvDate.setText(dateFormat.format(new Date(video.getCreatedAt())));

            // Размер файла
            if (video.getFileSize() > 0) {
                tvDuration.setText(formatFileSize(video.getFileSize()));
                tvDuration.setVisibility(View.VISIBLE);
            } else {
                tvDuration.setVisibility(View.GONE);
            }

            // Клик на видео
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onVideoClick(video);
                }
            });

            // Долгий клик
            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onVideoLongClick(video);
                    return true;
                }
                return false;
            });

            // Кнопка удаления
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onVideoDelete(video);
                }
            });
        }

        private void loadVideoThumbnail(String videoPath) {
            if (videoPath == null) {
                ivThumbnail.setImageResource(R.drawable.ic_video);
                return;
            }

            // Загружаем превью в фоновом потоке
            Executors.newSingleThreadExecutor().execute(() -> {
                Bitmap thumbnail = null;
                try {
                    File file = new File(videoPath);
                    if (file.exists()) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            thumbnail = ThumbnailUtils.createVideoThumbnail(
                                    file,
                                    new Size(320, 180),
                                    null
                            );
                        } else {
                            thumbnail = ThumbnailUtils.createVideoThumbnail(
                                    videoPath,
                                    MediaStore.Images.Thumbnails.MINI_KIND
                            );
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                Bitmap finalThumbnail = thumbnail;
                itemView.post(() -> {
                    if (finalThumbnail != null) {
                        ivThumbnail.setImageBitmap(finalThumbnail);
                    } else {
                        ivThumbnail.setImageResource(R.drawable.ic_video);
                    }
                });
            });
        }

        private String formatFileSize(long bytes) {
            if (bytes < 1024) {
                return bytes + " Б";
            } else if (bytes < 1024 * 1024) {
                return String.format(Locale.getDefault(), "%.1f КБ", bytes / 1024.0);
            } else {
                return String.format(Locale.getDefault(), "%.1f МБ", bytes / (1024.0 * 1024));
            }
        }
    }

    public interface OnVideoClickListener {
        void onVideoClick(MediaFile video);
        void onVideoLongClick(MediaFile video);
        void onVideoDelete(MediaFile video);
    }
}