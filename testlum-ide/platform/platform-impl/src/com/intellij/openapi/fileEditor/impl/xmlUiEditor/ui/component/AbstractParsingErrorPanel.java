// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.ui.JBColor;

import javax.swing.*;
import java.awt.*;

public abstract class AbstractParsingErrorPanel extends JPanel {

  private static final int BORDER_RADIUS = 6;
  private static final int HORIZONTAL_PADDING = 16;
  private static final int VERTICAL_PADDING = 12;

  public AbstractParsingErrorPanel(String errorMessage) {
    super(new GridBagLayout());
    setBackground(UIConstant.Colors.BACKGROUND_COLOR);

    JPanel card = createCard(errorMessage);

    JPanel paddedWrapper = new JPanel();
    paddedWrapper.setLayout(new BoxLayout(paddedWrapper, BoxLayout.X_AXIS));
    paddedWrapper.setOpaque(false);
    paddedWrapper.add(Box.createHorizontalStrut(HORIZONTAL_PADDING));
    paddedWrapper.add(card);
    paddedWrapper.add(Box.createHorizontalStrut(HORIZONTAL_PADDING));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 1.0;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.NORTH;

    add(paddedWrapper, gbc);
  }

  protected abstract String getErrorTitle();

  private JPanel createCard(String errorMessage) {
    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBackground(UIConstant.Colors.BACKGROUND_COLOR);
    panel.setBorder(BorderFactory.createCompoundBorder(
      new RoundedLineBorder(JBColor.RED, 1, BORDER_RADIUS),
      BorderFactory.createEmptyBorder(VERTICAL_PADDING, 0, VERTICAL_PADDING, 0)
    ));

    JLabel titleLabel = new JLabel(getErrorTitle(), AllIcons.Ide.FatalError, SwingConstants.LEFT);
    titleLabel.setForeground(Color.WHITE);
    titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
    titleLabel.setAlignmentX(LEFT_ALIGNMENT);

    JTextArea description = new JTextArea(errorMessage);
    description.setEditable(false);
    description.setForeground(JBColor.GRAY);
    description.setFont(new Font("Monospaced", Font.PLAIN, 14));
    description.setOpaque(false);
    description.setLineWrap(true);
    description.setWrapStyleWord(true);
    description.setAlignmentX(LEFT_ALIGNMENT);
    description.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

    panel.add(titleLabel);
    panel.add(description);

    return panel;
  }

}
