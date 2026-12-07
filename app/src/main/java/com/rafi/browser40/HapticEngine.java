package com.rafi.browser40;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.HapticFeedbackConstants;
import android.view.View;

public class HapticEngine {
    public static final int PATTERN_TAP = 1;
    public static final int PATTERN_EDIT_SAVE = 2;
    public static final int PATTERN_DELETE_WIPE = 3;
    public static final int PATTERN_SUSPENDED = 4;
    public static final int PATTERN_FUNNY = 5;
    public static final int PATTERN_MORPH = 6;

    private static Vibrator getVibrator(Context c) {
        if (c == null) return null;
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                VibratorManager vm = (VibratorManager) c.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                if (vm != null) return vm.getDefaultVibrator();
            }
            return (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void play(Context c, int pattern) {
        play(c, null, pattern);
    }

    public static void play(Context c, View anchorView, int pattern) {
        if (c != null && !ConfigStore.isHapticEnabled(c)) return;
        if (anchorView != null) {
            try {
                anchorView.performHapticFeedback(
                    pattern == PATTERN_DELETE_WIPE || pattern == PATTERN_SUSPENDED
                        ? HapticFeedbackConstants.LONG_PRESS
                        : HapticFeedbackConstants.VIRTUAL_KEY,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
                );
            } catch (Throwable ignored) {}
        }
        Vibrator v = getVibrator(c);
        if (v == null || !v.hasVibrator()) return;

        long[] timings;
        int[] amps;
        switch (pattern) {
            case PATTERN_EDIT_SAVE:
                // Double crisp confirmation pulse
                timings = new long[]{0, 42, 48, 65};
                amps = new int[]{0, 210, 0, 255};
                break;
            case PATTERN_DELETE_WIPE:
                // Heavy triple-thud danger/wipe vibration
                timings = new long[]{0, 95, 55, 115, 55, 155};
                amps = new int[]{0, 255, 0, 255, 0, 255};
                break;
            case PATTERN_SUSPENDED:
                // Urgent SOS alarm buzz when account is suspended/locked
                timings = new long[]{0, 170, 75, 170, 75, 280};
                amps = new int[]{0, 255, 0, 255, 0, 255};
                break;
            case PATTERN_FUNNY:
                // Playful rhythmic bounce-beat for points/fun actions
                timings = new long[]{0, 32, 38, 32, 38, 68, 42, 115};
                amps = new int[]{0, 180, 0, 200, 0, 235, 0, 255};
                break;
            case PATTERN_MORPH:
                // Futuristic sweep for 30-min theme morph
                timings = new long[]{0, 45, 35, 90};
                amps = new int[]{0, 190, 0, 255};
                break;
            default:
                // Crisp tactile tap
                timings = new long[]{0, 34};
                amps = new int[]{0, 215};
                break;
        }

        try {
            if (Build.VERSION.SDK_INT >= 26) {
                if (v.hasAmplitudeControl()) {
                    v.vibrate(VibrationEffect.createWaveform(timings, amps, -1));
                } else {
                    v.vibrate(VibrationEffect.createWaveform(timings, -1));
                }
            } else {
                v.vibrate(timings, -1);
            }
        } catch (Throwable ignored) {}
    }
}
