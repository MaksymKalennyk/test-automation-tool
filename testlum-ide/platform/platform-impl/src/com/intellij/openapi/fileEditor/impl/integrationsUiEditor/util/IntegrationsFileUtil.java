// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ProgramArgumentUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.text.StringUtil;
import org.w3c.dom.Document;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class IntegrationsFileUtil {

  public static final String CONFIG_DIR = "config";
  public static final String INTEGRATION_FILE_NAME = "integration.xml";
  public static final String SCENARIOS_DIR_NAME = "scenarios";

  public static boolean isIntegrationsFile(Path path, Project project) {
    if (path == null) {
      return false;
    }
    String resourcePath = getResourceDirPath(project);
    if (StringUtil.isEmpty(resourcePath)) {
      return false;
    }
    Path configPath = Path.of(resourcePath, CONFIG_DIR).normalize();
    Path normalizedFilePath = path.normalize();
    boolean isFileInsideConfigFolder = normalizedFilePath.startsWith(configPath);
    boolean isIntegrationFileName = normalizedFilePath.getFileName() != null
                                    && INTEGRATION_FILE_NAME.equals(normalizedFilePath.getFileName().toString());
    return isFileInsideConfigFolder && isIntegrationFileName;
  }

  private static String getResourceDirPath(Project project) {
    String fromArguments = ActiveProjectHolder.getResourcePath(project);
    if (StringUtil.isNotEmpty(fromArguments) && Files.exists(Path.of(fromArguments))) {
      return fromArguments;
    }
    if (project != null && StringUtil.isNotEmpty(project.getBasePath())) {
      Path fallback = Path.of(project.getBasePath(), ProgramArgumentUtil.BASE_PROJECT_DIR);
      if (Files.exists(fallback)) {
        return fallback.toString();
      }
    }
    return null;
  }

  public static String getFileNameFromPath(Path filePath) {
    String strPath = FileUtils.toRelativeUnixPath(filePath);
    String scenarioDirName = FileUtils.VFS_SEPARATOR + SCENARIOS_DIR_NAME + FileUtils.VFS_SEPARATOR;
    int indexAfterScenarioDirOccurrence = strPath.lastIndexOf(scenarioDirName) + scenarioDirName.length();
    return strPath.substring(indexAfterScenarioDirOccurrence);
  }

  public static List<Path> getIntegrationFiles() {
    Path configDir = getConfigDirPath();
    try (Stream<Path> pathStream = Files.walk(configDir)) {
      return pathStream
        .filter(Files::isRegularFile)
        .filter(path -> path.toString().endsWith(INTEGRATION_FILE_NAME))
        .toList();
    } catch (IOException e) {
      System.err.println(e.getMessage());
    }
    return Collections.emptyList();
  }

  private static Path getConfigDirPath() {
    String resourcePath = ActiveProjectHolder.getResourcePath();
    return Paths.get(resourcePath, CONFIG_DIR);
  }

  public static Document getDomDocumentFromPath(Path filePath) {
    try {
      com.intellij.openapi.editor.Document uiDocument = FileUtils.getDocumentFromPath(filePath);
      String content= uiDocument.getText();
      return DOMUtil.parseStringIntoDocument(content);
    } catch (Exception e) {
      System.err.println("Cannot load document: " + e.getMessage());
      return null;
    }
  }
}
