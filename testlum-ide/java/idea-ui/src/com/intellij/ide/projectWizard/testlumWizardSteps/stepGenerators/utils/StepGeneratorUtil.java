// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.ExpandUnderneathPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.WizardStepPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class StepGeneratorUtil {

  public static boolean checkForExpandedPanel(JComponent expandedPanel) {
    return (expandedPanel instanceof ExpandUnderneathPanel expandUnderneathPanel) &&
           (expandUnderneathPanel.getButtonsPanel() != null && expandUnderneathPanel.getRemoveButton() != null);
  }

  public static ExpandUnderneathPanel createExpandPanel(GridBagConstraints gbc, boolean withInsets) {
    ExpandUnderneathPanel panel = new ExpandUnderneathPanel();
    panel.putClientProperty("WizardPanel_panelType", "expanded");
    panel.setOpaque(false);
    panel.setLayout(new GridBagLayout());
    if (withInsets) {
      gbc.insets = new Insets(8, 10, 10, 10);
    }
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    gbc.gridx = 0;
    gbc.gridy = 0;
    addVerticalStrut(10, gbc, panel);
    return panel;
  }

  public static JPanel createSpecificFieldsPanel(GridBagConstraints gbc) {
    JPanel specificFieldsPanel = new JPanel();
    specificFieldsPanel.setOpaque(false);
    specificFieldsPanel.setLayout(new GridBagLayout());
    gbc.insets = new Insets(8, 0, 10, 0);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    gbc.gridx = 0;
    specificFieldsPanel.putClientProperty("panelType", "typedPanel");
    return specificFieldsPanel;
  }

  public static JPanel createCheckBoxesPanel(GridBagConstraints gbc) {
    JPanel checkBoxesPanel = new JPanel();
    checkBoxesPanel.setLayout(new GridBagLayout());
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 1;
    gbc.weighty = 1;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    return checkBoxesPanel;
  }

  public static JPanel createWizardStepSubPanel() {
    JPanel collapsedPanel = new WizardStepPanel();
    collapsedPanel.setLayout(new BorderLayout());
    collapsedPanel.setOpaque(false);
    collapsedPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
    collapsedPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return collapsedPanel;
  }

  public static JPanel createCommonConfigCollapsedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel) {
    JPanel collapsedPanel = new JPanel();
    collapsedPanel.setLayout(new BorderLayout());
    collapsedPanel.setOpaque(false);
    collapsedPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    gbc.gridy++;
    panel.add(collapsedPanel, gbc);
    return collapsedPanel;
  }

  public static ExpandUnderneathPanel createCommonConfigExpandedPanel(GridBagConstraints gbc) {
    ExpandUnderneathPanel panel = new ExpandUnderneathPanel();
    panel.setOpaque(false);
    panel.setLayout(new GridBagLayout());
    gbc.insets = new Insets(10, 10, 10, 10);
    gbc.anchor = GridBagConstraints.WEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    gbc.gridx = 0;
    gbc.gridy = 0;
    return panel;
  }

  public static MouseAdapter createMouseListenerForConfigPanel(Runnable collapseAction) {
    return new MouseAdapter() {
      @Override
      public void mouseEntered(MouseEvent e) {
        JLabel component = (JLabel)e.getComponent();
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        component.setToolTipText(WizardUiBundle.message("generator.common.collapse.label"));
        component.setForeground(new Color(50, 130, 151));
      }

      @Override
      public void mouseExited(MouseEvent e) {
        JLabel component = (JLabel)e.getComponent();
        component.setForeground(null);
      }

      @Override
      public void mouseClicked(MouseEvent e) {
        collapseAction.run();
      }
    };
  }

  public static void addVerticalStrut(int height, GridBagConstraints gbc, JPanel panel) {
    gbc.gridy++;
    panel.add(Box.createVerticalStrut(height), gbc);
  }

  public static void addRow(GridBagConstraints gbc) {
    gbc.gridy++;
  }

  public static void removeRow(GridBagConstraints gbc) {
    gbc.gridy--;
  }

  public static void moveToNextRow(GridBagConstraints gbc) {
    gbc.gridy++;
    gbc.fill = GridBagConstraints.NONE;
  }

  public static Component getAncestorOfClass(JPanel panel, Class <? extends Component> componentClass) {
    return SwingUtilities.getAncestorOfClass(componentClass, panel);
  }
}
