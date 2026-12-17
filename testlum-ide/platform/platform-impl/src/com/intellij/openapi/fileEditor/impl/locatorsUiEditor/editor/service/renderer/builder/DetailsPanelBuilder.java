// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer.builder;

import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.FIELD_HEIGHT;

public class DetailsPanelBuilder {

  public static Box createIncludeRow() {
    Box fieldRow = Box.createHorizontalBox();
    fieldRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
    fieldRow.setAlignmentX(Component.LEFT_ALIGNMENT);
    return fieldRow;
  }

  public static JBPanel<?> createButtonsPanelForInclude() {
    JBPanel<?> buttonsPanel = new JBPanel<>();
    buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.X_AXIS));
    buttonsPanel.setOpaque(false);
    buttonsPanel.setMaximumSize(new Dimension(buttonsPanel.getPreferredSize().width, FIELD_HEIGHT));
    return buttonsPanel;
  }

  public static JLabel createIncludePanelPlaceholder() {
    JLabel placeholderLabel = new JLabel("No components added yet");
    placeholderLabel.setForeground(UIUtil.getInactiveTextColor());
    return placeholderLabel;
  }
}
