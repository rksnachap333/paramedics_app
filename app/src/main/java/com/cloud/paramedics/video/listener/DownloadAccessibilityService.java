package com.cloud.paramedics.video.listener;

import android.accessibilityservice.AccessibilityService;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;

import java.util.List;

/**
 * DownloadAccessibilityService class class.
 */
public class DownloadAccessibilityService extends AccessibilityService {
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() == AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED) {
            String packageName = String.valueOf(event.getPackageName());
            List<CharSequence> messages = event.getText();

            for (CharSequence message : messages) {
                Log.d("AccessibilityService", "Notification from: " + packageName + ", Message: " + message);
            }
        }
    }

    @Override
    public void onInterrupt() {
    }
}
