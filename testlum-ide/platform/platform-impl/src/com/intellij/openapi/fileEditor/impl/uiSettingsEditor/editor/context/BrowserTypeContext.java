// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context;

import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigComboBox;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.util.HashMap;
import java.util.Map;

public class BrowserTypeContext {

  private ConfigComboBox comboBox;
  private Map<String, JTextComponent> fieldsMap = new HashMap<>();
  private Map<String, JToggleButton> buttonsMap = new HashMap<>();

  public ConfigComboBox getComboBox() {
    return comboBox;
  }

  public void setComboBox(ConfigComboBox comboBox) {
    this.comboBox = comboBox;
  }

  public Map<String, JTextComponent> getFieldsMap() {
    return fieldsMap;
  }

  public void setFieldsMap(Map<String, JTextComponent> fieldsMap) {
    this.fieldsMap = fieldsMap;
  }

  public Map<String, JToggleButton> getButtonsMap() {
    return buttonsMap;
  }

  public void setButtonsMap(Map<String, JToggleButton> buttonsMap) {
    this.buttonsMap = buttonsMap;
  }
}
