package ru.example.dactylo_express.ui.geo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.GeoMark;

/**
 * Адаптер для отображения списка геометок.
 */
public class GeoAdapter extends ListAdapter<GeoMark, GeoAdapter.GeoViewHolder> {

    private final OnGeoClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public GeoAdapter(OnGeoClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<GeoMark> DIFF_CALLBACK = new DiffUtil.ItemCallback<GeoMark>() {
        @Override
        public boolean areItemsTheSame(@NonNull GeoMark oldItem, @NonNull GeoMark newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull GeoMark oldItem, @NonNull GeoMark newItem) {
            return oldItem.getLatitude() == newItem.getLatitude()
                    && oldItem.getLongitude() == newItem.getLongitude()
                    && oldItem.getCreatedAt() == newItem.getCreatedAt();
        }
    };

    @NonNull
    @Override
    public GeoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_geo, parent, false);
        return new GeoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GeoViewHolder holder, int position) {
        GeoMark geoMark = getItem(position);
        holder.bind(geoMark);
    }

    class GeoViewHolder extends RecyclerView.ViewHolder {

        private final View colorIndicator;
        private final TextView tvTitle;
        private final TextView tvCoordinates;
        private final TextView tvAccuracy;
        private final TextView tvDate;
        private final TextView tvDescription;
        private final ImageButton btnDelete;

        GeoViewHolder(@NonNull View itemView) {
            super(itemView);
            colorIndicator = itemView.findViewById(R.id.view_color_indicator);
            tvTitle = itemView.findViewById(R.id.tv_geo_title);
            tvCoordinates = itemView.findViewById(R.id.tv_geo_coordinates);
            tvAccuracy = itemView.findViewById(R.id.tv_geo_accuracy);
            tvDate = itemView.findViewById(R.id.tv_geo_date);
            tvDescription = itemView.findViewById(R.id.tv_geo_description);
            btnDelete = itemView.findViewById(R.id.btn_delete_geo);
        }

        void bind(GeoMark geoMark) {
            // Заголовок
            tvTitle.setText(geoMark.getTitle());

            // Координаты
            String coords = String.format(Locale.US, "%.6f, %.6f",
                    geoMark.getLatitude(), geoMark.getLongitude());
            tvCoordinates.setText(coords);

            // Точность
            if (geoMark.getAccuracy() > 0) {
                tvAccuracy.setText(String.format(Locale.US, "±%.0f м", geoMark.getAccuracy()));
                tvAccuracy.setVisibility(View.VISIBLE);
            } else {
                tvAccuracy.setVisibility(View.GONE);
            }

            // Дата
            tvDate.setText(dateFormat.format(new Date(geoMark.getCreatedAt())));

            // Описание
            if (geoMark.getDescription() != null && !geoMark.getDescription().isEmpty()) {
                tvDescription.setText(geoMark.getDescription());
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            // Клики
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGeoClick(geoMark);
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onGeoLongClick(geoMark);
                    return true;
                }
                return false;
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGeoDelete(geoMark);
                }
            });
        }
    }

    public interface OnGeoClickListener {
        void onGeoClick(GeoMark geoMark);
        void onGeoLongClick(GeoMark geoMark);
        void onGeoDelete(GeoMark geoMark);
    }
}