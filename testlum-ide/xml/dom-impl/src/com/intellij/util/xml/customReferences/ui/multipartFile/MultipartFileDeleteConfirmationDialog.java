// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.ui.multipartFile;

import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.xml.customReferences.ui.common.DeleteConfirmationDialog;
import com.intellij.util.xml.customReferences.ui.common.DeleteUsagePanel;

import javax.swing.*;
import java.util.List;

public final class MultipartFileDeleteConfirmationDialog extends DeleteConfirmationDialog {

  public MultipartFileDeleteConfirmationDialog(final Project project, final List<PsiFile> files, final int usageCount) {
    super(project, files, usageCount);
    setTitle(files.size() == 1 ? "Delete File" : "Delete Files");
  }

  @Override
  protected JBLabel createRenameHeadingLabel() {
    String text = psiItems.size() == 1
                  ? "Delete file \"" + psiItems.get(0).getName() + "\"?"
                  : "Delete " + psiItems.size() + " files?";
    JBLabel label = new JBLabel("<html><b>" + text + "</b></html>");
    label.setAlignmentX(JComponent.LEFT_ALIGNMENT);
    return label;
  }

  @Override
  protected JBLabel createDeleteDialogBody() {
    String text = psiItems.size() == 1
                  ? "The selected file will be permanently deleted."
                  : "The selected files will be permanently deleted.";
    JBLabel label = new JBLabel("<html>" + text + "</html>");
    label.setAlignmentX(JComponent.LEFT_ALIGNMENT);
    return label;
  }

  @Override
  protected DeleteUsagePanel createUsagePanel() {
    return new MultipartFileDeleteUsagePanel(psiItems, usageCount);
  }

}
