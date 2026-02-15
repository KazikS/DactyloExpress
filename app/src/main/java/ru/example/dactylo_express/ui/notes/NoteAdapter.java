package ru.example.dactylo_express.ui.notes;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.Note;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Адаптер для отображения списка заметок.
 * Использует ListAdapter с DiffUtil для эффективного обновления.
 */
public class NoteAdapter extends ListAdapter<Note, NoteAdapter.NoteViewHolder> {

    private final OnNoteClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public NoteAdapter(OnNoteClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    // DiffUtil для эффективного сравнения элементов
    private static final DiffUtil.ItemCallback<Note> DIFF_CALLBACK = new DiffUtil.ItemCallback<Note>() {
        @Override
        public boolean areItemsTheSame(@NonNull Note oldItem, @NonNull Note newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Note oldItem, @NonNull Note newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getContent().equals(newItem.getContent())
                    && oldItem.getPriority() == newItem.getPriority()
                    && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
        }
    };

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = getItem(position);
        holder.bind(note);
    }

    class NoteViewHolder extends RecyclerView.ViewHolder {

        private final View priorityIndicator;
        private final TextView tvTitle;
        private final TextView tvContent;
        private final TextView tvDate;
        private final TextView tvPriorityBadge;
        private final ImageButton btnDelete;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            priorityIndicator = itemView.findViewById(R.id.view_priority_indicator);
            tvTitle = itemView.findViewById(R.id.tv_note_title);
            tvContent = itemView.findViewById(R.id.tv_note_content);
            tvDate = itemView.findViewById(R.id.tv_note_date);
            tvPriorityBadge = itemView.findViewById(R.id.tv_priority_badge);
            btnDelete = itemView.findViewById(R.id.btn_delete_note);
        }

        void bind(Note note) {
            // Заголовок
            tvTitle.setText(note.getTitle());

            // Контент
            if (note.getContent() != null && !note.getContent().isEmpty()) {
                tvContent.setText(note.getContent());
                tvContent.setVisibility(View.VISIBLE);
            } else {
                tvContent.setVisibility(View.GONE);
            }

            // Дата
            long timestamp = note.getUpdatedAt() > 0 ? note.getUpdatedAt() : note.getCreatedAt();
            tvDate.setText(dateFormat.format(new Date(timestamp)));

            // Приоритет
            setupPriority(note.getPriority());

            // Клик на элемент
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNoteClick(note);
                }
            });

            // Долгий клик
            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onNoteLongClick(note);
                    return true;
                }
                return false;
            });

            // Кнопка удаления
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onNoteDelete(note);
                }
            });
        }

        private void setupPriority(int priority) {
            int indicatorColor;
            String badgeText = null;
            int badgeBgColor = 0;
            int badgeTextColor = 0;

            switch (priority) {
                case Note.PRIORITY_LOW:
                    indicatorColor = ContextCompat.getColor(itemView.getContext(), R.color.gray_300);
                    break;

                case Note.PRIORITY_NORMAL:
                    indicatorColor = ContextCompat.getColor(itemView.getContext(), R.color.primary_main);
                    break;

                case Note.PRIORITY_HIGH:
                    indicatorColor = ContextCompat.getColor(itemView.getContext(), R.color.warning_main);
                    badgeText = "Важно";
                    badgeBgColor = R.color.warning_background;
                    badgeTextColor = R.color.warning_main;
                    break;

                case Note.PRIORITY_URGENT:
                    indicatorColor = ContextCompat.getColor(itemView.getContext(), R.color.error_main);
                    badgeText = "Срочно";
                    badgeBgColor = R.color.error_border;
                    badgeTextColor = R.color.error_main;
                    break;

                default:
                    indicatorColor = ContextCompat.getColor(itemView.getContext(), R.color.gray_300);
            }

            // Устанавливаем цвет индикатора
            if (priorityIndicator != null) {
                priorityIndicator.setBackgroundColor(indicatorColor);
            }

            // Бейдж приоритета
            if (tvPriorityBadge != null) {
                if (badgeText != null) {
                    tvPriorityBadge.setText(badgeText);
                    tvPriorityBadge.setBackgroundTintList(
                            ColorStateList.valueOf(ContextCompat.getColor(itemView.getContext(), badgeBgColor)));
                    tvPriorityBadge.setTextColor(ContextCompat.getColor(itemView.getContext(), badgeTextColor));
                    tvPriorityBadge.setVisibility(View.VISIBLE);
                } else {
                    tvPriorityBadge.setVisibility(View.GONE);
                }
            }
        }
    }

    /**
     * Интерфейс для обработки кликов.
     */
    public interface OnNoteClickListener {
        void onNoteClick(Note note);
        void onNoteLongClick(Note note);
        void onNoteDelete(Note note);
    }
}