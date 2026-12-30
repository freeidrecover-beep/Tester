package com.vibe.generated.p20261231;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Tiny JSON-on-SharedPreferences persistence layer for notes.
 * No database, no extra dependencies.
 */
public final class NoteStore {

    /** A single note. */
    public static class Note {
        public long id;
        public String title;
        public String body;
        public long updatedAt;

        public Note(long id, String title, String body, long updatedAt) {
            this.id = id;
            this.title = title == null ? "" : title;
            this.body = body == null ? "" : body;
            this.updatedAt = updatedAt;
        }

        public boolean isBlank() {
            return title.trim().length() == 0 && body.trim().length() == 0;
        }
    }

    private static final String PREFS = "notepad_notes";
    private static final String KEY_NOTES = "notes_json";
    private static final String KEY_SEQ = "seq";

    private NoteStore() {
    }

    /** Loads all notes, newest first. */
    public static List<Note> load(Context context) {
        List<Note> notes = new ArrayList<Note>();
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_NOTES, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                notes.add(new Note(
                        o.optLong("id"),
                        o.optString("title"),
                        o.optString("body"),
                        o.optLong("updatedAt")));
            }
        } catch (JSONException e) {
            AppLogger.e("NoteStore", "Failed to parse notes", e);
        }
        sortNewestFirst(notes);
        return notes;
    }

    /** Persists the full list (overwrite). */
    public static void save(Context context, List<Note> notes) {
        JSONArray arr = new JSONArray();
        try {
            for (int i = 0; i < notes.size(); i++) {
                Note n = notes.get(i);
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("title", n.title);
                o.put("body", n.body);
                o.put("updatedAt", n.updatedAt);
                arr.put(o);
            }
        } catch (JSONException e) {
            AppLogger.e("NoteStore", "Failed to serialize notes", e);
        }
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_NOTES, arr.toString()).apply();
    }

    /** Monotonic id generator. */
    public static long nextId(Context context) {
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long seq = sp.getLong(KEY_SEQ, 0L) + 1L;
        sp.edit().putLong(KEY_SEQ, seq).apply();
        return seq;
    }

    private static void sortNewestFirst(List<Note> notes) {
        Collections.sort(notes, new Comparator<Note>() {
            @Override
            public int compare(Note a, Note b) {
                if (a.updatedAt > b.updatedAt) {
                    return -1;
                }
                if (a.updatedAt < b.updatedAt) {
                    return 1;
                }
                if (a.id > b.id) {
                    return -1;
                }
                if (a.id < b.id) {
                    return 1;
                }
                return 0;
            }
        });
    }
}
