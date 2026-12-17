// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.environment;

import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.IdeActions;
import com.intellij.openapi.actionSystem.impl.DynamicActionConfigurationCustomizer;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiElement;
import com.intellij.psi.xml.XmlTag;
import com.intellij.util.xml.customReferences.ui.env.EnvDeleteConfirmationDialog;
import com.intellij.util.xml.customReferences.util.env.EnvReferenceFileUtil;
import com.intellij.util.xml.customReferences.util.env.EnvReferenceXmlUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Replaces the IntelliJ IDEA Delete action for directories under resources/config.
 * We offer to remove <env folder="…"/> references from global config fiels.
 * It works both for single or multiple directories.
 * <p>
 * Multi-select rule: we only handle the selection if ALL selected items are
 * env folders. Mixed selections (env folder + something else) goes to
 * the standard delete action (it's more obvious for the user - no side effects).
 */
public class EnvFolderDeleteAction extends AnAction {

  private final AnAction deleteAction;

  public EnvFolderDeleteAction(@NotNull AnAction deleteAction) {
    this.deleteAction = deleteAction;
    copyFrom(deleteAction);
  }

  @Override
  public @NotNull ActionUpdateThread getActionUpdateThread() {
    return ActionUpdateThread.BGT;
  }

  @Override
  public void update(@NotNull AnActionEvent e) {
    deleteAction.update(e);
  }

  @Override
  public void actionPerformed(@NotNull AnActionEvent e) {
    Project project = e.getProject();
    PsiElement[] selectedFiles = EnvReferenceFileUtil.resolveSelectedFiles(e);
    List<PsiDirectory> envFolders = EnvReferenceFileUtil.allEnvFolders(selectedFiles);
    if (project == null || envFolders == null) {
      deleteAction.actionPerformed(e);
      return;
    }
    List<XmlTag> tagsToDelete = EnvReferenceXmlUtil.collectEnvTagUsagesOfFolder(envFolders, project);
    EnvDeleteConfirmationDialog deleteEnvDialog = new EnvDeleteConfirmationDialog(project, envFolders, tagsToDelete.size());
    if (!deleteEnvDialog.showAndGet()) {
      return;
    }
    boolean removeXmlTags = deleteEnvDialog.isRemoveXmlTags();
    EnvReferenceXmlUtil.removeEnvTags(project, envFolders, removeXmlTags, tagsToDelete);
  }


  public static class Registrar implements DynamicActionConfigurationCustomizer {
    @Override
    public void registerActions(@NotNull ActionManager actionManager) {
      AnAction originalDeleteAction = actionManager.getAction(IdeActions.ACTION_DELETE);
      if (originalDeleteAction == null || originalDeleteAction instanceof EnvFolderDeleteAction) {
        return;
      }
      actionManager.replaceAction(IdeActions.ACTION_DELETE, new EnvFolderDeleteAction(originalDeleteAction));
    }

    @Override
    public void unregisterActions(@NotNull ActionManager actionManager) {
      AnAction currentDeleteAction = actionManager.getAction(IdeActions.ACTION_DELETE);
      if (currentDeleteAction instanceof EnvFolderDeleteAction envAction) {
        actionManager.replaceAction(IdeActions.ACTION_DELETE, envAction.deleteAction);
      }
    }
  }
}