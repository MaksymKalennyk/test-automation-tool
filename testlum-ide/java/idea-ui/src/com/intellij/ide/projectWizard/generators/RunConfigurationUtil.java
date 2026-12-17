// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.generators;
import com.intellij.execution.RunManager;
import com.intellij.execution.RunnerAndConfigurationSettings;
import com.intellij.execution.application.ApplicationConfiguration;
import com.intellij.execution.configurations.ConfigurationFactory;
import com.intellij.execution.configurations.ConfigurationType;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.execution.configurations.ConfigurationTypeUtil;

public class RunConfigurationUtil {

  public static void createMainClassRunConfiguration(Project project, String mainClassName) {
    RunManager runManager = RunManager.getInstance(project);
    ConfigurationType javaApplicationType = ConfigurationTypeUtil.findConfigurationType("Application");

    if (javaApplicationType == null) {
      System.out.println("Failed to find Application run configuration type.");
      return;
    }

    ConfigurationFactory factory = javaApplicationType.getConfigurationFactories()[0];
    RunnerAndConfigurationSettings settings = runManager.createConfiguration("Run " + mainClassName, factory);

    ApplicationConfiguration config = (ApplicationConfiguration) settings.getConfiguration();
    config.setMainClassName(mainClassName);
    config.setModule(ModuleManager.getInstance(project).getModules()[0]);
    config.setWorkingDirectory(project.getBasePath());

    runManager.addConfiguration(settings);
    runManager.setSelectedConfiguration(settings);
    System.out.println("Run configuration for " + mainClassName + " created!");
  }
}