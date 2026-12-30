package com.vibe.generated.p20261231;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** RecyclerView adapter rendering the note list rows. */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.VH> {

    public interface OnNoteClickListener {
        void onNoteClick(NoteStore.Note note);
    }

    private final List<NoteStore.Note> items = new ArrayList<NoteStore.Note>();
    private final OnNoteClickListener listener;
    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("HH:mm", Locale.getDefault());
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("d MMM yyyy", Locale.getDefault());

    public NoteAdapter(OnNoteClickListener listener) {
        this.listener = listener;
    }

    public void setNotes(List<NoteStore.Note> notes) {
        items.clear();
        if (notes != null) {
            items.addAll(notes);
        }
        notifyDataSetChanged();
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        final NoteStore.Note note = items.get(position);

        String title = note.title.trim();
        if (title.length() == 0) {
            holder.tvTitle.setText(R.string.untitled);
            holder.tvTitle.setAlpha(0.6f);
        } else {
            holder.tvTitle.setText(title);
            holder.tvTitle.setAlpha(1f);
        }

        String preview = note.body.trim();
        if (preview.length() == 0) {
            holder.tvPreview.setVisibility(View.GONE);
        } else {
            holder.tvPreview.setVisibility(View.VISIBLE);
            holder.tvPreview.setText(preview);
        }

        holder.tvDate.setText(formatDate(note.updatedAt));

        holder.card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onNoteClick(note);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private String formatDate(long timestamp) {
        Calendar then = Calendar.getInstance();
        then.setTimeInMillis(timestamp);
        Calendar now = Calendar.getInstance();

        if (isSameDay(now, then)) {
            return "Today, " + timeFormat.format(new Date(timestamp));
        }
        Calendar yesterday = (Calendar) now.clone();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        if (isSameDay(yesterday, then)) {
            return "Yesterday, " + timeFormat.format(new Date(timestamp));
        }
        return dateFormat.format(new Date(timestamp));
    }

    private static boolean isSameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    static class VH extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final TextView tvTitle;
        final TextView tvPreview;
        final TextView tvDate;

        VH(View itemView) {
            super(itemView);
            card = (MaterialCardView) itemView.findViewById(R.id.card_note);
            tvTitle = (TextView) itemView.findViewById(R.id.tv_title);
            tvPreview = (TextView) itemView.findViewById(R.id.tv_preview);
            tvDate = (TextView) itemView.findViewById(R.id.tv_date);
        }
    }
}
