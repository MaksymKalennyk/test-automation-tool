// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.ui.env;

import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiFileSystemItem;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.UIUtil;
import com.intellij.util.xml.customReferences.ui.common.DeleteConfirmationDialog;
import com.intellij.util.xml.customReferences.ui.common.DeleteUsagePanel;

import java.awt.*;
import java.util.List;

public final class EnvDeleteConfirmationDialog extends DeleteConfirmationDialog {

  public EnvDeleteConfirmationDialog(final Project project, final List<PsiDirectory> folders, final int usageCount) {
    super(project, folders, usageCount);
    setTitle(folders.size() == 1 ? "Delete Environment" : "Delete Environments");
  }

  @Override
  protected JBLabel createRenameHeadingLabel() {
    JBLabel headingLabel = new JBLabel(getHeadingTitle(psiItems));
    Font base = headingLabel.getFont();
    headingLabel.setFont(base.deriveFont(Font.BOLD, base.getSize2D() + 1f));
    headingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    return headingLabel;
  }

  @Override
  protected JBLabel createDeleteDialogBody() {
    return createDeleteDialogBody(psiItems);
  }

  @Override
  protected DeleteUsagePanel createUsagePanel() {
    return new EnvDeleteUsagesPanel(psiItems, usageCount);
  }

  private String getHeadingTitle(final List<? extends PsiFileSystemItem> folders) {
    if (folders.size() == 1) {
      return "Delete environment \"" + folders.get(0).getName() + "\"?";
    }
    return "Delete " + folders.size() + " environments?";
  }

  private JBLabel createDeleteDialogBody(final List<? extends PsiFileSystemItem> folders) {
    String labelText;
    if (folders.size() == 1) {
      labelText = "<html><body style='width: 380px'>"
                  + "The folder <code>resources/config/" + escape(folders.get(0).getName()) + "</code> "
                  + "and all of its contents will be permanently removed."
                  + "</body></html>";
    } else {
      StringBuilder sb = new StringBuilder("<html><body style='width: 380px'>");
      sb.append("The following folders under <code>resources/config/</code> ");
      sb.append("and all of their contents will be permanently removed:<br><br>");
      int shown = Math.min(folders.size(), 6);
      for (int i = 0; i < shown; i++) {
        sb.append("&nbsp;&nbsp;• <code>").append(escape(folders.get(i).getName())).append("</code><br>");
      }
      if (folders.size() > shown) {
        sb.append("&nbsp;&nbsp;<i>…and ").append(folders.size() - shown).append(" more</i>");
      }
      sb.append("</body></html>");
      labelText = sb.toString();
    }
    JBLabel bodyOfDialog = new JBLabel(labelText);
    bodyOfDialog.setForeground(UIUtil.getContextHelpForeground());
    bodyOfDialog.setAlignmentX(Component.LEFT_ALIGNMENT);
    return bodyOfDialog;
  }

  private String escape(String s) {
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }
}