// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.ui.env;

import com.intellij.psi.PsiFileSystemItem;
import com.intellij.util.xml.customReferences.ui.common.DeleteUsagePanel;

import javax.swing.JCheckBox;
import javax.swing.Box;
import java.util.List;

public final class EnvDeleteUsagesPanel extends DeleteUsagePanel {

  public EnvDeleteUsagesPanel(final List<? extends PsiFileSystemItem> folders, final int usageCount) {
    super(folders, usageCount);
  }

  @Override
  protected void addUsagesCheckbox() {
    add(Box.createVerticalStrut(8));
    String checkboxText = usageCount == 1
                          ? "Also remove this <env> tag from XML"
                          : "Also remove these <env> tags from XML";
    removeXmlTagsCheckbox = new JCheckBox(checkboxText, true);
    removeXmlTagsCheckbox.setAlignmentX(LEFT_ALIGNMENT);
    add(removeXmlTagsCheckbox);
  }

  @Override
  protected String getUsagesSummary() {
    if (usageCount == 0) {
      return psiItems.size() == 1
                ? "No references to this environment found in XML."
                : "No references to these environments found in XML.";
    } else {
      String refWord = usageCount == 1 ? "reference" : "references";
      String envWord = psiItems.size() == 1 ? "this environment" : "these environments";
      return "Found <b>" + usageCount + "</b> " + refWord + " to "
                + envWord + " in <code>&lt;env folder=\"…\"/&gt;</code> tags.";
    }
  }

}
