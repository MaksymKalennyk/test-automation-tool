// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.scenario;

import com.intellij.ide.actions.scenario.component.ScenarioPathInputField;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;

public class DirectoryPathDialog extends DialogWrapper {

  private ScenarioPathInputField directoryPathField;
  private String directoryPath;

  public DirectoryPathDialog() {
    super(true);
    setSize(520, 220);
    setOKButtonText("Create");
    init();
  }

  @Nullable
  @Override
  protected JComponent createCenterPanel() {
    JPanel panel = new JPanel();
    panel.setMinimumSize(new Dimension(520, 220));
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

    directoryPathField = new ScenarioPathInputField();

    panel.add(createMainLabel());
    panel.add(Box.createVerticalStrut(20));
    panel.add(createSubLabel());
    panel.add(Box.createVerticalStrut(20));
    panel.add(directoryPathField);
    panel.add(Box.createVerticalGlue());


    return panel;
  }

  @Override
  protected JComponent createSouthPanel() {
    JPanel panel = new JPanel();
    panel.setLayout(new FlowLayout(FlowLayout.CENTER));
    panel.add(createJButtonForAction(getOKAction()));
    panel.add(createJButtonForAction(getCancelAction()));

    return panel;
  }

  @Override
  protected void doOKAction() {
    if (!directoryPathField.isValidPath()) {
      Messages.showErrorDialog("Please enter a valid directory path.", "Invalid Input");
      return;
    }

    directoryPath = directoryPathField.getText().trim();

    super.doOKAction();
  }

  public String getDirectoryPath() {
    return directoryPath;
  }

  private static JLabel createMainLabel() {
    JLabel mainLabel = new JLabel("Enter scenario path");
    mainLabel.setFont(new Font("Inter", Font.BOLD, 32));
    mainLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    return mainLabel;
  }

  private static JLabel createSubLabel() {
    JLabel subLabel = new JLabel("To create a new scenario provide scenario path");
    subLabel.setFont(new Font("Inter", Font.PLAIN, 20));
    subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
    return subLabel;
  }
}
