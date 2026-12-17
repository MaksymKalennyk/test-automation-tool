// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.util;

import com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;

public class ButtonUtil {

  public static JBLabel createRemoveButton(String label) {
    JBLabel removeLabel = new JBLabel(label);
    removeLabel.setIcon(UiConstants.DELETE_ICON);
    removeLabel.setIconTextGap(10);
    removeLabel.setHorizontalTextPosition(SwingConstants.LEFT);
    removeLabel.setVerticalTextPosition(SwingConstants.CENTER);
    removeLabel.setForeground(new Color(230, 168, 168));
    removeLabel.setBackground(null);
    removeLabel.setOpaque(false);
    removeLabel.setBorder(JBUI.Borders.empty(5, 5, 5, 0));
    removeLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    removeLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
    return removeLabel;
  }
}
