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
        public final int presetNumber;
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
        public final int radiusDp;
        public final GradientDrawable.Orientation orientation;

        public ThemeSpec(int presetNumber, String name, boolean isLight, int bgMain, int bgBar, int cardTop, int cardBot, int accent1, int accent2, int txtPrimary, int txtSecondary, int radiusDp, GradientDrawable.Orientation orientation) {
            this.presetNumber = presetNumber;
            this.name = name;
            this.isLight = isLight;
            this.bgMain = bgMain;
            this.bgBar = bgBar;
            this.cardTop = cardTop;
            this.cardBot = cardBot;
            this.accent1 = accent1;
            this.accent2 = accent2;
            this.txtPrimary = txtPrimary;
            this.txtSecondary = txtSecondary;
            this.radiusDp = radiusDp;
            this.orientation = orientation;
        }
    }

    // 24 Base Palettes x 12 Neon Accents x 8 3D Geometries x 8 Fonts = 18,432+ Unique Presets!
    public static final String[][] BASE_PALETTES = new String[][]{
        {"Cyber Matrix 3D", "0", "#050914", "#0A1224", "#122442", "#091122", "#F8FAFC", "#94A3B8"},
        {"Emerald Hacker Vault", "0", "#03120D", "#072118", "#0E3D2E", "#061A14", "#ECFDF5", "#A7F3D0"},
        {"Royal Amethyst 3D", "0", "#0D061A", "#170C2E", "#2A1652", "#120924", "#FAF5FF", "#D8B4FE"},
        {"Solar Obsidian Gold", "0", "#120C04", "#1F1507", "#38260D", "#171005", "#FFFBEB", "#FDE68A"},
        {"Crimson Blood Core", "0", "#140509", "#240910", "#42111E", "#1A070C", "#FFF1F2", "#FECDD3"},
        {"Midnight Cobalt 3D", "0", "#040A1A", "#091533", "#122A63", "#071026", "#F0F9FF", "#BAE6FD"},
        {"Synthwave Sunset 3D", "0", "#14061C", "#220B30", "#401454", "#1A0824", "#FFF7ED", "#FED7AA"},
        {"Titanium Carbon 3D", "0", "#0A0C10", "#131720", "#212938", "#10141C", "#F8FAFC", "#94A3B8"},
        {"Neon Tokyo Night", "0", "#090418", "#130930", "#241157", "#0E0724", "#FDF4FF", "#F0ABFC"},
        {"Toxic Venom Matrix", "0", "#051205", "#0B240B", "#154215", "#081C08", "#F7FEE7", "#BEF264"},
        {"Deep Ocean Abyss", "0", "#031017", "#071E2B", "#0E3952", "#051721", "#ECFEFF", "#A5F3FC"},
        {"Electric Indigo 3D", "0", "#07071C", "#0F0F36", "#1D1D63", "#0B0B29", "#EEF2FF", "#C7D2FE"},
        {"Lava Magma Core", "0", "#140703", "#260E06", "#471B0B", "#1C0A04", "#FFF7ED", "#FDBA74"},
        {"Hologram Teal 3D", "0", "#031212", "#072424", "#0E4242", "#051C1C", "#F0FDFA", "#99F6E4"},
        {"Obsidian Velvet 3D", "0", "#0C0812", "#171024", "#2B1D42", "#120C1C", "#FAF5FF", "#E9D5FF"},
        {"Phantom Stealth Dark", "0", "#07090D", "#0E131C", "#192233", "#0B0F17", "#F1F5F9", "#94A3B8"},
        {"Arctic Frost 3D (Light)", "1", "#EAF2FA", "#FFFFFF", "#FFFFFF", "#DCE8F5", "#0F172A", "#475569"},
        {"Daylight Sapphire (Light)", "1", "#EFEAFF", "#FFFFFF", "#FFFFFF", "#E3DAFF", "#1E1B4B", "#4C1D95"},
        {"Mint Breeze 3D (Light)", "1", "#E6F7F1", "#FFFFFF", "#FFFFFF", "#D4EFE5", "#064E3B", "#047857"},
        {"Champagne Pearl (Light)", "1", "#FBF5EA", "#FFFFFF", "#FFFFFF", "#F5E9D3", "#451A03", "#92400E"},
        {"Rose Quartz 3D (Light)", "1", "#FCEEF4", "#FFFFFF", "#FFFFFF", "#F8DCE8", "#500724", "#9D174D"},
        {"Sky Horizon 3D (Light)", "1", "#E8F5FE", "#FFFFFF", "#FFFFFF", "#D6ECFC", "#0C4A6E", "#0369A1"},
        {"Lavender Mist (Light)", "1", "#F4EFFC", "#FFFFFF", "#FFFFFF", "#E7DDF9", "#3B0764", "#6B21A8"},
        {"Crystal Silver (Light)", "1", "#EEF1F5", "#FFFFFF", "#FFFFFF", "#E1E6ED", "#111827", "#374151"}
    };

    public static final String[][] ACCENT_PAIRS = new String[][]{
        {"#00E5FF", "#10B981"}, {"#00FF9D", "#00E5FF"}, {"#A855F7", "#EC4899"},
        {"#F59E0B", "#EF4444"}, {"#38BDF8", "#818CF8"}, {"#22D3EE", "#A3E635"},
        {"#FB7185", "#F59E0B"}, {"#34D399", "#3B82F6"}, {"#E879F9", "#38BDF8"},
        {"#FBBF24", "#10B981"}, {"#F43F5E", "#A855F7"}, {"#06B6D4", "#6366F1"}
    };

    public static final int[] CARD_RADII = new int[]{12, 14, 16, 18, 20, 22, 15, 17};

    public static final GradientDrawable.Orientation[] ORIENTATIONS = new GradientDrawable.Orientation[]{
        GradientDrawable.Orientation.TL_BR,
        GradientDrawable.Orientation.TR_BL,
        GradientDrawable.Orientation.TOP_BOTTOM,
        GradientDrawable.Orientation.LEFT_RIGHT
    };

    public static final String[] FONT_NAMES = new String[]{
        "Sans Condensed Bold (Pro)",
        "Geometric Modern Sans",
        "Cyber Hacker Monospace",
        "Classic Crisp Sans",
        "Editorial Serif Bold",
        "Clean Tech Medium",
        "Condensed Italic Pulse",
        "Bold Display Sans"
    };

    public static int getTotalPresetCount() {
        return BASE_PALETTES.length * ACCENT_PAIRS.length * CARD_RADII.length * FONT_NAMES.length; // 18,432 presets
    }

    public static Typeface getFontTypeface(int idx) {
        switch (Math.abs(idx) % FONT_NAMES.length) {
            case 0: return Typeface.create("sans-serif-condensed", Typeface.BOLD);
            case 1: return Typeface.create("sans-serif-medium", Typeface.NORMAL);
            case 2: return Typeface.MONOSPACE;
            case 3: return Typeface.SANS_SERIF;
            case 4: return Typeface.SERIF;
            case 5: return Typeface.create("sans-serif-light", Typeface.BOLD);
            case 6: return Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC);
            default: return Typeface.create("sans-serif-black", Typeface.NORMAL);
        }
    }

    public static ThemeSpec getActiveTheme(Context c) {
        checkAndAutoMorphIfDue(c);
        int seed = Math.abs(ConfigStore.getThemeSeed(c));
        int total = getTotalPresetCount();
        int presetNum = (seed % total) + 1;

        String[] bp = BASE_PALETTES[seed % BASE_PALETTES.length];
        String[] ap = ACCENT_PAIRS[(seed / BASE_PALETTES.length) % ACCENT_PAIRS.length];
        int rad = CARD_RADII[(seed / (BASE_PALETTES.length * ACCENT_PAIRS.length)) % CARD_RADII.length];
        GradientDrawable.Orientation ori = ORIENTATIONS[(seed / 7) % ORIENTATIONS.length];

        boolean isLight = "1".equals(bp[1]);
        int acc1 = Color.parseColor(ap[0]);
        int acc2 = Color.parseColor(ap[1]);
        if (isLight) {
            // Keep light-mode accents crisp and readable
            acc1 = darkenForLight(acc1);
            acc2 = darkenForLight(acc2);
        }

        return new ThemeSpec(
            presetNum,
            "#" + presetNum + " " + bp[0],
            isLight,
            Color.parseColor(bp[2]),
            Color.parseColor(bp[3]),
            Color.parseColor(bp[4]),
            Color.parseColor(bp[5]),
            acc1,
            acc2,
            Color.parseColor(bp[6]),
            Color.parseColor(bp[7]),
            rad,
            ori
        );
    }

    private static int darkenForLight(int col) {
        float[] hsv = new float[3];
        Color.colorToHSV(col, hsv);
        hsv[1] = Math.min(1f, hsv[1] * 1.15f);
        hsv[2] = Math.min(0.72f, hsv[2]);
        return Color.HSVToColor(hsv);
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
        int nextSeed = r.nextInt(getTotalPresetCount());
        int nextFont = r.nextInt(FONT_NAMES.length);
        ConfigStore.setThemeSeed(c, nextSeed);
        ConfigStore.setFontIndex(c, nextFont);
        ConfigStore.setLastMorphMs(c, System.currentTimeMillis());
        return getActiveTheme(c);
    }

    public static String getRemainingMorphMinutesText(Context c) {
        if (!ConfigStore.isAutoMorph30Min(c)) return "OFF";
        long elapsed = System.currentTimeMillis() - ConfigStore.getLastMorphMs(c);
        long remMs = Math.max(0L, MORPH_INTERVAL_MS - elapsed);
        long mins = (remMs / 60000L) + 1;
        return mins + "m পর অটো-চেঞ্জ";
    }

    public static GradientDrawable make3DCard(int topCol, int botCol, int strokeCol, int radiusDp, float density) {
        return make3DCardOriented(topCol, botCol, strokeCol, radiusDp, density, GradientDrawable.Orientation.TL_BR);
    }

    public static GradientDrawable make3DCardOriented(int topCol, int botCol, int strokeCol, int radiusDp, float density, GradientDrawable.Orientation ori) {
        GradientDrawable gd = new GradientDrawable(ori, new int[]{topCol, botCol});
        gd.setCornerRadius(radiusDp * density);
        gd.setStroke(Math.max(2, Math.round(1.8f * density)), strokeCol);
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

    // Vivid 3D DJ Corner Lighting that pulses, breathes, and cycles neon colors!
    public static ValueAnimator attachOptionalDjCornerGlow(final View cornerView, final boolean enabled) {
        if (cornerView == null) return null;
        if (!enabled) {
            cornerView.setVisibility(View.GONE);
            return null;
        }
        cornerView.setVisibility(View.VISIBLE);
        final int[] palette = new int[]{
            Color.parseColor("#00E5FF"),
            Color.parseColor("#00FF9D"),
            Color.parseColor("#A855F7"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#FF1744"),
            Color.parseColor("#38BDF8")
        };
        final GradientDrawable border = new GradientDrawable();
        border.setColor(Color.TRANSPARENT);
        border.setCornerRadius(26f);
        border.setStroke(9, palette[0]);
        cornerView.setBackground(border);

        ValueAnimator anim = ValueAnimator.ofFloat(0f, palette.length);
        anim.setDuration(3000);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.addUpdateListener(a -> {
            float v = (float) a.getAnimatedValue();
            int i1 = ((int) v) % palette.length;
            int i2 = (i1 + 1) % palette.length;
            float f = v - (int) v;
            int r = (int) (Color.red(palette[i1]) * (1 - f) + Color.red(palette[i2]) * f);
            int g = (int) (Color.green(palette[i1]) * (1 - f) + Color.green(palette[i2]) * f);
            int b = (int) (Color.blue(palette[i1]) * (1 - f) + Color.blue(palette[i2]) * f);
            // Breathing DJ pulse width & alpha (জ্বলবে নিভবে)
            float pulse = (float) Math.sin(v * Math.PI * 2.0);
            int strokeW = 7 + Math.round(4f * Math.abs(pulse));
            border.setStroke(strokeW, Color.rgb(r, g, b));
            cornerView.setAlpha(0.55f + 0.45f * Math.abs(pulse));
        });
        anim.start();
        return anim;
    }
}
