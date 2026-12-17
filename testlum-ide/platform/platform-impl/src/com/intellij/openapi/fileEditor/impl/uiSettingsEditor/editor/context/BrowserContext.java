// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context;

import javax.swing.*;
import javax.swing.text.JTextComponent;

public class BrowserContext {

  private JTextComponent aliasField;
  private JTextComponent windowSizeField;
  private JToggleButton enabledButton;
  private JToggleButton headlessModeButton;
  private JToggleButton keepDownloadedFilesButton;
  private JToggleButton maximizedBrowserWindowButton;

  public void setAliasField(JTextComponent aliasField) {
    this.aliasField = aliasField;
  }

  public void setWindowSizeField(JTextComponent windowSizeField) {
    this.windowSizeField = windowSizeField;
  }

  public void setEnabledButton(JToggleButton enabledButton) {
    this.enabledButton = enabledButton;
  }

  public void setHeadlessModeButton(JToggleButton headlessModeButton) {
    this.headlessModeButton = headlessModeButton;
  }
  
  public void setKeepDownloadedFilesButton(JToggleButton keepDownloadedFilesButton) {
    this.keepDownloadedFilesButton = keepDownloadedFilesButton;
  }

  public void setMaximizedBrowserWindowButton(JToggleButton maximizedBrowserWindowButton) {
    this.maximizedBrowserWindowButton = maximizedBrowserWindowButton;
  }

  public JTextComponent getAliasField() {
    return aliasField;
  }

  public JTextComponent getWindowSizeField() {
    return windowSizeField;
  }

  public JToggleButton getEnabledButton() {
    return enabledButton;
  }

  public JToggleButton getHeadlessModeButton() {
    return headlessModeButton;
  }

  public JToggleButton getKeepDownloadedFilesButton() {
    return keepDownloadedFilesButton;
  }

  public JToggleButton getMaximizedBrowserWindowButton() {
    return maximizedBrowserWindowButton;
  }
}
