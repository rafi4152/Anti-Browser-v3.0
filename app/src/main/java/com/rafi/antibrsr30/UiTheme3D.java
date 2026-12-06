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
        "#00FF9D", "#00E5FF", "#FFD600", "#FF2E93", "#C084FC", "#FF6B00"
    };

    // 90% Vivid Luminous Jewel-Glass 3-Stop Fills (Bright, Rich, High Contrast, Zero Dimness!)
    public static final int[][] VIVID_CARD_FILLS = {
        { Color.parseColor("#0D8A66"), Color.parseColor("#084D3D"), Color.parseColor("#052924") }, // Electric Emerald
        { Color.parseColor("#0B6EC4"), Color.parseColor("#083E73"), Color.parseColor("#051F3D") }, // Cyber Cyan-Blue
        { Color.parseColor("#B57407"), Color.parseColor("#6B4205"), Color.parseColor("#331F04") }, // Royal Gold
        { Color.parseColor("#B3176C"), Color.parseColor("#660E42"), Color.parseColor("#300721") }, // Neon Magenta
        { Color.parseColor("#7C22CC"), Color.parseColor("#47157A"), Color.parseColor("#220A3D") }, // Ultra Violet
        { Color.parseColor("#0A8A9E"), Color.parseColor("#074E5E"), Color.parseColor("#042630") }  // Neon Aqua
    };

    private static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    // True 3D Beveled Glowing Card (Bottom 3D depth lip + 90% vivid 3-stop gradient + 2.5dp bright neon border!)
    public static Drawable make3DNeonCard(Context c, int paletteIdx, int radDp, List<GradientDrawable> pulseRegistry) {
        boolean isLight = DevConfigStore.getThemeIdx(c) == 5;
        int idx = Math.abs(paletteIdx) % NEON_BORDERS.length;
        int borderCol = Color.parseColor(NEON_BORDERS[idx]);

        GradientDrawable shadow = new GradientDrawable();
        shadow.setColor(Color.parseColor(isLight ? "#CBD5E1" : "#020617"));
        shadow.setCornerRadius(dp(c, radDp));

        GradientDrawable face = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            isLight ? new int[]{ Color.parseColor("#FFFFFF"), Color.parseColor("#F1F5F9") } : VIVID_CARD_FILLS[idx]
        );
        face.setCornerRadius(dp(c, radDp));
        face.setStroke(dp(c, 2), borderCol);

        if (pulseRegistry != null && DevConfigStore.isNeonGlow(c)) {
            pulseRegistry.add(face);
        }

        LayerDrawable ld = new LayerDrawable(new Drawable[]{ shadow, face });
        ld.setLayerInset(0, 0, dp(c, 3), 0, 0);
        ld.setLayerInset(1, 0, 0, 0, dp(c, 3));

        if (Build.VERSION.SDK_INT >= 21) {
            return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#55FFFFFF")), ld, null);
        }
        return ld;
    }

    // 100% ALL-RED BANNED/SUSPENDED CARD (Unmistakable Bright Crimson Warning!)
    public static Drawable makeBannedRedCard(Context c, int radDp) {
        GradientDrawable shadow = new GradientDrawable();
        shadow.setColor(Color.parseColor("#450A0A"));
        shadow.setCornerRadius(dp(c, radDp));

        GradientDrawable face = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{ Color.parseColor("#DC2626"), Color.parseColor("#991B1B"), Color.parseColor("#5C0A0A") }
        );
        face.setCornerRadius(dp(c, radDp));
        face.setStroke(dp(c, 3), Color.parseColor("#FF1744"));

        LayerDrawable ld = new LayerDrawable(new Drawable[]{ shadow, face });
        ld.setLayerInset(0, 0, dp(c, 3), 0, 0);
        ld.setLayerInset(1, 0, 0, 0, dp(c, 3));
        if (Build.VERSION.SDK_INT >= 21) {
            return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#66FF8A80")), ld, null);
        }
        return ld;
    }

    // True Tactile 3D Button with bottom bevel lip + luminous top-to-bottom gradient + crisp glow rim!
    public static Drawable make3DButton(Context c, String topHex, String botHex, String rimHex, int radDp) {
        GradientDrawable depth = new GradientDrawable();
        depth.setColor(Color.parseColor("#040812"));
        depth.setCornerRadius(dp(c, radDp));

        GradientDrawable face = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ Color.parseColor(topHex), Color.parseColor(botHex) }
        );
        face.setCornerRadius(dp(c, radDp));
        face.setStroke(dp(c, 2), Color.parseColor(rimHex != null ? rimHex : "#88FFFFFF"));

        LayerDrawable ld = new LayerDrawable(new Drawable[]{ depth, face });
        ld.setLayerInset(0, 0, dp(c, 3), 0, 0);
        ld.setLayerInset(1, 0, 0, 0, dp(c, 3));

        if (Build.VERSION.SDK_INT >= 21) {
            return new RippleDrawable(ColorStateList.valueOf(Color.parseColor("#66FFFFFF")), ld, null);
        }
        return ld;
    }
}
