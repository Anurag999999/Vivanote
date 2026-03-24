package com.noteapp;

import android.content.Context;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.format.DateUtils;
import android.text.style.BackgroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.google.android.material.card.MaterialCardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    public interface OnNoteClickListener { void onClick(Note note); }

    private Context context;
    private List<Note> notes;
    private OnNoteClickListener listener;

    public NoteAdapter(Context context, List<Note> notes, OnNoteClickListener listener) {
        this.context = context;
        this.notes = notes;
        this.listener = listener;
    }

    public void updateNotes(List<Note> newNotes) {
        this.notes = newNotes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = notes.get(position);
        holder.titleView.setText(note.title);
        
        if (note.title == null || note.title.isEmpty()) {
            holder.titleView.setVisibility(View.GONE);
        } else {
            holder.titleView.setVisibility(View.VISIBLE);
        }

        // Preview with highlights
        String content = note.content != null ? note.content : "";
        String preview = content.length() > 150 ? content.substring(0, 150) + "…" : content;
        SpannableString spannable = new SpannableString(preview);
        List<HighlightRange> ranges = HighlightRange.fromJson(note.highlightRanges);
        for (HighlightRange r : ranges) {
            int s = Math.max(0, Math.min(r.start, preview.length()));
            int e = Math.max(0, Math.min(r.end, preview.length()));
            if (s < e) {
                spannable.setSpan(new BackgroundColorSpan(r.color), s, e, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        holder.contentView.setText(spannable);

        // Date formatting
        String timeAgo = DateUtils.getRelativeTimeSpanString(note.updatedAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString();
        holder.dateView.setText(timeAgo);

        // Set card color
        int cardColor = note.cardColor != 0 ? note.cardColor : 0xFFFFF9C4;
        holder.card.setCardBackgroundColor(cardColor);
        holder.itemView.setOnClickListener(v -> listener.onClick(note));
    }

    @Override
    public int getItemCount() { return notes.size(); }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView titleView, contentView, dateView;
        MaterialCardView card;
        NoteViewHolder(View view) {
            super(view);
            titleView = view.findViewById(R.id.noteTitle);
            contentView = view.findViewById(R.id.noteContent);
            dateView = view.findViewById(R.id.noteDate);
            card = (MaterialCardView) view.findViewById(R.id.noteCard);
        }
    }
}
