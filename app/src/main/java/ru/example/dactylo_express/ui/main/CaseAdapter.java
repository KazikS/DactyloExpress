package ru.example.dactylo_express.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.Case;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Адаптер для отображения списка дел.
 * Использует ListAdapter с DiffUtil для эффективного обновления.
 */
public class CaseAdapter extends ListAdapter<Case, CaseAdapter.CaseViewHolder> {

    private final OnCaseClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public CaseAdapter(OnCaseClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    // DiffUtil для сравнения элементов
    private static final DiffUtil.ItemCallback<Case> DIFF_CALLBACK = new DiffUtil.ItemCallback<Case>() {
        @Override
        public boolean areItemsTheSame(@NonNull Case oldItem, @NonNull Case newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Case oldItem, @NonNull Case newItem) {
            return oldItem.getCaseNumber().equals(newItem.getCaseNumber())
                    && oldItem.getStatus() == newItem.getStatus()
                    && oldItem.getUpdatedAt() == newItem.getUpdatedAt();
        }
    };

    @NonNull
    @Override
    public CaseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_case, parent, false);
        return new CaseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CaseViewHolder holder, int position) {
        Case caseEntity = getItem(position);
        holder.bind(caseEntity);
    }

    class CaseViewHolder extends RecyclerView.ViewHolder {

        private final View statusIndicator;
        private final TextView tvCaseNumber;
        private final TextView tvCaseTitle;
        private final TextView tvCaseDate;
        private final TextView tvCaseStatus;
        private final ImageView ivCategory;

        CaseViewHolder(@NonNull View itemView) {
            super(itemView);
            statusIndicator = itemView.findViewById(R.id.view_status_indicator);
            tvCaseNumber = itemView.findViewById(R.id.tv_case_number);
            tvCaseTitle = itemView.findViewById(R.id.tv_case_title);
            tvCaseDate = itemView.findViewById(R.id.tv_case_date);
            tvCaseStatus = itemView.findViewById(R.id.tv_case_status);
            ivCategory = itemView.findViewById(R.id.iv_category);
        }

        void bind(Case caseEntity) {
            // Номер дела
            tvCaseNumber.setText("Дело №" + caseEntity.getCaseNumber());

            // Название
            if (caseEntity.getTitle() != null && !caseEntity.getTitle().isEmpty()) {
                tvCaseTitle.setText(caseEntity.getTitle());
                tvCaseTitle.setVisibility(View.VISIBLE);
            } else {
                tvCaseTitle.setVisibility(View.GONE);
            }

            // Дата
            tvCaseDate.setText(dateFormat.format(new Date(caseEntity.getUpdatedAt())));

            // Статус
            tvCaseStatus.setText(caseEntity.getStatusText());
            setupStatus(caseEntity.getStatus());

            // Категория
            setupCategory(caseEntity.getCategory());

            // Клик на элемент
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCaseClick(caseEntity);
                }
            });

            // Долгий клик
            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onCaseLongClick(caseEntity);
                    return true;
                }
                return false;
            });
        }

        private void setupStatus(int status) {
            int color;
            switch (status) {
                case Case.STATUS_IN_PROGRESS:
                    color = ContextCompat.getColor(itemView.getContext(), R.color.info_main);
                    break;
                case Case.STATUS_SUSPENDED:
                    color = ContextCompat.getColor(itemView.getContext(), R.color.warning_main);
                    break;
                case Case.STATUS_CLOSED_SOLVED:
                    color = ContextCompat.getColor(itemView.getContext(), R.color.success_main);
                    break;
                case Case.STATUS_CLOSED_UNSOLVED:
                case Case.STATUS_TRANSFERRED:
                    color = ContextCompat.getColor(itemView.getContext(), R.color.error_main);
                    break;
                default: // STATUS_OPEN
                    color = ContextCompat.getColor(itemView.getContext(), R.color.primary_main);
            }
            statusIndicator.setBackgroundColor(color);
            tvCaseStatus.setTextColor(color);
        }

        private void setupCategory(int category) {
            // Устанавливаем иконку категории
            int iconRes;
            switch (category) {
                case Case.CATEGORY_THEFT:
                    iconRes = R.drawable.ic_theft;
                    break;
                case Case.CATEGORY_ROBBERY:
                    iconRes = R.drawable.ic_robbery;
                    break;
                case Case.CATEGORY_FRAUD:
                    iconRes = R.drawable.ic_fraud;
                    break;
                case Case.CATEGORY_ASSAULT:
                    iconRes = R.drawable.ic_assault;
                    break;
                case Case.CATEGORY_MURDER:
                    iconRes = R.drawable.ic_murder;
                    break;
                case Case.CATEGORY_DRUGS:
                    iconRes = R.drawable.ic_drugs;
                    break;
                case Case.CATEGORY_VANDALISM:
                    iconRes = R.drawable.ic_vandalism;
                    break;
                default:
                    iconRes = R.drawable.ic_folder;
            }

            if (ivCategory != null) {
                ivCategory.setImageResource(iconRes);
            }
        }
    }

    /**
     * Интерфейс для обработки кликов.
     */
    public interface OnCaseClickListener {
        void onCaseClick(Case caseEntity);
        void onCaseLongClick(Case caseEntity);
    }
}