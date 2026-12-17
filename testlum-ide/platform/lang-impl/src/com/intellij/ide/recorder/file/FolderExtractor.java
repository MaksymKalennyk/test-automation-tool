// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.file;


import com.intellij.openapi.fileEditor.impl.shared.constants.FolderName;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.util.containers.ContainerUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.intellij.openapi.fileEditor.impl.shared.constants.FolderName.PAGES_FOLDER_NAME;

public class FolderExtractor {

  private static volatile FolderExtractor instance;
  private String projectName;
  private String projectBaseDir;
  private List<String> locatorsFoldersPath;
  private List<String> scenariosFoldersPath;

  private FolderExtractor() {

  }

  public static FolderExtractor getInstance() {
    FolderExtractor result = instance;
    if (result != null) {
      return result;
    }
    synchronized (FolderExtractor.class) {
      if (instance == null) {
        instance = new FolderExtractor();
      }
      return instance;
    }
  }

  public void findScenariosDirectoryPath() {
    String projectBasePath = ActiveProjectHolder.getActiveProject().getBasePath();
    List<File> scenariosDirectory = findScenariosDirectory(new File(Objects.requireNonNull(projectBasePath)));
    List<String> scenariosFoldersPath = ContainerUtil.map(scenariosDirectory, scenarioDirectory -> scenarioDirectory.getPath());
    instance.setScenariosFoldersPath(scenariosFoldersPath);
  }

  public void findLocatorsDirectoryPath() {
    String projectBasePath = ActiveProjectHolder.getActiveProject().getBasePath();
    List<File> locatorsDirectory = findLocatorsDirectory(new File(Objects.requireNonNull(projectBasePath)));
    List<String> locatorsFoldersPath = ContainerUtil.map(locatorsDirectory, FolderExtractor::getPagesPath);
    instance.setLocatorsFoldersPath(locatorsFoldersPath);
  }

  private static String getPagesPath(final File locatorsFolder) {
    return locatorsFolder.getPath() + FileUtils.VFS_SEPARATOR + PAGES_FOLDER_NAME;
  }

  private static List<File> findScenariosDirectory(final File directory) {
    List<File> foundDirectories = new ArrayList<>();
    File[] files = directory.listFiles();

    if (files != null) {
      for (File file : files) {
        if (file.isDirectory()) {
          if (file.getName().equalsIgnoreCase(FolderName.SCENARIOS_FOLDER_NAME)) {
            foundDirectories.add(file);
          }
          foundDirectories.addAll(findScenariosDirectory(file));
        }
      }
    }

    return foundDirectories;
  }

  private static List<File> findLocatorsDirectory(final File directory) {
    List<File> foundDirectories = new ArrayList<>();
    File[] files = directory.listFiles();

    if (files != null) {
      for (File file : files) {
        if (file.isDirectory()) {
          if (file.getName().equalsIgnoreCase(FolderName.LOCATORS_FOLDER_NAME)) {
            foundDirectories.add(file);
          }
          foundDirectories.addAll(findLocatorsDirectory(file));
        }
      }
    }

    return foundDirectories;
  }

  public List<String> getLocatorsFoldersPath() {
    return locatorsFoldersPath;
  }

  private void setLocatorsFoldersPath(final List<String> locatorsFoldersPath) {
    this.locatorsFoldersPath = locatorsFoldersPath;
  }

  public List<String> getScenariosFoldersPath() {
    return scenariosFoldersPath;
  }

  private void setScenariosFoldersPath(final List<String> scenariosFoldersPath) {
    this.scenariosFoldersPath = scenariosFoldersPath;
  }

  public String getProjectName() {
    return ActiveProjectHolder.getActiveProject().getName();
  }

  private void setProjectName(String projectName) {
    this.projectName = projectName;
  }

  public String getProjectBaseDir() {
    return ActiveProjectHolder.getActiveProject().getBasePath();
  }

  private void setProjectBaseDir(String projectBaseDir) {
    this.projectBaseDir = projectBaseDir;
  }
}
