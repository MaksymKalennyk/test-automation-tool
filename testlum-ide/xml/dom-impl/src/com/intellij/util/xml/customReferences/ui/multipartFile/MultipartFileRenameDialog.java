// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.ui.multipartFile;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event.MultipartFileChangedListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.refactoring.rename.RenameDialog;
import com.intellij.util.xml.customReferences.psi.multipartFile.MultipartFileRenameProcessor;
import com.intellij.util.xml.customReferences.util.multipartFile.MultipartFileReferenceUtil;

import javax.swing.*;


/**
 * Rename dialog for multipart-referenced files, with an extra checkbox:
 * "Rename usages in scenario.xml".
 */
public final class MultipartFileRenameDialog extends RenameDialog {

  private JCheckBox renameXmlUsagesCheckbox;

  public MultipartFileRenameDialog(final Project project, final PsiElement psiElement,
                                   final PsiElement nameSuggestionContext, final Editor editor) {
    super(project, psiElement, nameSuggestionContext, editor);
  }

  @Override
  protected JComponent createCenterPanel() {
    JComponent parentCenterPanel = super.createCenterPanel();
    renameXmlUsagesCheckbox = new JCheckBox(
      "Rename usages in scenario.xml (<file fileName=\"...\"/>)", true);
    renameXmlUsagesCheckbox.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
    JPanel panelWrapper = new JPanel();
    panelWrapper.setLayout(new BoxLayout(panelWrapper, BoxLayout.Y_AXIS));
    if (parentCenterPanel != null) {
      panelWrapper.add(parentCenterPanel);
    }
    panelWrapper.add(Box.createVerticalStrut(4));
    panelWrapper.add(renameXmlUsagesCheckbox);
    return panelWrapper;
  }

  @Override
  protected void doAction() {
    MultipartFileRenameProcessor.setRenameXmlUsages(
      renameXmlUsagesCheckbox != null && renameXmlUsagesCheckbox.isSelected());
    try {
      MultipartFileReferenceUtil.notifyThatScenarioFileWillBeChanged(getProject());
      PsiDocumentManager.getInstance(getProject()).commitAllDocuments();
      super.doAction();
      notifyUiOnMultipartFileRename();
    } finally {
      MultipartFileRenameProcessor.setRenameXmlUsages(true);
    }
  }

  private void notifyUiOnMultipartFileRename() {
    MultipartFileChangedListener publisher =
      ActiveProjectHolder.getActiveProject().getMessageBus().syncPublisher(MultipartFileChangedListener.TOPIC);
    publisher.onMultipartFileChanged();
  }

}
