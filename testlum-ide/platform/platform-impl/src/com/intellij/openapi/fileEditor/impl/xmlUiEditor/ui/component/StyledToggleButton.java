// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;

import javax.swing.*;

public class StyledToggleButton extends JToggleButton {

  public StyledToggleButton(String text) {
    super(text);
    setFocusPainted(false);
    setOpaque(true);
    applyDefaultStyle();
  }

  public void applySelectedStyle() {
    setOpaque(true);
    setContentAreaFilled(true);
    setBackground(UIConstant.Colors.BACKGROUND_COLOR);
    setBorder(BorderFactory.createLineBorder(UIConstant.Colors.PRIMARY_COLOR, 1));
  }

  public void applyDefaultStyle() {
    setBackground(UIConstant.Colors.BACKGROUND_COLOR);
    setBorder(BorderFactory.createLineBorder(UIConstant.Colors.BORDER_COLOR, 1));
  }
}