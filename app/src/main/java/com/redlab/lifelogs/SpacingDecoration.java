package com.redlab.lifelogs;

import android.graphics.Rect;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class SpacingDecoration extends RecyclerView.ItemDecoration {
    private final int spacingDp;
    public SpacingDecoration(int spacingDp) { this.spacingDp = spacingDp; }

    @Override
    public void getItemOffsets(@NonNull Rect out, @NonNull View view,
                               @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        int px = (int)(spacingDp * view.getContext().getResources().getDisplayMetrics().density);
        out.bottom = px;
        if (parent.getChildAdapterPosition(view) == 0) out.top = px;
    }
}
