// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments;

import com.intellij.execution.RunManager;
import com.intellij.execution.configurations.RunConfiguration;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.util.containers.ContainerUtil;
import org.apache.log4j.Logger;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.tags.SettingsTagHandler.GLOBAL_CONFIG_FILE_FALLBACK;

public class ProgramArgumentUtil {

  private static final String PARAMS_DELIMITER = " ";
  private static final String KEY_VALUE_PARAM_DELIMITER = "=";
  private static final String GLOBAL_CONFIG_PATH_KEY = "-c";
  private static final String GLOBAL_CONFIG_PATH_KEY_FULL = "--config";
  private static final String RESOURCES_PATH_KEY = "-p";
  private static final String RESOURCES_PATH_KEY_FULL = "--path";
  public static final String BASE_PROJECT_DIR = "resources";

  private static final Logger log = Logger.getLogger(ProgramArgumentUtil.class);

  public static boolean checkForMavenProperty(RunConfiguration runConfiguration) {
    return "Testlum".equals(runConfiguration.getName())
           && "MavenRunConfiguration".equals(runConfiguration.getType().getId());
  }

  public static void setProjectProgramArguments(Project project, RunConfiguration runConfiguration) {
    try {
      Method method = runConfiguration.getClass().getMethod("getProgramParameters");
      Object result = method.invoke(runConfiguration);
      if(result != null){
        String programArguments = result.toString();
        extractProgramArguments(programArguments);
        sendProgramArgumentsChangedEvent(project);
      }
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
  }

  private static void extractProgramArguments(String programArguments) {
    Map<String, String> programArgs = collectProgramArguments(programArguments);
    if(programArgs.containsKey(RESOURCES_PATH_KEY) || programArgs.containsKey(RESOURCES_PATH_KEY_FULL)){
      ActiveProjectHolder.setResourcePath(getResourcePath(programArgs));
    }
    if(programArgs.containsKey(GLOBAL_CONFIG_PATH_KEY) || programArgs.containsKey(GLOBAL_CONFIG_PATH_KEY_FULL)){
      ActiveProjectHolder.setGlobalConfigPath(getGlobalConfigPath(programArgs));
    }
  }

  public static void setMavenProgramArguments(Project project, RunConfiguration runConfiguration) {
    if (project != null && project.getBasePath() != null) {
      String resourcesDefaultFolder = project.getBasePath()
        .concat(File.separator)
        .concat(BASE_PROJECT_DIR);
      ActiveProjectHolder.setResourcePath(resourcesDefaultFolder);
      String globalConfigPath = resourcesDefaultFolder
        .concat(File.separator)
        .concat(GLOBAL_CONFIG_FILE_FALLBACK);
      ActiveProjectHolder.setGlobalConfigPath(Path.of(globalConfigPath));
      sendProgramArgumentsChangedEvent(project);
    }
  }

  private static Map<String, String> collectProgramArguments(String parameters) {
    Map<String, String> programArguments = new HashMap<>();
    try {
      for (String keyValuePair : parameters.split(PARAMS_DELIMITER)) {
        String[] keyValues = keyValuePair.split(KEY_VALUE_PARAM_DELIMITER);
        programArguments.put(keyValues[0].replaceAll("\"", ""), keyValues[1].replaceAll("\"", ""));
      }
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
    return programArguments;
  }


  private static Path getGlobalConfigPath(Map<String, String> args) {
    String fullResourcePath = getResourcePath(args);
    String globalConfigPath = args.containsKey(GLOBAL_CONFIG_PATH_KEY)
                              ? args.get(GLOBAL_CONFIG_PATH_KEY)
                              : args.get(GLOBAL_CONFIG_PATH_KEY_FULL);
    return Path.of(fullResourcePath, globalConfigPath);
  }

  private static String getResourcePath(Map<String, String> args) {
    return args.containsKey(RESOURCES_PATH_KEY)
           ? args.get(RESOURCES_PATH_KEY)
           : args.get(RESOURCES_PATH_KEY_FULL);
  }

  private static void sendProgramArgumentsChangedEvent(Project project) {
    try {
      project.getMessageBus()
        .syncPublisher(ProgramArgumentsChangedListener.TOPIC)
        .programArgumentsChanged();
    } catch (Throwable t) {
      if(!(t instanceof RuntimeException)) {
        throw t;
      } else {
        log.warn("No ProgramArgumentsChangedListener registered yet – skipping");
      }
    }
  }
}
