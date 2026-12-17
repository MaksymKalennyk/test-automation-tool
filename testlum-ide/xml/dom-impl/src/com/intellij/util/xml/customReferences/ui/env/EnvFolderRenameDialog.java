// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.ui.env;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event.EnvChangedListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiElement;
import com.intellij.refactoring.rename.RenameDialog;
import com.intellij.util.xml.customReferences.psi.environment.EnvFolderRenameProcessor;
import com.intellij.util.xml.customReferences.util.env.EnvReferenceXmlUtil;
import org.jetbrains.annotations.Nullable;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Rename dialog with for env folder an extra checkbox: "Rename usages in Global Config".
 */
public class EnvFolderRenameDialog extends RenameDialog {

  private JCheckBox renameXmlUsagesCheckbox;

  public EnvFolderRenameDialog(final Project project, final PsiElement psiElement,
                               final PsiElement nameSuggestionContext, final Editor editor) {
    super(project, psiElement, nameSuggestionContext, editor);
  }

  @Nullable
  @Override
  protected JComponent createCenterPanel() {
    JComponent parentCenterPanel = super.createCenterPanel();
    renameXmlUsagesCheckbox = new JCheckBox(
      "Rename usages in Global Config (<env folder=\"...\"/>)", true);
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
    EnvFolderRenameProcessor.RENAME_XML_USAGES.set(renameXmlUsagesCheckbox != null && renameXmlUsagesCheckbox.isSelected());
    try {
      EnvReferenceXmlUtil.notifyThatGlobalConfigFileWillBeChanged(getProject());
      super.doAction();
      notifyUiOnEnvironmentRename();
    } finally {
      EnvFolderRenameProcessor.RENAME_XML_USAGES.remove();
    }
  }

  private void notifyUiOnEnvironmentRename() {
    EnvChangedListener publisher = ActiveProjectHolder.getActiveProject().getMessageBus().syncPublisher(EnvChangedListener.TOPIC);
    publisher.onEnvChanged();
  }
}
