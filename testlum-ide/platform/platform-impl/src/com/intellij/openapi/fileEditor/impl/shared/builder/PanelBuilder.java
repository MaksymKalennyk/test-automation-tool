// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.builder;

import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class PanelBuilder {

  private JBPanel<?> panel;

  public PanelBuilder createPanel() {
    this.panel = new JBPanel<>();
    return this;
  }

  public PanelBuilder createYAxisPanel() {
    this.panel = new JBPanel<>();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    return this;
  }

  public PanelBuilder createXAxisPanel() {
    this.panel = new JBPanel<>();
    panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
    return this;
  }

  public PanelBuilder withOpaque(boolean value) {
    if (panel != null) {
      panel.setOpaque(value);
    }
    return this;
  }

  public PanelBuilder withLeftAlignment() {
    if (panel != null) {
      panel.setAlignmentX(Component.LEFT_ALIGNMENT);
    }
    return this;
  }

  public PanelBuilder withCenterAlignment() {
    if (panel != null) {
      panel.setAlignmentY(Component.CENTER_ALIGNMENT);
    }
    return this;
  }

  public PanelBuilder withVerticalPadding(int padding) {
    if (panel != null) {
      panel.setBorder(JBUI.Borders.empty(padding, 0));
    }
    return this;
  }

  public PanelBuilder withVisibility(boolean value) {
    if (panel != null) {
      panel.setVisible(value);
    }
    return this;
  }

  public PanelBuilder withBorder(Border border) {
    if (panel != null) {
      panel.setBorder(border);
    }
    return this;
  }

  public JBPanel<?> buildPanel() {
    return panel;
  }

}
