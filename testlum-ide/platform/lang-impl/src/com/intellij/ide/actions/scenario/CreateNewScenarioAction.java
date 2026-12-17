// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.scenario;

import com.intellij.icons.AllIcons;
import com.intellij.ide.authentication.http.RequestSender;
import com.intellij.ide.fileTemplates.FileTemplate;
import com.intellij.ide.fileTemplates.FileTemplateManager;
import com.intellij.ide.fileTemplates.FileTemplateUtil;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

public class CreateNewScenarioAction extends AnAction {

  public CreateNewScenarioAction() {
    super("Add New Scenario", "Creates a new scenario file", AllIcons.Actions.CreateNewScenario);
  }

  @Override
  public void actionPerformed(final @NotNull AnActionEvent e) {
    DirectoryPathDialog dialog = new DirectoryPathDialog();
    if (dialog.showAndGet()) {
      String directoryPath = dialog.getDirectoryPath();
      createScenarioFromTemplate(directoryPath);
    }
  }

  @Override
  public boolean displayTextInToolbar() {
    return true;
  }

  @Override
  public boolean useSmallerFontForTextInToolbar() {
    return true;
  }

  private static void createScenarioFromTemplate(final String enteredDirectoryPath) {
    String filePathToCreate = constructFilePathToCreate(enteredDirectoryPath);
    if (isScenarioAlreadyExists(filePathToCreate)) {
      Messages.showErrorDialog("Scenario already exists by provided path", "Failed To Create New Scenario");
      return;
    }
    VirtualFile parentDirectory = createAllParentDirectoriesInVFS(filePathToCreate);
    createAndOpenFileFromTemplate(parentDirectory);
  }

  private static String constructFilePathToCreate(final String enteredDirectoryPath) {
    String testResourcesPath = ActiveProjectHolder.getResourcePath();
    String scenariosFolder = "scenarios";
    return Paths.get(
      testResourcesPath,
      scenariosFolder,
      enteredDirectoryPath.replaceAll("^/+", "").replaceAll("/+$", ""),
      FileUtils.SCENARIO_FILE_NAME
    ).toString();
  }

  private static boolean isScenarioAlreadyExists(final String filePathToCreate) {
    File file = new File(filePathToCreate);
    return file.exists();
  }

  private static VirtualFile createAllParentDirectoriesInVFS(final String filePathToCreate) {
    try {
      return VfsUtil.createDirectories(Paths.get(filePathToCreate).getParent().toString());
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private static void createAndOpenFileFromTemplate(final VirtualFile parentDirectory) {
    Project activeProject = ActiveProjectHolder.getActiveProject();
    PsiDirectory directory = PsiManager.getInstance(activeProject).findDirectory(parentDirectory);
    FileTemplate template = FileTemplateManager.getInstance(activeProject)
      .getInternalTemplate(FileTemplateManager.INTERNAL_SCENARIO_TEMPLATE_NAME);

    if (directory == null) {
      return;
    }

    try {
      PsiFile file = FileTemplateUtil.createFromTemplate(
        template,
        "scenario",
        null,
        directory
      ).getContainingFile();

      FileEditorManager.getInstance(activeProject).openFile(file.getVirtualFile(), true);
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
    RequestSender.sendIdeEventRequest("TEST_CREATION");
  }

}
