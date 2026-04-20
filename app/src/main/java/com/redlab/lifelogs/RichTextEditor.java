package com.redlab.lifelogs;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BulletSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.UnderlineSpan;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;

/**
 * A compound view that pairs a rich EditText with a formatting toolbar.
 *
 * Supported formats:
 *   Bold · Italic · Underline · Strikethrough
 *   H1 (large) · H2 (medium) · Bullet list
 *   Clear formatting
 *
 * Usage in XML:
 *   <com.redlab.lifelogs.RichTextEditor
 *       android:id="@+id/richEditor"
 *       android:layout_width="match_parent"
 *       android:layout_height="wrap_content" />
 *
 * In Java:
 *   String html = richEditor.getHtml();
 *   richEditor.setHtml(html);
 */
public class RichTextEditor extends LinearLayout {

    private EditText etContent;

    public RichTextEditor(Context ctx) { super(ctx); init(ctx); }
    public RichTextEditor(Context ctx, AttributeSet a) { super(ctx, a); init(ctx); }
    public RichTextEditor(Context ctx, AttributeSet a, int def) { super(ctx, a, def); init(ctx); }

    private void init(Context ctx) {
        setOrientation(VERTICAL);
        LayoutInflater.from(ctx).inflate(R.layout.view_rich_editor, this, true);

        etContent = findViewById(R.id.etRichContent);

        // Formatting buttons
        wireBtn(R.id.btnBold,          () -> toggleSpan(new StyleSpan(Typeface.BOLD),          StyleSpan.class,          Typeface.BOLD));
        wireBtn(R.id.btnItalic,        () -> toggleSpan(new StyleSpan(Typeface.ITALIC),        StyleSpan.class,          Typeface.ITALIC));
        wireBtn(R.id.btnUnderline,     () -> toggleSpan(new UnderlineSpan(),                   UnderlineSpan.class,      -1));
        wireBtn(R.id.btnStrike,        () -> toggleSpan(new StrikethroughSpan(),               StrikethroughSpan.class,  -1));
        wireBtn(R.id.btnH1,            () -> applySize(1.6f));
        wireBtn(R.id.btnH2,            () -> applySize(1.3f));
        wireBtn(R.id.btnBullet,        this::insertBullet);
        wireBtn(R.id.btnClearFormat,   this::clearFormatting);
    }

    private void wireBtn(int id, Runnable action) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(btn -> action.run());
    }

    // ─── Span helpers ────────────────────────────────────────────────────────

    /**
     * Toggles a character-level span on the current selection.
     * styleInt is used only for StyleSpan to distinguish BOLD vs ITALIC.
     */
    private <T> void toggleSpan(Object newSpan, Class<T> spanClass, int styleInt) {
        Spannable text = etContent.getText();
        if (text == null) return;
        int start = etContent.getSelectionStart();
        int end   = etContent.getSelectionEnd();
        if (start == end) return; // no selection

        T[] existing = text.getSpans(start, end, spanClass);
        boolean hasSpan = false;
        for (T s : existing) {
            if (spanClass == StyleSpan.class && styleInt != -1) {
                if (((StyleSpan) s).getStyle() == styleInt) { hasSpan = true; break; }
            } else {
                hasSpan = true; break;
            }
        }

        if (hasSpan) {
            for (T s : existing) {
                if (spanClass == StyleSpan.class && styleInt != -1) {
                    if (((StyleSpan) s).getStyle() != styleInt) continue;
                }
                text.removeSpan(s);
            }
        } else {
            text.setSpan(newSpan, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    /** Applies a relative font size to the selection. */
    private void applySize(float relSize) {
        Spannable text = etContent.getText();
        if (text == null) return;
        int start = etContent.getSelectionStart();
        int end   = etContent.getSelectionEnd();
        if (start == end) return;

        // Remove existing size spans in range first
        RelativeSizeSpan[] existing = text.getSpans(start, end, RelativeSizeSpan.class);
        for (RelativeSizeSpan s : existing) text.removeSpan(s);

        text.setSpan(new RelativeSizeSpan(relSize), start, end,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    /** Inserts a bullet point at the start of the current line. */
    private void insertBullet() {
        Spannable text = etContent.getText();
        if (text == null) return;
        int start = etContent.getSelectionStart();
        int end   = etContent.getSelectionEnd();

        // Find line boundaries
        String s   = text.toString();
        int lineStart = s.lastIndexOf('\n', start - 1) + 1;
        int lineEnd   = s.indexOf('\n', end);
        if (lineEnd == -1) lineEnd = s.length();

        text.setSpan(new BulletSpan(20),
            lineStart, lineEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    /** Removes all rich-text spans from the selection. */
    private void clearFormatting() {
        Spannable text = etContent.getText();
        if (text == null) return;
        int start = etContent.getSelectionStart();
        int end   = etContent.getSelectionEnd();
        if (start == end) return;

        Class<?>[] spanTypes = {
            StyleSpan.class, UnderlineSpan.class, StrikethroughSpan.class,
            RelativeSizeSpan.class, BulletSpan.class
        };
        for (Class<?> type : spanTypes) {
            Object[] spans = text.getSpans(start, end, type);
            for (Object span : spans) text.removeSpan(span);
        }
    }

    // ─── Public API ──────────────────────────────────────────────────────────

    /** Returns the EditText's CharSequence (with spans). Store with getText().toString()
     *  for plain text, or use getSpanned() to preserve formatting. */
    public Spannable getSpanned() {
        return etContent.getText();
    }

    /** Plain-text content (no spans). */
    public String getPlainText() {
        return etContent.getText() != null ? etContent.getText().toString() : "";
    }

    /** Set plain text content. */
    public void setText(CharSequence text) {
        etContent.setText(text);
        if (text != null) etContent.setSelection(text.length());
    }

    /** Set hint text. */
    public void setHint(String hint) {
        etContent.setHint(hint);
    }

    /** Returns the underlying EditText for cursor or advanced manipulation. */
    public EditText getEditText() { return etContent; }

    /** HTML-like serialisation — stores spans as simple marker tags.
     *  Full HTML round-trip would require Html.toHtml / Html.fromHtml;
     *  this keeps compatibility with our plain-text DB column. */
    public String getHtml() {
        return android.text.Html.toHtml(
            etContent.getText(), android.text.Html.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE);
    }

    public void setHtml(String html) {
        if (html == null || html.isEmpty()) return;
        SpannableStringBuilder ssb = new SpannableStringBuilder(
            android.text.Html.fromHtml(html, android.text.Html.FROM_HTML_MODE_COMPACT));
        etContent.setText(ssb);
        etContent.setSelection(ssb.length());
    }
}
