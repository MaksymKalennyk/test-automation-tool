// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.setting;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.prefs.Preferences;

public final class GlobalConfigSettingsHolder {

  private static volatile GlobalConfigSettingsHolder INSTANCE;
  private final Preferences preferences;
  private final PropertyChangeSupport propertyChangeSupport;

  private GlobalConfigSettingsHolder() {
    preferences = Preferences.userNodeForPackage(GlobalConfigSettingsHolder.class);
    propertyChangeSupport = new PropertyChangeSupport(this);
  }

  public static GlobalConfigSettingsHolder getInstance() {
    if (INSTANCE == null) {
      synchronized (GlobalConfigSettingsHolder.class) {
        if (INSTANCE == null) {
          INSTANCE = new GlobalConfigSettingsHolder();
        }
      }
    }
    return INSTANCE;
  }

  public void addSetting(final String settingName, final String settingValue) {
    String oldVal = getSetting(settingName);
    String key = composeSettingKey(settingName);
    preferences.put(key, settingValue);
    propertyChangeSupport.firePropertyChange(key, oldVal, settingValue);//TODO
  }

  public String getSetting(final String settingName) {
    return preferences.get(composeSettingKey(settingName), "");
  }

  public void addPropertyChangeListener(final PropertyChangeListener listener) {
    propertyChangeSupport.addPropertyChangeListener(listener);
  }

  private static String composeSettingKey(String settingName) {
    return String.format("%s_%s", ActiveProjectHolder.getActiveProject().getName(),  settingName);
  }

}
