package com.rafi.antibrsr30;

import android.app.Application;
import android.os.Build;
import android.webkit.WebView;

public class AntiBrsrApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                String proc = Application.getProcessName();
                if (proc != null && proc.contains(":")) {
                    String suffix = proc.substring(proc.lastIndexOf(':') + 1).replaceAll("[^a-zA-Z0-9_]", "_");
                    if (!suffix.isEmpty()) {
                        WebView.setDataDirectorySuffix("iso_" + suffix);
                    }
                }
            } catch (Throwable ignored) {}
        }
    }
}
