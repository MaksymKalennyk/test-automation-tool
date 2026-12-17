// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.multipartFile;

import com.intellij.openapi.fileEditor.impl.shared.constants.FolderName;
import com.intellij.openapi.fileEditor.impl.shared.event.PendingScenarioFileChangesFlushListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.psi.PsiDirectory;
import com.intellij.psi.PsiFile;

import java.util.*;

public final class MultipartFileReferenceUtil {

  /**
   * True if the file is a scenario.xml located somewhere under resources/scenarios.
   */
  public static boolean isScenarioXmlFile(final PsiFile file) {
    if (file == null || !FileUtils.SCENARIO_FILE_NAME.equals(file.getName())) {
      return false;
    }
    PsiDirectory dir = file.getParent();
    return dir != null && isUnderScenariosRoot(dir);
  }

  /**
   * True if the directory is the scenarios root itself, or anything nested below it.
   */
  public static boolean isUnderScenariosRoot(final PsiDirectory dir) {
    PsiDirectory currentDir = dir;
    while (currentDir != null) {
      if (FolderName.SCENARIOS_FOLDER_NAME.equals(currentDir.getName())) {
        return true;
      }
      currentDir = currentDir.getParentDirectory();
    }
    return false;
  }

  /**
   * Does up from {@param fromFile}'s directory until a scenario.xml is found in the
   * current directory or any parent directory.
   */
  public static PsiFile findScenarioXmlUpwards(final PsiFile fromFile) {
    if (fromFile == null) {
      return null;
    }
    PsiDirectory dir = fromFile.getParent();
    return findScenarioXmlUpwards(dir);
  }

  private static PsiFile findScenarioXmlUpwards(final PsiDirectory fromDir) {
    PsiDirectory currentDir = fromDir;
    while (currentDir != null) {
      PsiFile scenario = currentDir.findFile(FileUtils.SCENARIO_FILE_NAME);
      if (scenario != null) {
        return scenario;
      }
      String resourcesPath = getResourcesFolderNameOfScenariosIfEmpty();
      if (resourcesPath.equals(currentDir.getName())) {
        return null;
      }
      currentDir = currentDir.getParentDirectory();
    }
    return null;
  }

  /**
   * All file names visible to a scenario: own folder + every nested subfolder.
   */
  public static List<String> collectVisibleForScenarioFileNames(final PsiDirectory scenarioDir) {
    List<String> names = new ArrayList<>();
    Deque<PsiDirectory> filesStack = new ArrayDeque<>();
    filesStack.push(scenarioDir);
    while (!filesStack.isEmpty()) {
      PsiDirectory dir = filesStack.pop();
      for (PsiFile file : dir.getFiles()) {
        if (!FileUtils.SCENARIO_FILE_NAME.equals(file.getName())) {
          names.add(file.getName());
        }
      }
      Collections.addAll(filesStack, dir.getSubdirectories());
    }
    return names;
  }

  private static String getResourcesFolderNameOfScenariosIfEmpty() {
    String resourcePathFromHolder = ActiveProjectHolder.getResourcePath();
    return (resourcePathFromHolder != null && StringUtil.isNotEmpty(resourcePathFromHolder))
           ? resourcePathFromHolder.substring(resourcePathFromHolder.lastIndexOf("/") + 1)
           : FolderName.SCENARIOS_FOLDER_NAME;
  }

  public static void notifyThatScenarioFileWillBeChanged(final Project project) {
    PendingScenarioFileChangesFlushListener publisher = project.getMessageBus().syncPublisher(PendingScenarioFileChangesFlushListener.TOPIC);
    publisher.flushPendingScenarioFileChanges();
  }
}
