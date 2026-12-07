package com.rafi.browser40;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.Random;

public class ThemeMorphEngine {

    public static final long MORPH_INTERVAL_MS = 30L * 60L * 1000L; // 30 minutes

    public static class ThemeSpec {
        public final String name;
        public final boolean isLight;
        public final int bgMain;
        public final int bgBar;
        public final int cardTop;
        public final int cardBot;
        public final int accent1;
        public final int accent2;
        public final int txtPrimary;
        public final int txtSecondary;

        public ThemeSpec(String name, boolean isLight, String bgMain, String bgBar, String cardTop, String cardBot, String accent1, String accent2, String txtPrimary, String txtSecondary) {
            this.name = name;
            this.isLight = isLight;
            this.bgMain = Color.parseColor(bgMain);
            this.bgBar = Color.parseColor(bgBar);
            this.cardTop = Color.parseColor(cardTop);
            this.cardBot = Color.parseColor(cardBot);
            this.accent1 = Color.parseColor(accent1);
            this.accent2 = Color.parseColor(accent2);
            this.txtPrimary = Color.parseColor(txtPrimary);
            this.txtSecondary = Color.parseColor(txtSecondary);
        }
    }

    public static final ThemeSpec[] THEMES = new ThemeSpec[]{
        new ThemeSpec("1. Cyber Matrix 3D (Hacker Dark)", false, "#060A14", "#0B1222", "#13223D", "#0A1120", "#00E5FF", "#10B981", "#F8FAFC", "#94A3B8"),
        new ThemeSpec("2. Emerald Vault 3D", false, "#04120E", "#081F18", "#0F382C", "#081C16", "#10B981", "#34D399", "#ECFDF5", "#A7F3D0"),
        new ThemeSpec("3. Royal Amethyst Neon", false, "#0E071B", "#180D2E", "#28164A", "#140A26", "#C084FC", "#F472B6", "#FAF5FF", "#D8B4FE"),
        new ThemeSpec("4. Solar Gold Obsidian", false, "#110D05", "#1C1609", "#33260F", "#1A1307", "#F59E0B", "#FBBF24", "#FFFBEB", "#FDE68A"),
        new ThemeSpec("5. Crimson Hacker Core", false, "#13060A", "#210A11", "#3B121E", "#1C080E", "#FB7185", "#F43F5E", "#FFF1F2", "#FECDD3"),
        new ThemeSpec("6. Arctic Frost 3D (Clean Light)", true, "#EEF4FA", "#FFFFFF", "#FFFFFF", "#E2ECF5", "#0284C7", "#059669", "#0F172A", "#475569"),
        new ThemeSpec("7. Daylight Sapphire (Modern Light)", true, "#F3F0FF", "#FFFFFF", "#FFFFFF", "#EAE4FF", "#7C3AED", "#2563EB", "#1E1B4B", "#4C1D95"),
        new ThemeSpec("8. Midnight Cobalt 3D", false, "#050B1A", "#0A1530", "#132857", "#09132B", "#38BDF8", "#818CF8", "#F0F9FF", "#BAE6FD"),
        new ThemeSpec("9. Synthwave Sunset 3D", false, "#12071A", "#1E0C2B", "#381447", "#1A0924", "#F43F5E", "#F59E0B", "#FFF7ED", "#FED7AA"),
        new ThemeSpec("10. Titanium Carbon Pro", false, "#0B0D10", "#14181F", "#202733", "#12161C", "#22D3EE", "#A3E635", "#F8FAFC", "#94A3B8")
    };

    public static final String[] FONT_NAMES = new String[]{
        "Sans Condensed Bold (Pro)",
        "Geometric Modern Sans",
        "Cyber Hacker Monospace",
        "Classic Crisp Sans",
        "Editorial Serif Bold",
        "Clean Tech Medium"
    };

    public static Typeface getFontTypeface(int idx) {
        switch (Math.abs(idx) % FONT_NAMES.length) {
            case 0: return Typeface.create("sans-serif-condensed", Typeface.BOLD);
            case 1: return Typeface.create("sans-serif-medium", Typeface.NORMAL);
            case 2: return Typeface.MONOSPACE;
            case 3: return Typeface.SANS_SERIF;
            case 4: return Typeface.SERIF;
            default: return Typeface.create("sans-serif-light", Typeface.BOLD);
        }
    }

