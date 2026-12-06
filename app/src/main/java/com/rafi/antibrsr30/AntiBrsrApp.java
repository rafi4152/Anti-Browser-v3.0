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
                if (proc != null && proc.endsWith(":ai_studio")) {
                    WebView.setDataDirectorySuffix("ai_studio_isolated");
                }
            } catch (Throwable ignored) {}
        }
    }
}
