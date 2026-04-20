package com.redlab.lifelogs;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.biometric.BiometricPrompt;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.IOException;

/**
 * Shows full entry content.
 * If entry.isLocked() == true, a biometric prompt is shown first.
 * Content is hidden behind a lock screen until auth succeeds.
 */
public class EntryDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ENTRY_ID = "entry_id";

    private DatabaseHelper db;
    private LifeEntry      entry;
    private MediaPlayer    audioPlayer;

    // Views
    private View          contentView;   // the actual entry content group
    private View          lockView;      // the "locked" placeholder
    private TextView      tvTitle, tvDate, tvMood, tvBody;
    private ImageView     ivImage;
    private VideoView     videoView;
    private MaterialButton btnPlayAudio;
    private View          audioCard, mediaCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entry_detail);

        db = DatabaseHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        bindViews();

        long id = getIntent().getLongExtra(EXTRA_ENTRY_ID, -1);
        if (id == -1) { finish(); return; }

        entry = db.getEntry(id);
        if (entry == null) { finish(); return; }

        if (entry.isLocked()) {
            showLockScreen();
            triggerBiometric();
        } else {
            showContent();
        }
    }

    // ─── View binding ────────────────────────────────────────────────────────

    private void bindViews() {
        contentView   = findViewById(R.id.contentScroll);
        lockView      = findViewById(R.id.lockScreen);
        tvTitle       = findViewById(R.id.tvTitle);
        tvDate        = findViewById(R.id.tvDate);
        tvMood        = findViewById(R.id.tvMood);
        tvBody        = findViewById(R.id.tvBody);
        ivImage       = findViewById(R.id.ivImage);
        videoView     = findViewById(R.id.videoView);
        btnPlayAudio  = findViewById(R.id.btnPlayAudio);
        audioCard     = findViewById(R.id.audioCard);
        mediaCard     = findViewById(R.id.mediaCard);

        // Lock screen retry button
        MaterialButton btnRetry = findViewById(R.id.btnRetryBiometric);
        if (btnRetry != null) btnRetry.setOnClickListener(v -> triggerBiometric());
    }

    // ─── Lock / Unlock UI ────────────────────────────────────────────────────

    private void showLockScreen() {
        lockView.setVisibility(View.VISIBLE);
        contentView.setVisibility(View.GONE);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("🔒 Locked Entry");
    }

    private void showContent() {
        lockView.setVisibility(View.GONE);
        contentView.setVisibility(View.VISIBLE);
        populateViews();
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(entry.getDate());
    }

    // ─── Biometric ───────────────────────────────────────────────────────────

    private void triggerBiometric() {
        if (!BiometricHelper.isAvailable(this)) {
            Toast.makeText(this,
                "No biometric/PIN set up on this device. Please secure your device first.",
                Toast.LENGTH_LONG).show();
            return;
        }

        BiometricHelper.authenticate(
            this,
            getString(R.string.biometric_prompt_title),
            getString(R.string.biometric_prompt_subtitle),
            new BiometricHelper.AuthCallback() {
                @Override public void onSuccess() {
                    showContent();
                }
                @Override public void onFailure(String reason) {
                    // Prompt remains open after a single failure — nothing to do here
                }
                @Override public void onError(int errorCode, String message) {
                    if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON
                     || errorCode == BiometricPrompt.ERROR_USER_CANCELED) {
                        finish(); // user cancelled → close detail
                    } else {
                        Toast.makeText(EntryDetailActivity.this,
                            "Auth error: " + message, Toast.LENGTH_SHORT).show();
                    }
                }
            }
        );
    }

    // ─── Populate content ────────────────────────────────────────────────────

    private void populateViews() {
        tvTitle.setText(entry.getTitle() != null ? entry.getTitle() : "");
        tvDate.setText(entry.getDate());
        tvMood.setText(entry.getMood() != null ? entry.getMood() : "😊");
        // Body may be HTML (rich text) or plain text
        String body = entry.getBody();
        if (body != null && body.startsWith("<")) {
            tvBody.setText(android.text.Html.fromHtml(body,
                android.text.Html.FROM_HTML_MODE_COMPACT));
        } else {
            tvBody.setText(body != null ? body : "");
        }
        FontManager.apply(this, getWindow().getDecorView());

        // Image
        if (entry.getImagePath() != null && !entry.getImagePath().isEmpty()) {
            mediaCard.setVisibility(View.VISIBLE);
            ivImage.setVisibility(View.VISIBLE);
            videoView.setVisibility(View.GONE);
            ivImage.setImageURI(Uri.fromFile(new File(entry.getImagePath())));
        }

        // Video
        if (entry.getVideoPath() != null && !entry.getVideoPath().isEmpty()) {
            mediaCard.setVisibility(View.VISIBLE);
            videoView.setVisibility(View.VISIBLE);
            ivImage.setVisibility(View.GONE);
            videoView.setVideoPath(entry.getVideoPath());
            videoView.setOnPreparedListener(mp -> mp.setLooping(false));
            videoView.start();
        }

        // Audio
        if (entry.getAudioPath() != null && !entry.getAudioPath().isEmpty()) {
            audioCard.setVisibility(View.VISIBLE);
            btnPlayAudio.setOnClickListener(v -> toggleAudio());
        }
    }

    private void toggleAudio() {
        if (audioPlayer != null && audioPlayer.isPlaying()) {
            audioPlayer.pause();
            btnPlayAudio.setText("▶ Play Audio");
            return;
        }
        if (audioPlayer == null) {
            audioPlayer = new MediaPlayer();
            try {
                audioPlayer.setDataSource(entry.getAudioPath());
                audioPlayer.prepare();
                audioPlayer.setOnCompletionListener(mp -> {
                    btnPlayAudio.setText("▶ Play Audio");
                    audioPlayer.release();
                    audioPlayer = null;
                });
            } catch (IOException e) {
                Toast.makeText(this, "Cannot play audio", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        audioPlayer.start();
        btnPlayAudio.setText("⏸ Pause");
    }

    // ─── Menu ────────────────────────────────────────────────────────────────

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_edit) {
            // Only allow editing if unlocked (content visible)
            if (contentView.getVisibility() == View.VISIBLE) {
                Intent i = new Intent(this, NewEntryActivity.class);
                i.putExtra(NewEntryActivity.EXTRA_ENTRY_ID, entry.getId());
                startActivity(i);
                finish();
            } else {
                Toast.makeText(this, "Unlock entry first to edit", Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (audioPlayer != null) { audioPlayer.release(); audioPlayer = null; }
    }
}
