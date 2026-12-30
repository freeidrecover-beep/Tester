package com.vibe.generated.p20261231;

import com.vibe.generated.p20261231.R;

import android.content.DialogInterface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.tencent.shadow.core.runtime.ShadowActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Notepad: one Activity, two views swapped inside a FrameLayout.
 * Screen A = notes list (search + FAB), Screen B = note editor.
 */
public class MainActivity extends ShadowActivity {

    private View mListRoot;
    private View mEditorRoot;
    private MaterialToolbar mToolbarList;
    private MaterialToolbar mToolbarEditor;
    private RecyclerView mRvNotes;
    private NoteAdapter mAdapter;
    private View mEmpty;
    private TextView mEmptyTitle;
    private TextView mEmptyDesc;
    private MaterialButton mBtnEmpty;
    private EditText mEtSearch;
    private EditText mEtTitle;
    private EditText mEtBody;
    private TextView mTvStats;
    private ScrollView mScrollEditor;
    private MaterialButton mBtnSave;
    private MaterialButton mBtnDelete;

    private List<NoteStore.Note> mNotes = new ArrayList<NoteStore.Note>();
    private String mQuery = "";
    private long mEditingId = -1L;
    private String mOpenTitle = "";
    private String mOpenBody = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mListRoot = findViewById(R.id.view_list);
        mEditorRoot = findViewById(R.id.view_editor);
        mToolbarList = (MaterialToolbar) findViewById(R.id.toolbar_list);
        mToolbarEditor = (MaterialToolbar) findViewById(R.id.toolbar_editor);
        mRvNotes = (RecyclerView) findViewById(R.id.rv_notes);
        mEmpty = findViewById(R.id.ll_empty);
        mEmptyTitle = (TextView) findViewById(R.id.tv_empty_title);
        mEmptyDesc = (TextView) findViewById(R.id.tv_empty_desc);
        mBtnEmpty = (MaterialButton) findViewById(R.id.btn_empty_new);
        mEtSearch = (EditText) findViewById(R.id.et_search);
        mEtTitle = (EditText) findViewById(R.id.et_title);
        mEtBody = (EditText) findViewById(R.id.et_body);
        mTvStats = (TextView) findViewById(R.id.tv_stats);
        mScrollEditor = (ScrollView) findViewById(R.id.scroll_editor);
        mBtnSave = (MaterialButton) findViewById(R.id.btn_save);
        mBtnDelete = (MaterialButton) findViewById(R.id.btn_delete);
        FloatingActionButton fab = (FloatingActionButton) findViewById(R.id.fab_add);

