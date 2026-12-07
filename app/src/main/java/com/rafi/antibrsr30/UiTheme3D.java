package com.rafi.antibrsr30;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import java.util.List;

public class UiTheme3D {

    public static final Typeface FONT_TITLE = Typeface.create("sans-serif-condensed", Typeface.BOLD);
    public static final Typeface FONT_MONO  = Typeface.create("monospace", Typeface.BOLD);
    public static final Typeface FONT_QUOTE = Typeface.create("serif", Typeface.BOLD_ITALIC);
    public static final Typeface FONT_BODY  = Typeface.create("sans-serif-medium", Typeface.NORMAL);

    public static final String[] NEON_BORDERS = {
        "#10B981", "#38BDF8", "#F59E0B", "#8B5CF6", "#EC4899", "#06B6D4"
    };

    // Clean Obsidian Glass Surfaces (High-Readability Enterprise Look — No Messy Muddy Colors!)
    public static final int[][] VIVID_CARD_FILLS = {
        { Color.parseColor("#13262F"), Color.parseColor("#0D1821") },
        { Color.parseColor("#122238"), Color.parseColor("#0C1526") },
        { Color.parseColor("#241F14"), Color.parseColor("#14120D") },
        { Color.parseColor("#1E1833"), Color.parseColor("#110E1F") },
        { Color.parseColor("#261527"), Color.parseColor("#140C17") },
        { Color.parseColor("#102630"), Color.parseColor("#0B161E") }
    };

    private static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static Drawable make3DNeonCard(Context c, int paletteIdx, int radDp, List<GradientDrawable> pulseRegistry) {
        boolean isLight = DevConfigStore.getThemeIdx(c) == 5;
        int idx = Math.abs(paletteIdx) % NEON_BORDERS.length;
        int borderCol = Color.parseColor(NEON_BORDERS[idx]);

        GradientDrawable shadow = new GradientDrawable();
        shadow.setColor(Color.parseColor(isLight ? "#CBD5E1" : "#020617"));
        shadow.setCornerRadius(dp(c, radDp));

        GradientDrawable face = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            isLight ? new int[]{ Color.parseColor("#FFFFFF"), Color.parseColor("#F8FAFC") } : VIVID_CARD_FILLS[idx]
        );
        face.setCornerRadius(dp(c, radDp));
        face.setStroke(dp(c, 1), borderCol);

        if (pulseRegistry != null && DevConfigStore.isNeonGlow(c)) {
            pulseRegistry.add(face);
        }

        LayerDrawable ld = new LayerDrawable(new Drawable[]{ shadow, face });
        ld.setLayerInset(0, 0, dp(c, 2), 0, 0);
        ld.setLayerInset(1, 0, 0, 0, dp(c, 2));

        if (Build.VERSION.SDK_INT >= 21) {
            return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#33FFFFFF")), ld, null);
        }
        return ld;
    }

    public static Drawable makeBannedRedCard(Context c, int radDp) {
        GradientDrawable shadow = new GradientDrawable();
        shadow.setColor(Color.parseColor("#450A0A"));
        shadow.setCornerRadius(dp(c, radDp));

        GradientDrawable face = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{ Color.parseColor("#991B1B"), Color.parseColor("#5C0A0A") }
        );
        face.setCornerRadius(dp(c, radDp));
        face.setStroke(dp(c, 2), Color.parseColor("#EF4444"));

        LayerDrawable ld = new LayerDrawable(new Drawable[]{ shadow, face });
        ld.setLayerInset(0, 0, dp(c, 2), 0, 0);
        ld.setLayerInset(1, 0, 0, 0, dp(c, 2));
        if (Build.VERSION.SDK_INT >= 21) {
            return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#55FF8A80")), ld, null);
        }
        return ld;
    }

    public static Drawable make3DButton(Context c, String topHex, String botHex, String rimHex, int radDp) {
        GradientDrawable depth = new GradientDrawable();
        depth.setColor(Color.parseColor("#030712"));
        depth.setCornerRadius(dp(c, radDp));

        GradientDrawable face = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ Color.parseColor(topHex), Color.parseColor(botHex) }
        );
        face.setCornerRadius(dp(c, radDp));
        face.setStroke(dp(c, 1), Color.parseColor(rimHex != null ? rimHex : "#44FFFFFF"));

        LayerDrawable ld = new LayerDrawable(new Drawable[]{ depth, face });
        ld.setLayerInset(0, 0, dp(c, 2), 0, 0);
        ld.setLayerInset(1, 0, 0, 0, dp(c, 2));

        if (Build.VERSION.SDK_INT >= 21) {
            return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#44FFFFFF")), ld, null);
        }
        return ld;
    }
}