    public static ThemeSpec getActiveTheme(Context c) {
        checkAndAutoMorphIfDue(c);
        int idx = ConfigStore.getThemeIndex(c);
        return THEMES[Math.abs(idx) % THEMES.length];
    }

    public static boolean checkAndAutoMorphIfDue(Context c) {
        if (!ConfigStore.isAutoMorph30Min(c)) return false;
        long now = System.currentTimeMillis();
        long last = ConfigStore.getLastMorphMs(c);
        if (last == 0L) {
            ConfigStore.setLastMorphMs(c, now);
            return false;
        }
        if (now - last >= MORPH_INTERVAL_MS) {
            morphNow(c);
            return true;
        }
        return false;
    }

    public static ThemeSpec morphNow(Context c) {
        Random r = new Random();
        int curT = ConfigStore.getThemeIndex(c);
        int nextT = (curT + 1 + r.nextInt(THEMES.length - 1)) % THEMES.length;
        int curF = ConfigStore.getFontIndex(c);
        int nextF = (curF + 1 + r.nextInt(FONT_NAMES.length - 1)) % FONT_NAMES.length;
        ConfigStore.setThemeIndex(c, nextT);
        ConfigStore.setFontIndex(c, nextF);
        ConfigStore.setLastMorphMs(c, System.currentTimeMillis());
        return THEMES[nextT];
    }

    public static String getRemainingMorphMinutesText(Context c) {
        if (!ConfigStore.isAutoMorph30Min(c)) return "OFF";
        long elapsed = System.currentTimeMillis() - ConfigStore.getLastMorphMs(c);
        long remMs = Math.max(0L, MORPH_INTERVAL_MS - elapsed);
        long mins = (remMs / 60000L) + 1;
        return mins + "m পর অটো-চেঞ্জ";
    }

    public static GradientDrawable make3DCard(int topCol, int botCol, int strokeCol, int radiusDp, float density) {
        GradientDrawable gd = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{topCol, botCol}
        );
        gd.setCornerRadius(radiusDp * density);
        gd.setStroke(Math.max(2, Math.round(1.5f * density)), strokeCol);
        return gd;
    }

    public static void applyFontRecursive(View root, Typeface tf) {
        if (root == null || tf == null) return;
        if (root instanceof TextView) {
            TextView tv = (TextView) root;
            int style = tv.getTypeface() != null ? tv.getTypeface().getStyle() : Typeface.NORMAL;
            tv.setTypeface(tf, style);
        } else if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyFontRecursive(vg.getChildAt(i), tf);
            }
        }
    }

    public static ValueAnimator attachOptionalDjCornerGlow(final View cornerView, final boolean enabled) {
        if (cornerView == null) return null;
        if (!enabled) {
            cornerView.setVisibility(View.GONE);
            return null;
        }
        cornerView.setVisibility(View.VISIBLE);
        final int[] palette = new int[]{
            Color.parseColor("#00E5FF"),
            Color.parseColor("#10B981"),
            Color.parseColor("#A855F7"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#F43F5E")
        };
        final GradientDrawable border = new GradientDrawable();
        border.setColor(Color.TRANSPARENT);
        border.setCornerRadius(24f);
        border.setStroke(7, palette[0]);
        cornerView.setBackground(border);

        ValueAnimator anim = ValueAnimator.ofFloat(0f, palette.length);
        anim.setDuration(4200);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.addUpdateListener(a -> {
            float v = (float) a.getAnimatedValue();
            int i1 = ((int) v) % palette.length;
            int i2 = (i1 + 1) % palette.length;
            float f = v - (int) v;
            int r = (int) (Color.red(palette[i1]) * (1 - f) + Color.red(palette[i2]) * f);
            int g = (int) (Color.green(palette[i1]) * (1 - f) + Color.green(palette[i2]) * f);
            int b = (int) (Color.blue(palette[i1]) * (1 - f) + Color.blue(palette[i2]) * f);
            border.setStroke(7, Color.rgb(r, g, b));
        });
        anim.start();
        return anim;
    }
}
