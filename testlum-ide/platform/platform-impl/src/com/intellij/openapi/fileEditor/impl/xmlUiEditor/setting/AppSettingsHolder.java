// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.setting;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.prefs.Preferences;

public final class AppSettingsHolder {

  private static volatile AppSettingsHolder INSTANCE;
  private final Preferences preferences;
  private final PropertyChangeSupport propertyChangeSupport;

  public static final String IS_STARRED_ENABLED_KEY = "is_starred_enabled";

  private AppSettingsHolder() {
    preferences = Preferences.userNodeForPackage(AppSettingsHolder.class);
    propertyChangeSupport = new PropertyChangeSupport(this);
  }

  public static AppSettingsHolder getInstance() {
    if (INSTANCE == null) {
      synchronized (AppSettingsHolder.class) {
        if (INSTANCE == null) {
          INSTANCE = new AppSettingsHolder();
        }
      }
    }
    return INSTANCE;
  }

  public void setIsStarredEnabled(final boolean isStarredEnabled) {
    boolean oldVal = getIsStarredEnabled();
    preferences.putBoolean(IS_STARRED_ENABLED_KEY, isStarredEnabled);
    propertyChangeSupport.firePropertyChange(IS_STARRED_ENABLED_KEY, oldVal, isStarredEnabled);
  }

  public boolean getIsStarredEnabled() {
    return preferences.getBoolean(IS_STARRED_ENABLED_KEY, false);
  }

  public void addPropertyChangeListener(final PropertyChangeListener listener) {
    propertyChangeSupport.addPropertyChangeListener(listener);
  }

}
