package ru.example.dactylo_express.ui.photo;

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

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.MediaFile;

/**
 * Адаптер для отображения списка фотографий.
 */
public class PhotoAdapter extends ListAdapter<MediaFile, PhotoAdapter.PhotoViewHolder> {

    private final OnPhotoClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public PhotoAdapter(OnPhotoClickListener listener) {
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
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_photo, parent, false);
        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        MediaFile photo = getItem(position);
        holder.bind(photo);
    }

    class PhotoViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivPhoto;
        private final TextView tvDescription;
        private final TextView tvDate;
        private final ImageButton btnDelete;

        PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.iv_photo);
            tvDescription = itemView.findViewById(R.id.tv_photo_description);
            tvDate = itemView.findViewById(R.id.tv_photo_date);
            btnDelete = itemView.findViewById(R.id.btn_delete_photo);
        }

        void bind(MediaFile photo) {
            // Загружаем изображение через Glide
            if (photo.getFilePath() != null) {
                Glide.with(itemView.getContext())
                        .load(new File(photo.getFilePath()))
                        .centerCrop()
                        .transition(DrawableTransitionOptions.withCrossFade())
                        .placeholder(R.drawable.ic_camera)
                        .error(R.drawable.ic_camera)
                        .into(ivPhoto);
            } else {
                ivPhoto.setImageResource(R.drawable.ic_camera);
            }

            // Описание
            if (photo.getDescription() != null && !photo.getDescription().isEmpty()) {
                tvDescription.setText(photo.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setText("Без описания");
                tvDescription.setVisibility(View.VISIBLE);
            }

            // Дата
            tvDate.setText(dateFormat.format(new Date(photo.getCreatedAt())));

            // Клик на фото
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPhotoClick(photo);
                }
            });

            // Долгий клик
            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onPhotoLongClick(photo);
                    return true;
                }
                return false;
            });

            // Кнопка удаления
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPhotoDelete(photo);
                }
            });
        }
    }

    public interface OnPhotoClickListener {
        void onPhotoClick(MediaFile photo);
        void onPhotoLongClick(MediaFile photo);
        void onPhotoDelete(MediaFile photo);
    }
}