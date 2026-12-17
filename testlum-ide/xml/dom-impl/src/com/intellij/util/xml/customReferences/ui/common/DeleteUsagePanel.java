// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.ui.common;

import com.intellij.psi.PsiFileSystemItem;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import java.awt.Color;
import java.util.List;

public abstract class DeleteUsagePanel extends JPanel {

  protected final List<? extends PsiFileSystemItem> psiItems;
  protected final int usageCount;
  protected JCheckBox removeXmlTagsCheckbox;

  protected DeleteUsagePanel(final List<? extends PsiFileSystemItem> files, final int usageCount) {
    this.psiItems = files;
    this.usageCount = usageCount;
    buildUsagesBox();
  }

  public boolean isRemoveXmlTags() {
    return removeXmlTagsCheckbox != null && removeXmlTagsCheckbox.isSelected();
  }

  private void buildUsagesBox() {
    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    styleUsagesPanel();
    String usagesSummary = getUsagesSummary();
    JBLabel summaryLabel = new JBLabel("<html>" + usagesSummary + "</html>");
    summaryLabel.setAlignmentX(LEFT_ALIGNMENT);
    add(summaryLabel);
    if (usageCount > 0) {
      addUsagesCheckbox();
    }
    setAlignmentX(LEFT_ALIGNMENT);
  }

  private void styleUsagesPanel() {
    Color bg = UIUtil.getPanelBackground();
    Color border = new Color(
      bg.getRed() - 20 > 0 ? bg.getRed() - 20 : bg.getRed() + 20,
      bg.getGreen() - 20 > 0 ? bg.getGreen() - 20 : bg.getGreen() + 20,
      bg.getBlue() - 20 > 0 ? bg.getBlue() - 20 : bg.getBlue() + 20);
    setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(border, 1, true),
      JBUI.Borders.empty(10, 12)
    ));
  }

  protected abstract void addUsagesCheckbox();

  protected abstract String getUsagesSummary();

}
