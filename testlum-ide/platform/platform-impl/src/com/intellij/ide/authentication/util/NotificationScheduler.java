// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.util;

import com.intellij.notification.Notification;
import com.intellij.notification.NotificationGroup;
import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service(Service.Level.APP)
public final class NotificationScheduler implements Disposable {

  private static final long DEDUPLICATION_WINDOW_MS = 3 * 60 * 1000;

  private final Map<String, Long> lastNotificationTimestamps = new ConcurrentHashMap<>();

  public static NotificationScheduler getInstance() {
    return ApplicationManager.getApplication().getService(NotificationScheduler.class);
  }

  public void scheduleNotification(final String message) {
    long now = System.currentTimeMillis();
    Long lastNotificationTimestamp = lastNotificationTimestamps.putIfAbsent(message, now);
    if (lastNotificationTimestamp != null) {
      if (now - lastNotificationTimestamp < DEDUPLICATION_WINDOW_MS) {
        return;
      }
      lastNotificationTimestamps.put(message, now);
    }
    cleanupExpired(now);
    scheduleNotificationOnEDT(message);
  }

  private static void scheduleNotificationOnEDT(String message) {
    UIUtils.executeSafelyInEDTSynchronously(() -> notifyUser(message));
  }

  private static void notifyUser(final String message) {
    Project project = ActiveProjectHolder.getActiveProject();
    NotificationGroup group = NotificationGroupManager.getInstance()
      .getNotificationGroup("SubscriptionNotification");

    Notification notification = group.createNotification(
      "Subscription details",
      message,
      NotificationType.INFORMATION
    );

    notification.notify(project);
  }

  private void cleanupExpired(long now) {
    lastNotificationTimestamps.entrySet().removeIf(entry -> now - entry.getValue() > DEDUPLICATION_WINDOW_MS);
  }


  @Override
  public void dispose() {
    lastNotificationTimestamps.clear();
  }
}