        // --- list setup -------------------------------------------------
        mRvNotes.setLayoutManager(new LinearLayoutManager(this));
        mAdapter = new NoteAdapter(new NoteAdapter.OnNoteClickListener() {
            @Override
            public void onNoteClick(NoteStore.Note note) {
                openEditor(note.id);
            }
        });
        mRvNotes.setAdapter(mAdapter);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openEditor(-1L);
            }
        });

        mBtnEmpty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openEditor(-1L);
            }
        });

        mEtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                mQuery = s == null ? "" : s.toString();
                applyFilter();
            }
        });

        // --- editor setup ------------------------------------------------
        Drawable back = ContextCompat.getDrawable(this, R.drawable.ic_back);
        if (back != null) {
            back = back.mutate();
            back.setTint(resolveColor(com.google.android.material.R.attr.colorOnSurface));
            mToolbarEditor.setNavigationIcon(back);
        }
        mToolbarEditor.setNavigationContentDescription(R.string.navigate_back);
        mToolbarEditor.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleBack();
            }
        });

        TextWatcher statsWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateStats();
            }
        };
        mEtTitle.addTextChangedListener(statsWatcher);
        mEtBody.addTextChangedListener(statsWatcher);

        mBtnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNote();
            }
        });

        mBtnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDelete();
            }
        });

        // --- data --------------------------------------------------------
        mNotes = NoteStore.load(this);
        refresh();
    }

    // ---------------------------------------------------------------- list

    private void refresh() {
        Collections.sort(mNotes, new Comparator<NoteStore.Note>() {
            @Override
            public int compare(NoteStore.Note a, NoteStore.Note b) {
                if (a.updatedAt > b.updatedAt) {
                    return -1;
                }
                if (a.updatedAt < b.updatedAt) {
                    return 1;
                }
                return 0;
            }
        });
        applyFilter();
    }

    private void applyFilter() {
        String q = mQuery.trim().toLowerCase(Locale.getDefault());
        List<NoteStore.Note> filtered = new ArrayList<NoteStore.Note>();
        for (int i = 0; i < mNotes.size(); i++) {
            NoteStore.Note n = mNotes.get(i);
            if (q.length() == 0) {
                filtered.add(n);
                continue;
            }
            String hay = (n.title + " " + n.body).toLowerCase(Locale.getDefault());
            if (hay.indexOf(q) >= 0) {
                filtered.add(n);
            }
        }
        mAdapter.setNotes(filtered);
        updateEmptyState(q.length() > 0);
        updateSubtitle(filtered.size(), q.length() > 0);
    }

    private void updateEmptyState(boolean searching) {
        boolean showEmpty = mNotes.size() == 0 || mAdapter.getItemCount() == 0;
        mEmpty.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
        mRvNotes.setVisibility(showEmpty ? View.GONE : View.VISIBLE);
        if (!showEmpty) {
            return;
        }
        if (mNotes.size() == 0) {
            mEmptyTitle.setText(R.string.empty_title);
            mEmptyDesc.setText(R.string.empty_desc);
            mBtnEmpty.setVisibility(View.VISIBLE);
        } else if (searching) {
            mEmptyTitle.setText(R.string.no_match_title);
            mEmptyDesc.setText(R.string.no_match_desc);
            mBtnEmpty.setVisibility(View.GONE);
        } else {
            mEmptyTitle.setText(R.string.empty_title);
            mEmptyDesc.setText(R.string.empty_desc);
            mBtnEmpty.setVisibility(View.VISIBLE);
        }
    }

    private void updateSubtitle(int shown, boolean searching) {
        String subtitle;
        if (searching) {
            subtitle = getString(R.string.notes_of, shown, mNotes.size());
        } else if (mNotes.size() == 1) {
            subtitle = getString(R.string.notes_one);
        } else {
            subtitle = getString(R.string.notes_many, mNotes.size());
        }
        mToolbarList.setSubtitle(subtitle);
    }

    // -------------------------------------------------------------- editor

    private void openEditor(long id) {
        mEditingId = id;
        if (id == -1L) {
            mEtTitle.setText("");
            mEtBody.setText("");
            mToolbarEditor.setTitle(R.string.new_note);
            mBtnDelete.setVisibility(View.GONE);
        } else {
            NoteStore.Note note = findById(id);
            if (note == null) {
                return;
            }
            mEtTitle.setText(note.title);
            mEtBody.setText(note.body);
            mToolbarEditor.setTitle(R.string.edit_note);
            mBtnDelete.setVisibility(View.VISIBLE);
        }
        mOpenTitle = mEtTitle.getText().toString();
        mOpenBody = mEtBody.getText().toString();
        updateStats();

        mListRoot.setVisibility(View.GONE);
        mEditorRoot.setVisibility(View.VISIBLE);
        mScrollEditor.post(new Runnable() {
            @Override
            public void run() {
                mScrollEditor.fullScroll(View.FOCUS_UP);
            }
        });
        AppLogger.d("MainActivity", "Opened editor id=" + id);
    }

    private void showList() {
        hideKeyboard();
        mEditorRoot.setVisibility(View.GONE);
        mListRoot.setVisibility(View.VISIBLE);
        mEtTitle.clearFocus();
        mEtBody.clearFocus();
        refresh();
    }

    private void handleBack() {
        String title = mEtTitle.getText().toString();
        String body = mEtBody.getText().toString();
        boolean changed = !title.equals(mOpenTitle) || !body.equals(mOpenBody);
        if (!changed || (title.trim().length() == 0 && body.trim().length() == 0)) {
            showList();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.unsaved_title)
                .setMessage(R.string.unsaved_msg)
                .setPositiveButton(R.string.save, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        saveNote();
                    }
                })
                .setNegativeButton(R.string.discard, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        showList();
                    }
                })
                .setNeutralButton(R.string.cancel, null)
                .show();
    }

    private void saveNote() {
        String title = mEtTitle.getText().toString().trim();
        String body = mEtBody.getText().toString().trim();
        if (title.length() == 0 && body.length() == 0) {
            Toast.makeText(this, R.string.empty_note, Toast.LENGTH_SHORT).show();
            return;
        }
        long id = mEditingId;
        if (id == -1L) {
            id = NoteStore.nextId(this);
            mEditingId = id;
            mNotes.add(new NoteStore.Note(id, title, body, System.currentTimeMillis()));
        } else {
            boolean found = false;
            for (int i = 0; i < mNotes.size(); i++) {
                NoteStore.Note n = mNotes.get(i);
                if (n.id == id) {
                    n.title = title;
                    n.body = body;
                    n.updatedAt = System.currentTimeMillis();
                    found = true;
                    break;
                }
            }
            if (!found) {
                mNotes.add(new NoteStore.Note(id, title, body, System.currentTimeMillis()));
            }
        }
        NoteStore.save(this, mNotes);
        showList();
        Snackbar.make(mListRoot, R.string.saved, Snackbar.LENGTH_SHORT).show();
    }

    private void confirmDelete() {
        if (mEditingId == -1L) {
            showList();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_msg)
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteEditingNote();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteEditingNote() {
        long id = mEditingId;
        for (int i = 0; i < mNotes.size(); i++) {
            if (mNotes.get(i).id == id) {
                mNotes.remove(i);
                break;
            }
        }
        NoteStore.save(this, mNotes);
        showList();
        Snackbar.make(mListRoot, R.string.deleted, Snackbar.LENGTH_SHORT).show();
    }

    // ------------------------------------------------------------- helpers

    private NoteStore.Note findById(long id) {
        for (int i = 0; i < mNotes.size(); i++) {
            if (mNotes.get(i).id == id) {
                return mNotes.get(i);
            }
        }
        return null;
    }

    private void updateStats() {
        String title = mEtTitle.getText().toString();
        String body = mEtBody.getText().toString();
        int words = countWords(title + " " + body);
        int chars = title.length() + body.length();
        mTvStats.setText(getString(R.string.stats_fmt, words, chars));
    }

    private static int countWords(String text) {
        String trimmed = text.trim();
        if (trimmed.length() == 0) {
            return 0;
        }
        int words = 1;
        boolean inWord = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            boolean isSpace = Character.isWhitespace(c);
            if (!isSpace && !inWord) {
                inWord = true;
            } else if (isSpace && inWord) {
                inWord = false;
                words++;
            }
        }
        return words;
    }

    private int resolveColor(int attr) {
        TypedValue tv = new TypedValue();
        if (!getTheme().resolveAttribute(attr, tv, true)) {
            return 0xFF000000;
        }
        if (tv.resourceId != 0) {
            return ContextCompat.getColor(this, tv.resourceId);
        }
        return tv.data;
    }

    private void hideKeyboard() {
        View focused = getCurrentFocus();
        if (focused == null) {
            return;
        }
        android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager)
                        getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
        }
    }

    @Override
    public void onBackPressed() {
        if (mEditorRoot != null && mEditorRoot.getVisibility() == View.VISIBLE) {
            handleBack();
            return;
        }
        super.onBackPressed();
    }
}
