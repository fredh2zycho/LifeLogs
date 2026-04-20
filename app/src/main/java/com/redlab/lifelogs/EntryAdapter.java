package com.redlab.lifelogs;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class EntryAdapter extends RecyclerView.Adapter<EntryAdapter.EntryVH> {

    public interface OnClick     { void onClick(LifeEntry e); }
    public interface OnLongClick { void onLongClick(LifeEntry e); }

    private final List<LifeEntry> items;
    private final OnClick         click;
    private final OnLongClick     longClick;

    public EntryAdapter(List<LifeEntry> items, OnClick click, OnLongClick longClick) {
        this.items     = items;
        this.click     = click;
        this.longClick = longClick;
    }

    @NonNull @Override
    public EntryVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new EntryVH(LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_entry, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull EntryVH h, int pos) {
        h.bind(items.get(pos), click, longClick);
    }

    @Override public int getItemCount() { return items.size(); }

    // ─── ViewHolder ──────────────────────────────────────────────────────────

    static class EntryVH extends RecyclerView.ViewHolder {
        TextView  tvTitle, tvDate, tvMood, tvSnippet, tvMediaBadge, tvLockBadge;
        ImageView ivThumb;

        EntryVH(@NonNull View v) {
            super(v);
            tvTitle      = v.findViewById(R.id.tvTitle);
            tvDate       = v.findViewById(R.id.tvDate);
            tvMood       = v.findViewById(R.id.tvMood);
            tvSnippet    = v.findViewById(R.id.tvSnippet);
            tvMediaBadge = v.findViewById(R.id.tvMediaBadge);
            tvLockBadge  = v.findViewById(R.id.tvLockBadge);
            ivThumb      = v.findViewById(R.id.ivThumb);
        }

        void bind(LifeEntry e, OnClick click, OnLongClick longClick) {
            tvTitle.setText(e.getTitle() != null ? e.getTitle() : e.getDate());
            tvDate.setText(e.getDate());
            tvMood.setText(e.getMood() != null ? e.getMood() : "");

            // Body snippet — hidden for locked entries
            if (e.isLocked()) {
                tvSnippet.setVisibility(View.VISIBLE);
                tvSnippet.setText("🔒 Content locked");
            } else {
                String body = e.getBody();
                if (body != null && !body.isEmpty()) {
                    tvSnippet.setVisibility(View.VISIBLE);
                    tvSnippet.setText(body.length() > 120 ? body.substring(0, 120) + "…" : body);
                } else {
                    tvSnippet.setVisibility(View.GONE);
                }
            }

            // Lock badge
            tvLockBadge.setVisibility(e.isLocked() ? View.VISIBLE : View.GONE);

            // Media badge
            StringBuilder badge = new StringBuilder();
            if (!e.isLocked()) {
                if (e.getImagePath() != null && !e.getImagePath().isEmpty()) badge.append("📷 ");
                if (e.getAudioPath() != null && !e.getAudioPath().isEmpty()) badge.append("🎵 ");
                if (e.getVideoPath() != null && !e.getVideoPath().isEmpty()) badge.append("🎬 ");
            }
            if (badge.length() > 0) {
                tvMediaBadge.setVisibility(View.VISIBLE);
                tvMediaBadge.setText(badge.toString().trim());
            } else {
                tvMediaBadge.setVisibility(View.GONE);
            }

            // Thumbnail — hide for locked entries
            if (!e.isLocked() && e.getImagePath() != null && !e.getImagePath().isEmpty()) {
                File f = new File(e.getImagePath());
                if (f.exists()) {
                    ivThumb.setVisibility(View.VISIBLE);
                    ivThumb.setImageURI(Uri.fromFile(f));
                } else {
                    ivThumb.setVisibility(View.GONE);
                }
            } else {
                ivThumb.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> click.onClick(e));
            itemView.setOnLongClickListener(v -> { longClick.onLongClick(e); return true; });
        }
    }
}
