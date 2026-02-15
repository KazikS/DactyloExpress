package ru.example.dactylo_express.ui.notes;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import ru.example.dactylo_express.R;
import ru.example.dactylo_express.data.database.entity.Note;

/**
 * Activity для работы с заметками дела.
 * Использует MVVM архитектуру.
 */
public class NotesActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private NotesViewModel viewModel;

    // Header
    private TextView tvHeader;
    private ImageView btnBack;

    // Form
    private TextInputEditText etTitle;
    private TextInputEditText etContent;
    private ChipGroup chipGroupPriority;
    private Chip chipLow, chipNormal, chipHigh, chipUrgent;
    private MaterialButton btnSave;
    private TextView tvError;

    // List
    private TextView tvNotesCount;
    private RecyclerView rvNotes;
    private LinearLayout layoutEmpty;
    private ProgressBar progressBar;

    // Adapter
    private NoteAdapter adapter;

    // Data
    private long caseId;
    private String caseNumber;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        // Получаем данные из Intent
        caseId = getIntent().getLongExtra("CASE_ID", 0);
        caseNumber = getIntent().getStringExtra("CASE_NUMBER");
        userId = getIntent().getStringExtra("USER_ID");

        if (caseId == 0) {
            Toast.makeText(this, "Ошибка: дело не найдено", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupRecyclerView();
        setupViewModel();
        setupListeners();
    }

    private void initViews() {
        // Header
        LinearLayout header = findViewById(R.id.header);
        if (header != null) {
            tvHeader = header.findViewById(R.id.header_title);
            btnBack = header.findViewById(R.id.btn_back);
        }

        // Устанавливаем заголовок
        if (tvHeader != null) {
            if (caseNumber != null) {
                tvHeader.setText("Заметки • " + caseNumber);
            } else {
                tvHeader.setText("Заметки");
            }
        }

        // Form
        etTitle = findViewById(R.id.et_note_title);
        etContent = findViewById(R.id.et_note_content);
        chipGroupPriority = findViewById(R.id.chip_group_priority);
        chipLow = findViewById(R.id.chip_priority_low);
        chipNormal = findViewById(R.id.chip_priority_normal);
        chipHigh = findViewById(R.id.chip_priority_high);
        chipUrgent = findViewById(R.id.chip_priority_urgent);
        btnSave = findViewById(R.id.btn_save_note);
        tvError = findViewById(R.id.tv_error_message);

        // List
        tvNotesCount = findViewById(R.id.tv_notes_count);
        rvNotes = findViewById(R.id.rv_notes);
        layoutEmpty = findViewById(R.id.layout_empty_notes);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupRecyclerView() {
        adapter = new NoteAdapter(this);
        rvNotes.setLayoutManager(new LinearLayoutManager(this));
        rvNotes.setAdapter(adapter);
        rvNotes.setNestedScrollingEnabled(false);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(NotesViewModel.class);

        // Устанавливаем контекст
        viewModel.setCaseId(caseId);
        viewModel.setCurrentUserId(userId);

        // Подписываемся на список заметок
        viewModel.getNotes().observe(this, notes -> {
            if (notes != null) {
                adapter.submitList(notes);

                // Показываем/скрываем placeholder
                boolean isEmpty = notes.isEmpty();
                layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                rvNotes.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

                // Обновляем счётчик
                tvNotesCount.setText("(" + notes.size() + ")");
            }
        });

        // Подписываемся на загрузку
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (progressBar != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
            if (btnSave != null) {
                btnSave.setEnabled(!isLoading);
            }
        });

        // Подписываемся на ошибки
        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                tvError.setText(error);
                tvError.setVisibility(View.VISIBLE);
            } else {
                tvError.setVisibility(View.GONE);
            }
        });

        // Подписываемся на Toast сообщения
        viewModel.getToastMessage().observe(this, event -> {
            String message = event.getContentIfNotHandled();
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        // Подписываемся на создание заметки - очищаем поля
        viewModel.getNoteCreated().observe(this, event -> {
            Long id = event.getContentIfNotHandled();
            if (id != null) {
                clearInputFields();
            }
        });
    }

    private void setupListeners() {
        // Кнопка назад
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Кнопка сохранения
        btnSave.setOnClickListener(v -> saveNote());

        // Выбор приоритета
        chipGroupPriority.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                chipNormal.setChecked(true);
                return;
            }

            int checkedId = checkedIds.get(0);
            int priority = Note.PRIORITY_NORMAL;

            if (checkedId == R.id.chip_priority_low) {
                priority = Note.PRIORITY_LOW;
            } else if (checkedId == R.id.chip_priority_normal) {
                priority = Note.PRIORITY_NORMAL;
            } else if (checkedId == R.id.chip_priority_high) {
                priority = Note.PRIORITY_HIGH;
            } else if (checkedId == R.id.chip_priority_urgent) {
                priority = Note.PRIORITY_URGENT;
            }

            viewModel.setSelectedPriority(priority);
        });

        // Очищаем ошибку при вводе
        etContent.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                viewModel.clearError();
            }
        });
    }

    private void saveNote() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String content = etContent.getText() != null ? etContent.getText().toString().trim() : "";

        // Устанавливаем значения в ViewModel
        viewModel.noteTitle.setValue(title);
        viewModel.noteContent.setValue(content);

        // Сохраняем
        viewModel.saveNote();
    }

    private void clearInputFields() {
        etTitle.setText("");
        etContent.setText("");
        chipNormal.setChecked(true);
        etTitle.clearFocus();
        etContent.clearFocus();
    }

    // === NoteAdapter.OnNoteClickListener ===

    @Override
    public void onNoteClick(Note note) {
        showNoteDetailDialog(note);
    }

    @Override
    public void onNoteLongClick(Note note) {
        showNoteOptionsDialog(note);
    }

    @Override
    public void onNoteDelete(Note note) {
        showDeleteConfirmationDialog(note);
    }

    // === Диалоги ===

    private void showNoteDetailDialog(Note note) {
        new AlertDialog.Builder(this)
                .setTitle(note.getTitle())
                .setMessage(note.getContent())
                .setPositiveButton("Закрыть", null)
                .setNeutralButton("Редактировать", (dialog, which) -> {
                    fillInputFields(note);
                })
                .show();
    }

    private void showNoteOptionsDialog(Note note) {
        String[] options = {"Редактировать", "Изменить приоритет", "Удалить"};

        new AlertDialog.Builder(this)
                .setTitle(note.getTitle())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            fillInputFields(note);
                            break;
                        case 1:
                            showChangePriorityDialog(note);
                            break;
                        case 2:
                            showDeleteConfirmationDialog(note);
                            break;
                    }
                })
                .show();
    }

    private void showChangePriorityDialog(Note note) {
        String[] priorities = {"Низкий", "Обычный", "Важный", "Срочный"};
        int currentPriority = note.getPriority();

        new AlertDialog.Builder(this)
                .setTitle("Выберите приоритет")
                .setSingleChoiceItems(priorities, currentPriority, (dialog, which) -> {
                    viewModel.updatePriority(note, which);
                    dialog.dismiss();
                    Toast.makeText(this, "Приоритет изменён", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showDeleteConfirmationDialog(Note note) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить заметку?")
                .setMessage("Заметка \"" + note.getTitle() + "\" будет удалена безвозвратно.")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    viewModel.deleteNote(note);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void fillInputFields(Note note) {
        etTitle.setText(note.getTitle());
        etContent.setText(note.getContent());

        switch (note.getPriority()) {
            case Note.PRIORITY_LOW:
                chipLow.setChecked(true);
                break;
            case Note.PRIORITY_NORMAL:
                chipNormal.setChecked(true);
                break;
            case Note.PRIORITY_HIGH:
                chipHigh.setChecked(true);
                break;
            case Note.PRIORITY_URGENT:
                chipUrgent.setChecked(true);
                break;
        }

        // Прокручиваем к форме
        etTitle.requestFocus();
    }
}