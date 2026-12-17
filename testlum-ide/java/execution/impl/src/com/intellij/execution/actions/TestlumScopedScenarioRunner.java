// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.execution.actions;

import com.intellij.execution.*;
import com.intellij.execution.application.ApplicationConfiguration;
import com.intellij.execution.configurations.ConfigurationFactory;
import com.intellij.execution.configurations.RunConfiguration;
import com.intellij.execution.executors.DefaultRunExecutor;
import com.intellij.execution.runners.ExecutionEnvironmentBuilder;
import com.intellij.ide.recorder.http.RequestSender;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.actions.ScenariosWithScopeRunning;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;

import java.io.File;
import java.nio.file.Path;

@Service
public final class TestlumScopedScenarioRunner implements ScenariosWithScopeRunning {

  private final RequestSender requestSender = new RequestSender();

  @Override
  public void runScenariosWithScopeAction(final String scenarioScopePath) {
    Project activeProject = ActiveProjectHolder.getActiveProject();
    RunManager runManager = RunManager.getInstance(activeProject);
    RunnerAndConfigurationSettings settings = runManager.findConfigurationByName("Run Testlum");
    if (settings == null) {
      return;
    }

    RunConfiguration config = settings.getConfiguration();
    if (!(config instanceof ApplicationConfiguration original)) {
      return;
    }

    try {
      ConfigurationFactory factory = config.getFactory();

      RunnerAndConfigurationSettings tempSettings =
        runManager.createConfiguration("Testlum Scoped", factory);
      ApplicationConfiguration tempConfig = (ApplicationConfiguration) tempSettings.getConfiguration();

      tempConfig.setModule(original.getConfigurationModule().getModule());
      tempConfig.setMainClassName(original.getMainClassName());
      tempConfig.setWorkingDirectory(original.getWorkingDirectory());
      tempConfig.setShortenCommandLine(ShortenCommandLine.MANIFEST);
      tempConfig.setProgramParameters(buildNewProgramArguments(scenarioScopePath));

      ExecutionEnvironmentBuilder builder =
        ExecutionEnvironmentBuilder.create(DefaultRunExecutor.getRunExecutorInstance(), tempSettings);
      ExecutionManager.getInstance(activeProject).restartRunProfile(builder.build());
    }
    catch (ExecutionException ex) {
      throw new RuntimeException(ex);
    }
  }

  @Override
  public String determineScenarioScope(final String scenarioAbsolutePath, final boolean isScenarioFilePath) {
    if (isScenarioFilePath) {
      return constructScenarioScopeArgumentFromScenarioFilePath(scenarioAbsolutePath);
    }

    return constructScenarioScopeArgumentFromFolder(scenarioAbsolutePath);
  }

  private static String buildNewProgramArguments(final String scenarioScopePath) {
    String resourcePath = ActiveProjectHolder.getResourcePath();
    Path globalConfigPath = ActiveProjectHolder.getGlobalConfigPath();

    String configFileName = globalConfigPath.getFileName().toString();

    String configParameter   = "-c=" + configFileName;
    String resourceParameter = "-p=" + resourcePath;
    String scenarioParameter = "-s=" + scenarioScopePath;

    return configParameter + " " + resourceParameter + " " + scenarioParameter;
  }

  private static String constructScenarioScopeArgumentFromFolder(final String folderAbsolutePath) {
    String normalized = folderAbsolutePath.replace("\\", "/");
    String marker = "/scenarios";

    int idx = normalized.indexOf(marker);
    if (idx < 0) {
      throw new IllegalArgumentException("Path does not contain /scenarios: " + folderAbsolutePath);
    }

    return normalized.substring(idx + marker.length());
  }

  private static String constructScenarioScopeArgumentFromScenarioFilePath(final String scenarioAbsolutePath) {
    String normalized = scenarioAbsolutePath.replace("\\", "/");
    String marker = "/scenarios/";
    int idx = normalized.indexOf(marker);

    if (idx < 0) {
      throw new IllegalArgumentException("Path does not contain /scenarios/: " + scenarioAbsolutePath);
    }

    String subPath = normalized.substring(idx + marker.length(), normalized.lastIndexOf("/scenario.xml"));

    return File.separator + subPath;
  }


}
