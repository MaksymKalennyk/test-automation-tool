// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.tags;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ConfigFileChangeListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ProgramArgumentsChangedListener;
import com.intellij.openapi.project.Project;

import java.nio.file.Path;
import java.util.WeakHashMap;

/**
 * Handler which runs after project startup. Fetches available tags from
 * global config file and sets them on the {@code SettingsTagsHolder}'s map.
 */
public final class SettingsTagHandler {

  public static final String GLOBAL_CONFIG_FILE_FALLBACK = "global-config.xml";
  private static final WeakHashMap<Project, Boolean> subscriptionsMap = new WeakHashMap<>();

  public static void executeSettingsTagCollection(Project project) {
    UIUtils.executeSafelyInEDTAsynchronously(() -> parseTags());
    startSubscriptionsIfNeeded(project);
  }

  private static void startSubscriptionsIfNeeded(Project project) {
    if(!subscriptionsMap.containsKey(project)) {
      startProgramArgumentsChangeSubscription();
      startGlobalConfigFilesChangeSubscription(project);
      subscriptionsMap.put(project, Boolean.TRUE);
    }
  }

  private static void parseTags() {
    Path path = getGlobalConfigFile();
    SettingsTagsHolder.setTags(SettingsTagXmlDataCollector.retrieveTagsFromGlobalConfig(path));
  }

  private static Path getGlobalConfigFile() {
    Path globalConfigFilePath = readGlobalConfigFileName();
    if(globalConfigFilePath == null || globalConfigFilePath.toString().isEmpty()) {
      globalConfigFilePath = Path.of(ActiveProjectHolder.getResourcePath(), GLOBAL_CONFIG_FILE_FALLBACK);
    }
    return globalConfigFilePath;
  }

  private static Path readGlobalConfigFileName() {
    return ActiveProjectHolder.getGlobalConfigPath();
  }

  /**
   * Starts a subscription to listen for event {@link ConfigFileChangeListener}
   * (that triggers when content of config file changes) and updates the list of tags.
   */
  private static void startGlobalConfigFilesChangeSubscription(Project project) {
    project.getMessageBus().connect()
          .subscribe(ConfigFileChangeListener.TOPIC, new ConfigFileChangeListener() {
      @Override
      public void configFileChanged() {
        parseTags();
      }
    });
  }

  /**
   * Starts the subscription to listen for changes in program arguments and updates the tags list
   * accordingly.
   * <p>
   * This method subscribes to the {@link ProgramArgumentsChangedListener#TOPIC} event that is
   * getting triggered when the program arguments change.
   * <p>
   * This subscription ensures that the tags list remains consistent with any changes in the program arguments
   * passed to the application.
   */
  private static void startProgramArgumentsChangeSubscription() {
    ActiveProjectHolder.getActiveProject().getMessageBus().connect().subscribe(ProgramArgumentsChangedListener.TOPIC, () -> {
      ActiveProjectHolder.getActiveProject().save();
      parseTags();
    });
  }
}
