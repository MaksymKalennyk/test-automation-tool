// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.ui.multipartFile;

import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiFileSystemItem;
import com.intellij.util.xml.customReferences.ui.common.DeleteUsagePanel;

import javax.swing.*;
import java.util.List;

public final class MultipartFileDeleteUsagePanel extends DeleteUsagePanel {

  public MultipartFileDeleteUsagePanel(final List<? extends PsiFileSystemItem> files, final int usageCount) {
    super(files, usageCount);
  }

  @Override
  protected void addUsagesCheckbox() {
    add(Box.createVerticalStrut(8));
    String checkboxText = usageCount == 1
                          ? "Also remove this <file> reference from scenario.xml"
                          : "Also remove these <file> references from scenario.xml";
    removeXmlTagsCheckbox = new JCheckBox(checkboxText, true);
    removeXmlTagsCheckbox.setAlignmentX(LEFT_ALIGNMENT);
    add(removeXmlTagsCheckbox);
  }

  @Override
  protected String getUsagesSummary() {
    if (usageCount == 0) {
      return psiItems.size() == 1
             ? "No references to this file found in scenario.xml."
             : "No references to these files found in scenario.xml.";
    }
    String refWord = usageCount == 1 ? "reference" : "references";
    String fileWord = psiItems.size() == 1 ? "this file" : "these files";
    return "Found <b>" + usageCount + "</b> " + refWord + " to "
           + fileWord + " in <code>&lt;file fileName=\"…\"/&gt;</code> tags.";
  }

}
