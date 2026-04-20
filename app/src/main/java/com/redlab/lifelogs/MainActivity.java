package com.redlab.lifelogs;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_PERMISSIONS = 100;

    private RecyclerView    recyclerView;
    private EntryAdapter    adapter;
    private List<LifeEntry> entries = new ArrayList<>();
    private DatabaseHelper  db;
    private TextView        tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        FontManager.apply(this, getWindow().getDecorView());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        db           = DatabaseHelper.getInstance(this);
        recyclerView = findViewById(R.id.recyclerView);
        tvEmpty      = findViewById(R.id.tvEmpty);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> startActivity(new Intent(this, NewEntryActivity.class)));

        setupRecyclerView();
        setupSearch();
        requestAppPermissions();
        AlarmScheduler.scheduleNightlyAlarm(this);
    }

    @Override protected void onResume() { super.onResume(); loadEntries(); }

    // ─── Menu ────────────────────────────────────────────────────────────────

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_alarm_settings) {
            startActivity(new Intent(this, AlarmSettingsActivity.class));
            return true;
        }
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ─── RecyclerView ────────────────────────────────────────────────────────

    private void setupRecyclerView() {
        adapter = new EntryAdapter(entries,
            entry -> {
                Intent i = new Intent(this, EntryDetailActivity.class);
                i.putExtra(EntryDetailActivity.EXTRA_ENTRY_ID, entry.getId());
                startActivity(i);
            },
            entry -> showDeleteDialog(entry)
        );
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        recyclerView.addItemDecoration(new SpacingDecoration(12));
    }

    private void loadEntries() {
        entries.clear();
        entries.addAll(db.getAllEntries());
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ─── Search ──────────────────────────────────────────────────────────────

    private void setupSearch() {
        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                entries.clear();
                String q = s.toString().trim();
                entries.addAll(q.isEmpty() ? db.getAllEntries() : db.searchEntries(q));
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    // ─── Delete ──────────────────────────────────────────────────────────────

    private void showDeleteDialog(LifeEntry entry) {
        new AlertDialog.Builder(this, R.style.AlertDialogDark)
            .setTitle("Delete Entry")
            .setMessage("Delete \"" + entry.getTitle() + "\"?")
            .setPositiveButton("Delete", (d, w) -> {
                db.deleteEntry(entry.getId());
                loadEntries();
                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    // ─── Permissions ─────────────────────────────────────────────────────────

    private void requestAppPermissions() {
        List<String> needed = new ArrayList<>();
        String[] perms = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            ? new String[]{
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO,
                Manifest.permission.POST_NOTIFICATIONS }
            : new String[]{
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE };

        for (String p : perms)
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED)
                needed.add(p);

        if (!needed.isEmpty())
            ActivityCompat.requestPermissions(this, needed.toArray(new String[0]), REQ_PERMISSIONS);
    }

    @Override
    public void onRequestPermissionsResult(int code, @NonNull String[] perms, @NonNull int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == REQ_PERMISSIONS) AlarmScheduler.scheduleNightlyAlarm(this);
    }
}
