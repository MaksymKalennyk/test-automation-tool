// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ProgramArgumentsCollector;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.text.StringUtil;

import java.nio.file.Path;

public final class ActiveProjectHolder {

  private static Project activeProject;
  private static Path globalConfigPath;
  private static String resourcePath;

  private ActiveProjectHolder() {
  }

  public static Project getActiveProject() {
    return activeProject;
  }

  public static void setActiveProject(Project project) {
    activeProject = project;
  }

  public static Path getGlobalConfigPath() {
    return globalConfigPath;
  }

  public static void setGlobalConfigPath(Path globalConfigPath) {
    ActiveProjectHolder.globalConfigPath = globalConfigPath;
  }

  public static String getResourcePath() {
    return resourcePath;
  }

  public static String getResourcePath(Project project) {
    boolean needsRecollect = resourcePath == null
                             || (project != null && StringUtil.isNotEmpty(project.getBasePath())
                                 && !Path.of(resourcePath).normalize().startsWith(Path.of(project.getBasePath()).normalize()));
    if (needsRecollect) {
      ProgramArgumentsCollector.collectProgramArguments(project);
    }
    return resourcePath;
  }

  public static void setResourcePath(String resourcePath) {
    ActiveProjectHolder.resourcePath = resourcePath;
  }
}
