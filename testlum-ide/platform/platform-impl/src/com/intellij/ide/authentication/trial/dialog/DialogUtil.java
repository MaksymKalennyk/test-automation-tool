// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.trial.dialog;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBFont;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static com.intellij.openapi.ui.DialogWrapper.OK_EXIT_CODE;

public final class DialogUtil {

  public static JBPanel<?> createPanelWithIcon(final Icon icon, final String title) {
    JBPanel<?> contentPanel = new JBPanel<>();
    contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
    contentPanel.setBorder(JBUI.Borders.emptyBottom(20));
    contentPanel.add(getTrialIcon(icon));
    contentPanel.add(Box.createVerticalStrut(JBUI.scale(30)));
    contentPanel.add(createTitle(title));
    return contentPanel;
  }

  private static JBLabel getTrialIcon(final Icon icon) {
    JBLabel iconLabel = new JBLabel(icon);
    iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    return iconLabel;
  }

  public static JBLabel createTitle(final String message) {
    JBLabel title = new JBLabel(message);
    title.setFont(JBFont.h1().asBold());
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    title.setHorizontalAlignment(SwingConstants.CENTER);
    return title;
  }

  public static JBLabel createSubtitle(final String message) {
    JBLabel title = new JBLabel(message);
    title.setFont(JBFont.regular().biggerOn(2f));
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    title.setHorizontalAlignment(SwingConstants.CENTER);
    return title;
  }

  public static JBPanel<?> createInfoDialogRootPanel(final JBPanel<?> contentPanel) {
    JBPanel<?> rootPanel = new JBPanel<>(new BorderLayout()) {
      @Override
      public Dimension getPreferredSize() {
        Dimension size = super.getPreferredSize();
        size.width = JBUI.scale(500);
        return size;
      }
    };
    JPanel headerPanel = createHeaderPanelWithCloseButton();
    rootPanel.add(headerPanel, BorderLayout.NORTH);
    rootPanel.add(contentPanel, BorderLayout.CENTER);
    return rootPanel;
  }

  public static JPanel createHeaderPanelWithCloseButton() {
    JPanel header = new JPanel(new BorderLayout());
    header.setOpaque(false);
    header.setBorder(JBUI.Borders.emptyTop(10));
    JLabel closeLabel = new JLabel(AllIcons.Ide.Notification.Close);
    closeLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    addMouseListenerOnCloseDialogButton(closeLabel);
    header.add(closeLabel, BorderLayout.EAST);
    return header;
  }

  private static void addMouseListenerOnCloseDialogButton(final JLabel closeLabel) {
    closeLabel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        DialogWrapper dialog = DialogWrapper.findInstance(closeLabel);
        if (dialog != null) {
          dialog.close(OK_EXIT_CODE);
        }
      }
      @Override
      public void mouseEntered(MouseEvent e) {
        closeLabel.setIcon(AllIcons.Ide.Notification.CloseHover);
      }
      @Override
      public void mouseExited(MouseEvent e) {
        closeLabel.setIcon(AllIcons.Ide.Notification.Close);
      }
    });
  }
}
