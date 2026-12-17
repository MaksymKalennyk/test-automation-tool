// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.multipartFile;

import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.actionSystem.impl.DynamicActionConfigurationCustomizer;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event.MultipartFileChangedListener;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.util.xml.customReferences.ui.multipartFile.MultipartFileDeleteConfirmationDialog;
import com.intellij.util.xml.customReferences.util.multipartFile.MultipartFileReferenceUtil;
import com.intellij.util.xml.customReferences.util.multipartFile.MultipartFileXmlUtil;
import com.intellij.util.xml.customReferences.util.multipartFile.TreeSelectionToPsiFileMapper;

import java.util.List;

/**
 * Replaces the IntelliJ Delete action for multipart-referenced files.
 * On delete we offer to remove the matching <file fileName="…"/> tags
 * from scenario.xml. Works for single or multiple files.
 * <p>
 * Multi-select rule: we only handle the selection when ALL selected items are
 * scenario multipart files. Mixed selections fall through to the standard delete.
 */
public final class MultipartFileDeleteAction extends AnAction {

  private final AnAction deleteAction;
  private final TreeSelectionToPsiFileMapper psiFileMapper;

  public MultipartFileDeleteAction(final AnAction deleteAction) {
    this.deleteAction = deleteAction;
    this.psiFileMapper = new TreeSelectionToPsiFileMapper();
    copyFrom(deleteAction);
  }

  @Override
  public ActionUpdateThread getActionUpdateThread() {
    return ActionUpdateThread.BGT;
  }

  @Override
  public void update(final AnActionEvent e) {
    deleteAction.update(e);
  }

  @Override
  public void actionPerformed(final AnActionEvent e) {
    Project project = e.getProject();
    PsiElement[] selectedFiles = psiFileMapper.resolveSelectedFiles(e);
    List<PsiFile> scenarioFiles = psiFileMapper.allScenarioMultipartFiles(selectedFiles);
    if (project == null || scenarioFiles == null) {
      deleteAction.actionPerformed(e);
      return;
    }
    MultipartFileReferenceUtil.notifyThatScenarioFileWillBeChanged(project);
    PsiDocumentManager.getInstance(project).commitAllDocuments();
    List<XmlTag> tagsToDelete = MultipartFileXmlUtil.collectFileTagUsages(scenarioFiles);
    MultipartFileDeleteConfirmationDialog dialog =
      new MultipartFileDeleteConfirmationDialog(project, scenarioFiles, tagsToDelete.size());
    if (!dialog.showAndGet()) {
      return;
    }
    boolean removeXmlTags = dialog.isRemoveXmlTags();
    WriteCommandAction.runWriteCommandAction(project, "Remove Multipart File References", null, () -> {
      MultipartFileXmlUtil.removeFileTags(removeXmlTags, tagsToDelete);
      deleteSelectedFiles(scenarioFiles);
      notifyUiOnMultiPartFileDeletion(project);
    });
  }

  private static void deleteSelectedFiles(final List<PsiFile> files) {
    files.stream().filter(PsiFile::isValid).forEach(PsiFile::delete);
  }

  private void notifyUiOnMultiPartFileDeletion(final Project project) {
    MultipartFileChangedListener publisher = project.getMessageBus().syncPublisher(MultipartFileChangedListener.TOPIC);
    publisher.onMultipartFileChanged();
  }

  public static class Registrar implements DynamicActionConfigurationCustomizer {
    @Override
    public void registerActions(final ActionManager actionManager) {
      AnAction original = actionManager.getAction(IdeActions.ACTION_DELETE);
      if (original == null || original instanceof MultipartFileDeleteAction) {
        return;
      }
      actionManager.replaceAction(IdeActions.ACTION_DELETE, new MultipartFileDeleteAction(original));
    }

    @Override
    public void unregisterActions(final ActionManager actionManager) {
      AnAction current = actionManager.getAction(IdeActions.ACTION_DELETE);
      if (current instanceof MultipartFileDeleteAction scenarioAction) {
        actionManager.replaceAction(IdeActions.ACTION_DELETE, scenarioAction.deleteAction);
      }
    }
  }

}
