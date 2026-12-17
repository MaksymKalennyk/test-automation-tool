// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.var;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.psi.PsiManager;
import com.intellij.psi.xml.XmlFile;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ScenarioFilesUtil {

  private ScenarioFilesUtil() {}

  public static List<XmlFile> getAllScenarioFilesOfProject(final Project project) {
    String resourcePath = ActiveProjectHolder.getResourcePath();
    if (resourcePath == null) {
      return List.of();
    }
    VirtualFile scenariosRoot = VirtualFileManager.getInstance()
      .findFileByNioPath(Path.of(resourcePath, CommonSuggestionConstants.SCENARIOS_FOLDER_NAME));
    if (scenariosRoot == null || !scenariosRoot.isDirectory()) {
      return List.of();
    }
    PsiManager psiManager = PsiManager.getInstance(project);
    List<XmlFile> scenarioFiles = new ArrayList<>();
    collectScenarioFiles(scenariosRoot, psiManager, scenarioFiles);
    return scenarioFiles;
  }

  private static void collectScenarioFiles(final VirtualFile dir, final PsiManager psiManager, final List<XmlFile> scenarioFiles) {
    for (VirtualFile child : dir.getChildren()) {
      if (child.isDirectory()) {
        collectScenarioFiles(child, psiManager, scenarioFiles);
      } else if (FileUtils.SCENARIO_FILE_NAME.equals(child.getName())
                           && psiManager.findFile(child) instanceof XmlFile xmlFile) {
        scenarioFiles.add(xmlFile);
      }
    }
  }
}
