// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.env;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event.EnvChangedListener;
import com.intellij.openapi.fileEditor.impl.shared.event.PendingGlobalConfigChangesFlushListener;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiReference;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.search.searches.ReferencesSearch;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumIdeBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.xml.customReferences.psi.environment.EnvFolderReference;
import com.intellij.util.xml.customReferences.ui.error.EnvDeleteErrorDialogPanel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public final class EnvReferenceXmlUtil {

  private static final String DELETE_SINGLE_ENV_ERROR_MESSAGE = TestlumIdeBundle.message("env.error.single.delete");
  private static final String DELETE_ALL_ENVS_ERROR_MESSAGE = TestlumIdeBundle.message("env.error.all.delete");

  /**
   * For each folder, collect its <env> tag usages.
   * The method performs a read action to ensure that the list reflects a consistent PSI snapshot.
   */
  public static List<XmlTag> collectEnvTagUsagesOfFolder(final List<PsiDirectory> envFolders, final Project project) {
    return ReadAction.compute(() -> {
      List<XmlTag> allEnvTags = new ArrayList<>();
      for (PsiDirectory dir : envFolders) {
        allEnvTags.addAll(findEnvTags(dir, project));
      }
      return allEnvTags;
    });
  }

  private static List<XmlTag> findEnvTags(final PsiDirectory directory, final Project project) {
    Collection<PsiReference> refs = ReferencesSearch
      .search(directory, GlobalSearchScope.projectScope(project))
      .findAll();
    return refs.stream()
      .filter(EnvFolderReference.class::isInstance)
      .map(PsiReference::getElement)
      .filter(XmlAttributeValue.class::isInstance)
      .map(el -> PsiTreeUtil.getParentOfType(el, XmlTag.class))
      .filter(Objects::nonNull)
      .toList();
  }

  public static void removeEnvTags(final Project project, final List<PsiDirectory> envFolders,
                                   final boolean removeXmlTags, final List<XmlTag> tagsToDelete) {
    notifyThatGlobalConfigFileWillBeChanged(project);
    WriteCommandAction
      .writeCommandAction(project)
      .withName(getDeleteEnvCommandName(envFolders))
      .run(() -> {
        if (removeXmlTags) {
          if (isAllTagDeletion(tagsToDelete)) {
            showErrorOnDeletingAlleEnvironments(project);
            return;
          }
          for (XmlTag tag : tagsToDelete) {
            if (tag.isValid()) {
              XmlTag environmentsTag = tag.getParentTag();
              if (environmentsTag != null && onlyOneEnvironmentLeft(environmentsTag)) {
                showErrorOnDeletingSingleEnvironment(project);
                return;
              }
              tag.delete();
              notifyUiOnEnvironmentDeletion(project);
            }
          }
        }
        for (PsiDirectory dir : envFolders) {
          if (dir.isValid()) {
            dir.delete();
          }
        }
      });
  }

  public static void notifyThatGlobalConfigFileWillBeChanged(Project project) {
    project.getMessageBus().syncPublisher(PendingGlobalConfigChangesFlushListener.TOPIC).flushPendingGlobalConfigChanges();
    PsiDocumentManager.getInstance(project).commitAllDocuments();
  }

  private static boolean isAllTagDeletion(final List<XmlTag> tagsToDelete) {
    if (tagsToDelete.isEmpty()) {
      return false;
    }

    XmlTag envTag = tagsToDelete.get(0);
    if (envTag.getParentTag() == null) {
      return false;
    }
    return envTag.getParentTag().findSubTags(TestlumNodeNamesBundle.message("node.env")).length == tagsToDelete.size();
  }

  private static String getDeleteEnvCommandName(List<PsiDirectory> envFolders) {
    return envFolders.size() == 1
           ? "Delete Environment Folder " + envFolders.get(0).getName()
           : "Delete " + envFolders.size() + " Environment Folders";
  }

  private static boolean onlyOneEnvironmentLeft(final XmlTag environmentsTag) {
    return environmentsTag.findSubTags(TestlumNodeNamesBundle.message("node.env")).length == 1;
  }

  private static void showErrorOnDeletingAlleEnvironments(final Project project) {
    ApplicationManager.getApplication().invokeLater(() ->
       new CustomEditorDialog(
          project, "OK", null, "ENV DELETE",
          new EnvDeleteErrorDialogPanel(DELETE_ALL_ENVS_ERROR_MESSAGE))
          .show());
  }

  /**
   * The case where user deletes all the environments is being handled by
   * {@link #showErrorOnDeletingAlleEnvironments}, but this method is for
   * double-check.
   *
   * @param project active project
   */
  private static void showErrorOnDeletingSingleEnvironment(final Project project) {
    ApplicationManager.getApplication().invokeLater(() ->
       new CustomEditorDialog(
          project, "OK", null, "ENV DELETE",
          new EnvDeleteErrorDialogPanel(DELETE_SINGLE_ENV_ERROR_MESSAGE))
          .show());
  }

  private static void notifyUiOnEnvironmentDeletion(final Project project) {
    EnvChangedListener publisher = project.getMessageBus().syncPublisher(EnvChangedListener.TOPIC);
    publisher.onEnvChanged();
  }
}
