// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.notify;

import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBFont;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;

public final class SseDialogCreator {

  public static JBPanel<?> createActiveSessionPanel() {
    JBPanel<?> panel = new JBPanel<>(new GridBagLayout());
    panel.setBorder(JBUI.Borders.empty(20, 40));
    GridBagConstraints gbc = setupGridBag();
    setTitle(panel, gbc);
    gbc.gridy++;
    gbc.insets = JBUI.insets(15, 0, 0, 0);
    setSubtitle(panel, gbc);
    return panel;
  }

  private static GridBagConstraints setupGridBag() {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 1.0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.CENTER;
    return gbc;
  }

  private static void setTitle(final JBPanel<?> panel, final GridBagConstraints gbc) {
    JBLabel titleBeforeBreak = getTitle("There is an active session for current user");
    panel.add(titleBeforeBreak, gbc);
    gbc.gridy++;
    gbc.insets = JBUI.insetsTop(5);
    JBLabel titleAfterBreak = getTitle("on another device");
    panel.add(titleAfterBreak, gbc);
  }

  private static JBLabel getTitle(final String text) {
    JBLabel titleSecondPart = new JBLabel(text);
    titleSecondPart.setFont(JBFont.h3().asBold());
    titleSecondPart.setHorizontalAlignment(SwingConstants.CENTER);
    titleSecondPart.setForeground(JBColor.foreground());
    return titleSecondPart;
  }

  private static void setSubtitle(final JBPanel<?> panel, final GridBagConstraints gbc) {
    JBLabel subtitle = new JBLabel("Logout and continue with this device?");
    subtitle.setFont(JBFont.label().biggerOn(1));
    subtitle.setForeground(JBColor.GRAY);
    subtitle.setHorizontalAlignment(SwingConstants.CENTER);
    panel.add(subtitle, gbc);
  }
}
