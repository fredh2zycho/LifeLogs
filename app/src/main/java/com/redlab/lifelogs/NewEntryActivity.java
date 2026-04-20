package com.redlab.lifelogs;

import android.app.Activity;
import android.content.Intent;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import android.widget.ImageView;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NewEntryActivity extends AppCompatActivity {

    private static final int REQ_CAPTURE_IMAGE = 1;
    private static final int REQ_PICK_IMAGE    = 2;
    private static final int REQ_CAPTURE_VIDEO = 3;
    private static final int REQ_PICK_VIDEO    = 4;

    public static final String EXTRA_ENTRY_ID = "entry_id";

    // UI
    private TextInputEditText etTitle;
    private RichTextEditor    richEditor;   // ← rich text body
    private ChipGroup         chipGroupMood;
    private ImageView         ivPreview;
    private VideoView         videoPreview;
    private TextView          tvAudioStatus;
    private MaterialButton    btnSave;
    private ImageButton       btnRecordAudio;
    private SwitchMaterial    switchLock;

    // State
    private String  currentImagePath;
    private String  currentAudioPath;
    private String  currentVideoPath;
    private String  selectedMood = "😊";
    private boolean isRecording  = false;
    private boolean isEditMode   = false;
    private long    editEntryId  = -1;

    private MediaRecorder mediaRecorder;
    private MediaPlayer   audioPlayer;
    private DatabaseHelper db;

    private static final String[] MOODS =
        {"😊","😢","😠","😌","🤩","😰","😴","❤️","🎉","🤔"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_entry);

        db = DatabaseHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        bindViews();
        buildMoodChips();

        if (getIntent().hasExtra(EXTRA_ENTRY_ID)) {
            isEditMode  = true;
            editEntryId = getIntent().getLongExtra(EXTRA_ENTRY_ID, -1);
            populateForEdit(editEntryId);
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit Entry");
        }

        btnSave.setOnClickListener(v -> saveEntry());
        findViewById(R.id.btnCamera).setOnClickListener(v -> captureImage());
        findViewById(R.id.btnGallery).setOnClickListener(v -> pickImage());
        findViewById(R.id.btnVideoCapture).setOnClickListener(v -> captureVideo());
        findViewById(R.id.btnVideoPick).setOnClickListener(v -> pickVideo());
        btnRecordAudio.setOnClickListener(v -> toggleAudioRecording());
        findViewById(R.id.btnPlayAudio).setOnClickListener(v -> playAudio());
    }

    private void bindViews() {
        etTitle        = findViewById(R.id.etTitle);
        richEditor     = findViewById(R.id.richEditor);
        chipGroupMood  = findViewById(R.id.chipGroupMood);
        ivPreview      = findViewById(R.id.ivPreview);
        videoPreview   = findViewById(R.id.videoPreview);
        tvAudioStatus  = findViewById(R.id.tvAudioStatus);
        btnSave        = findViewById(R.id.btnSave);
        btnRecordAudio = findViewById(R.id.btnRecordAudio);
        switchLock     = findViewById(R.id.switchLock);
        richEditor.setHint("What happened today?");
        FontManager.apply(this, getWindow().getDecorView());
    }

    private void buildMoodChips() {
        for (String mood : MOODS) {
            Chip chip = new Chip(this);
            chip.setText(mood);
            chip.setCheckable(true);
            chip.setChecked(mood.equals(selectedMood));
            chip.setOnCheckedChangeListener((btn, checked) -> {
                if (checked) selectedMood = mood;
            });
            chipGroupMood.addView(chip);
        }
        chipGroupMood.setSingleSelection(true);
    }

    private void populateForEdit(long id) {
        LifeEntry e = db.getEntry(id);
        if (e == null) return;
        etTitle.setText(e.getTitle());
        // Body may be stored as HTML (from rich editor) or plain text
        String body = e.getBody();
        if (body != null && body.startsWith("<")) {
            richEditor.setHtml(body);
        } else {
            richEditor.setText(body != null ? body : "");
        }
        selectedMood = e.getMood() != null ? e.getMood() : "😊";
        switchLock.setChecked(e.isLocked());
        currentImagePath = e.getImagePath();
        currentAudioPath = e.getAudioPath();
        currentVideoPath = e.getVideoPath();
        refreshMediaPreviews();
    }

    // ─── Image ───────────────────────────────────────────────────────────────

    private void captureImage() {
        Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File f = createMediaFile("IMG_", ".jpg");
        if (f != null) {
            currentImagePath = f.getAbsolutePath();
            Uri uri = FileProvider.getUriForFile(this, "com.redlab.lifelogs.fileprovider", f);
            i.putExtra(MediaStore.EXTRA_OUTPUT, uri);
            startActivityForResult(i, REQ_CAPTURE_IMAGE);
        }
    }

    private void pickImage() {
        startActivityForResult(
            new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI),
            REQ_PICK_IMAGE);
    }

    // ─── Video ───────────────────────────────────────────────────────────────

    private void captureVideo() {
        Intent i = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        File f = createMediaFile("VID_", ".mp4");
        if (f != null) {
            currentVideoPath = f.getAbsolutePath();
            Uri uri = FileProvider.getUriForFile(this, "com.redlab.lifelogs.fileprovider", f);
            i.putExtra(MediaStore.EXTRA_OUTPUT, uri);
            i.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 300);
            startActivityForResult(i, REQ_CAPTURE_VIDEO);
        }
    }

    private void pickVideo() {
        startActivityForResult(
            new Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI),
            REQ_PICK_VIDEO);
    }

    // ─── Audio ───────────────────────────────────────────────────────────────

    private void toggleAudioRecording() {
        if (!isRecording) startRecording(); else stopRecording();
    }

    private void startRecording() {
        File f = createMediaFile("AUD_", ".3gp");
        if (f == null) return;
        currentAudioPath = f.getAbsolutePath();
        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        mediaRecorder.setOutputFile(currentAudioPath);
        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            isRecording = true;
            btnRecordAudio.setImageResource(android.R.drawable.ic_media_pause);
            tvAudioStatus.setText("🔴 Recording…");
            tvAudioStatus.setVisibility(View.VISIBLE);
        } catch (IOException e) {
            Toast.makeText(this, "Recording failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            try { mediaRecorder.stop(); } catch (Exception ignored) {}
            mediaRecorder.release(); mediaRecorder = null;
        }
        isRecording = false;
        btnRecordAudio.setImageResource(android.R.drawable.ic_btn_speak_now);
        tvAudioStatus.setText("✅ Audio saved — tap ▶ to preview");
    }

    private void playAudio() {
        if (currentAudioPath == null || currentAudioPath.isEmpty()) {
            Toast.makeText(this, "No audio recorded yet", Toast.LENGTH_SHORT).show();
            return;
        }
        if (audioPlayer != null) { audioPlayer.release(); audioPlayer = null; }
        audioPlayer = new MediaPlayer();
        try {
            audioPlayer.setDataSource(currentAudioPath);
            audioPlayer.prepare();
            audioPlayer.start();
            tvAudioStatus.setText("▶ Playing…");
            audioPlayer.setOnCompletionListener(mp -> tvAudioStatus.setText("✅ Audio ready"));
        } catch (IOException e) {
            Toast.makeText(this, "Playback error", Toast.LENGTH_SHORT).show();
        }
    }

    // ─── Activity results ────────────────────────────────────────────────────

    @Override
    protected void onActivityResult(int req, int res, @Nullable Intent data) {
        super.onActivityResult(req, res, data);
        if (res != Activity.RESULT_OK) return;
        if (req == REQ_PICK_IMAGE && data != null)
            currentImagePath = MediaUtils.getRealPathFromUri(this, data.getData());
        if (req == REQ_PICK_VIDEO && data != null)
            currentVideoPath = MediaUtils.getRealPathFromUri(this, data.getData());
        refreshMediaPreviews();
    }

    private void refreshMediaPreviews() {
        if (currentImagePath != null && !currentImagePath.isEmpty()) {
            ivPreview.setVisibility(View.VISIBLE);
            videoPreview.setVisibility(View.GONE);
            ivPreview.setImageURI(Uri.fromFile(new File(currentImagePath)));
        }
        if (currentVideoPath != null && !currentVideoPath.isEmpty()) {
            videoPreview.setVisibility(View.VISIBLE);
            ivPreview.setVisibility(View.GONE);
            videoPreview.setVideoPath(currentVideoPath);
            videoPreview.start();
        }
        if (currentAudioPath != null && !currentAudioPath.isEmpty()) {
            tvAudioStatus.setVisibility(View.VISIBLE);
            tvAudioStatus.setText("✅ Audio attached — tap ▶ to preview");
        }
    }

    // ─── Save ────────────────────────────────────────────────────────────────

    private void saveEntry() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String body  = richEditor.getHtml().trim();  // stored as HTML to preserve formatting
        String plain = richEditor.getPlainText().trim();

        if (title.isEmpty() && plain.isEmpty()) {
            Toast.makeText(this, "Please add a title or some text", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        boolean locked = switchLock.isChecked();

        LifeEntry e = new LifeEntry();
        if (isEditMode) e.setId(editEntryId);
        e.setTitle(title.isEmpty() ? date : title);
        e.setBody(body);
        e.setDate(date);
        e.setMood(selectedMood);
        e.setImagePath(currentImagePath);
        e.setAudioPath(currentAudioPath);
        e.setVideoPath(currentVideoPath);
        e.setLocked(locked);

        if (isEditMode) { db.updateEntry(e); Toast.makeText(this, "Entry updated ✏️", Toast.LENGTH_SHORT).show(); }
        else            { db.insertEntry(e); Toast.makeText(this, "Entry saved ✨",    Toast.LENGTH_SHORT).show(); }

        setResult(Activity.RESULT_OK);
        finish();
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private File createMediaFile(String prefix, String suffix) {
        String ts  = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File   dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (dir == null) dir = getFilesDir();
        try { return File.createTempFile(prefix + ts, suffix, dir); }
        catch (IOException e) { Toast.makeText(this, "Cannot create file", Toast.LENGTH_SHORT).show(); return null; }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isRecording) stopRecording();
        if (audioPlayer  != null) { audioPlayer.release();   audioPlayer  = null; }
        if (mediaRecorder != null) { mediaRecorder.release(); mediaRecorder = null; }
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }
}
