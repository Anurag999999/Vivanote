package com.noteapp;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.style.BackgroundColorSpan;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.List;

public class EditNoteActivity extends AppCompatActivity {

    private EditText titleEdit, contentEdit;
    private NoteDatabase db;
    private int noteId = -1;
    private int selectedHighlightColor = 0xFFFFEB3B; // default yellow

    // Vivid highlight palette
    private static final int[] HIGHLIGHT_COLORS = {
        0xFFFFEB3B, // yellow
        0xFF80FF80, // green
        0xFF80D8FF, // sky blue
        0xFFFF80AB, // pink
        0xFFFFAB40, // orange
        0xFFEA80FC, // purple
        0xFF80CBC4, // teal
        0xFFFF6E6E  // coral
    };

    // Card color palette (for note background)
    private static final int[] CARD_COLORS = {
        0xFFFFF9C4, // pale yellow
        0xFFC8E6C9, // pale green
        0xFFBBDEFB, // pale blue
        0xFFF8BBD0, // pale pink
        0xFFFFE0B2, // pale orange
        0xFFE1BEE7, // pale purple
        0xFFB2EBF2, // pale teal
        0xFFFFCCBC  // pale coral
    };

    private int selectedCardColor = 0xFFFFF9C4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Note");
        }

        db = new NoteDatabase(this);
        titleEdit = findViewById(R.id.titleEdit);
        contentEdit = findViewById(R.id.contentEdit);

        noteId = getIntent().getIntExtra("note_id", -1);
        if (noteId != -1) {
            Note note = db.getNoteById(noteId);
            if (note != null) {
                titleEdit.setText(note.title);
                contentEdit.setText(note.content);
                selectedCardColor = note.cardColor != 0 ? note.cardColor : 0xFFFFF9C4;
                
                // Apply highlights from DB to the Editable
                List<HighlightRange> ranges = HighlightRange.fromJson(note.highlightRanges);
                Editable editable = contentEdit.getText();
                for (HighlightRange r : ranges) {
                    int s = Math.max(0, Math.min(r.start, editable.length()));
                    int e = Math.max(0, Math.min(r.end, editable.length()));
                    if (s < e) {
                        editable.setSpan(new BackgroundColorSpan(r.color), s, e, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                }
                updateNoteBackground();
            }
        }

        setupHighlightColors();
        setupCardColors();
        setupHighlightButton();
        setupClearButton();
        
        updateSelectedIndicator(selectedHighlightColor);
    }

    private void setupHighlightColors() {
        LinearLayout container = findViewById(R.id.highlightColorContainer);
        for (int color : HIGHLIGHT_COLORS) {
            View btn = makeColorDot(color, 38);
            final int c = color;
            btn.setOnClickListener(v -> {
                selectedHighlightColor = c;
                updateSelectedIndicator(c);
            });
            container.addView(btn);
        }
    }

    private void setupCardColors() {
        LinearLayout container = findViewById(R.id.cardColorContainer);
        for (int color : CARD_COLORS) {
            View btn = makeColorDot(color, 32);
            final int c = color;
            btn.setOnClickListener(v -> {
                selectedCardColor = c;
                updateNoteBackground();
            });
            container.addView(btn);
        }
    }

    private View makeColorDot(int color, int dpSize) {
        View dot = new View(this);
        int px = (int) (dpSize * getResources().getDisplayMetrics().density);
        int margin = (int) (5 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(px, px);
        p.setMargins(margin, 0, margin, 0);
        dot.setLayoutParams(p);
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        drawable.setColor(color);
        drawable.setStroke((int)(2 * getResources().getDisplayMetrics().density), 0x44000000);
        dot.setBackground(drawable);
        return dot;
    }

    private void updateSelectedIndicator(int color) {
        View indicator = findViewById(R.id.selectedColorIndicator);
        if (indicator != null) {
            android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
            d.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            d.setColor(color);
            d.setStroke((int)(3 * getResources().getDisplayMetrics().density), Color.DKGRAY);
            indicator.setBackground(d);
        }
    }

    private void updateNoteBackground() {
        View root = findViewById(R.id.noteRoot);
        if (root != null) root.setBackgroundColor(selectedCardColor);
    }

    private void setupHighlightButton() {
        ImageButton btn = findViewById(R.id.btnHighlight);
        btn.setOnClickListener(v -> {
            int start = contentEdit.getSelectionStart();
            int end = contentEdit.getSelectionEnd();
            if (start == end) {
                Toast.makeText(this, "Select some text first!", Toast.LENGTH_SHORT).show();
                return;
            }
            int s = Math.min(start, end);
            int e = Math.max(start, end);
            contentEdit.getText().setSpan(new BackgroundColorSpan(selectedHighlightColor), s, e, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            // Clear selection but keep cursor
            contentEdit.setSelection(e);
        });
    }

    private void setupClearButton() {
        ImageButton btn = findViewById(R.id.btnClear);
        btn.setOnClickListener(v -> {
            int start = contentEdit.getSelectionStart();
            int end = contentEdit.getSelectionEnd();
            Editable editable = contentEdit.getText();
            if (start == end) {
                // Clear all highlights
                BackgroundColorSpan[] spans = editable.getSpans(0, editable.length(), BackgroundColorSpan.class);
                for (BackgroundColorSpan span : spans) editable.removeSpan(span);
                Toast.makeText(this, "All highlights cleared", Toast.LENGTH_SHORT).show();
            } else {
                // Clear highlights in selection
                int s = Math.min(start, end);
                int e = Math.max(start, end);
                BackgroundColorSpan[] spans = editable.getSpans(s, e, BackgroundColorSpan.class);
                for (BackgroundColorSpan span : spans) editable.removeSpan(span);
                Toast.makeText(this, "Selection highlights cleared", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveNote() {
        String title = titleEdit.getText().toString().trim();
        String content = contentEdit.getText().toString().trim();
        if (title.isEmpty() && content.isEmpty()) {
            Toast.makeText(this, "Note is empty!", Toast.LENGTH_SHORT).show();
            return;
        }
        Note note = new Note();
        note.title = title.isEmpty() ? "Untitled" : title;
        note.content = content;
        // Extract spans from Editable
        note.highlightRanges = HighlightRange.toJson(HighlightRange.fromSpannable(contentEdit.getText()));
        note.cardColor = selectedCardColor;
        if (noteId == -1) {
            db.insertNote(note);
            Toast.makeText(this, "Note saved! 🎉", Toast.LENGTH_SHORT).show();
        } else {
            note.id = noteId;
            db.updateNote(note);
            Toast.makeText(this, "Note updated! ✅", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void deleteNote() {
        if (noteId == -1) { finish(); return; }
        new AlertDialog.Builder(this)
            .setTitle("Delete Note")
            .setMessage("Delete this note forever?")
            .setPositiveButton("Delete", (d, w) -> {
                db.deleteNote(noteId);
                Toast.makeText(this, "Deleted 🗑️", Toast.LENGTH_SHORT).show();
                finish();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.edit_note_menu, menu);
        if (noteId == -1) menu.findItem(R.id.action_delete).setVisible(false);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        if (item.getItemId() == R.id.action_save) { saveNote(); return true; }
        if (item.getItemId() == R.id.action_delete) { deleteNote(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
