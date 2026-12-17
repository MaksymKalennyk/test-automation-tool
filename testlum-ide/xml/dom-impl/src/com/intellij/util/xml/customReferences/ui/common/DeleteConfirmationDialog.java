// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.ui.common;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.psi.PsiFileSystemItem;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public abstract class DeleteConfirmationDialog extends DialogWrapper {

  protected final List<? extends PsiFileSystemItem> psiItems;

  protected final int usageCount;

  private DeleteUsagePanel usagesPanel;

  protected DeleteConfirmationDialog(final Project project, final List<? extends PsiFileSystemItem> psiItems, final int usageCount) {
    super(project);
    this.psiItems = psiItems;
    this.usageCount = usageCount;
    setOKButtonText("Delete");
    init();
  }

  @Override
  public JComponent createCenterPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(JBUI.Borders.empty(8, 12, 4, 12));
    addLeftPanelWithWarningIcon(panel);
    addRightPanelWithInfoContent(panel);
    panel.setPreferredSize(new Dimension(500, panel.getPreferredSize().height));
    return panel;
  }

  public boolean isRemoveXmlTags() {
    return this.usagesPanel != null && this.usagesPanel.isRemoveXmlTags();
  }

  private static void addLeftPanelWithWarningIcon(final JPanel panel) {
    JBLabel warningIcon = createWarningIcon();
    GridBagConstraints gbcForIconPanel = new GridBagConstraints();
    gbcForIconPanel.gridx = 0;
    gbcForIconPanel.gridy = 0;
    gbcForIconPanel.anchor = GridBagConstraints.NORTHWEST;
    gbcForIconPanel.insets = new Insets(4, 0, 0, 0);
    panel.add(warningIcon, gbcForIconPanel);
  }

  private void addRightPanelWithInfoContent(final JPanel panel) {
    JPanel rightPanel = new JPanel();
    rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));

    JBLabel headingLabel = createRenameHeadingLabel();
    rightPanel.add(headingLabel);
    rightPanel.add(Box.createVerticalStrut(8));

    JBLabel bodyOfDialog = createDeleteDialogBody();
    rightPanel.add(bodyOfDialog);
    rightPanel.add(Box.createVerticalStrut(14));

    this.usagesPanel = createUsagePanel();
    rightPanel.add(usagesPanel);

    GridBagConstraints gpc = new GridBagConstraints();
    gpc.gridx = 1;
    gpc.gridy = 0;
    gpc.weightx = 1.0;
    gpc.anchor = GridBagConstraints.NORTHWEST;
    gpc.fill = GridBagConstraints.HORIZONTAL;
    panel.add(rightPanel, gpc);
  }

  private static JBLabel createWarningIcon() {
    Icon warningIcon = UIManager.getIcon("OptionPane.warningIcon");
    JBLabel iconLabel = new JBLabel(warningIcon);
    iconLabel.setBorder(JBUI.Borders.emptyRight(16));
    iconLabel.setAlignmentY(Component.TOP_ALIGNMENT);
    return iconLabel;
  }

  protected abstract JBLabel createRenameHeadingLabel();

  protected abstract JBLabel createDeleteDialogBody();

  protected abstract DeleteUsagePanel createUsagePanel();
}
