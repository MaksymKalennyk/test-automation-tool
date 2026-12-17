// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.file;

import com.intellij.ide.recorder.http.RequestSender;
import com.intellij.ide.recorder.util.constant.FileName;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.util.containers.ContainerUtil;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.intellij.ide.recorder.file.FileUtil.getFileChecksum;
import static com.intellij.ide.recorder.util.constant.FileName.SCENARIO_FILE_NAME;

public class FileExtractor {

  private final FolderExtractor folderExtractor = FolderExtractor.getInstance();
  private final RequestSender requestSender = new RequestSender();

  public Pair<List<String>, List<String>> collectAllScenarioFilesPathToSend(final Map<String, String> scenariosPathToChecksumMap,
                                                                            final Path currentScenarioPath) {
    boolean isInitialMapEmpty = scenariosPathToChecksumMap.isEmpty();
    Map<String, String> scenariosToDeleteMap = new HashMap<>(scenariosPathToChecksumMap);
    Map<String, String> updatedScenariosMap = new HashMap<>(scenariosPathToChecksumMap);
    scenariosPathToChecksumMap.clear();
    folderExtractor.getScenariosFoldersPath().forEach(scenariosFolderPath -> {
      List<String> scenarioFilesPathFromResourcesDirectory = findScenarioFilesPath(scenariosFolderPath, currentScenarioPath);
      scenarioFilesPathFromResourcesDirectory.forEach(scenarioFilePathFromResourceFolder -> {
        scenariosPathToChecksumMap.put(scenarioFilePathFromResourceFolder, getFileChecksum(scenarioFilePathFromResourceFolder));
      });
    });
    List<String> deletedScenariosMap = deleteScenariosFromServer(scenariosPathToChecksumMap, scenariosToDeleteMap);
    if (isInitialMapEmpty) {
      return Pair.of(ContainerUtil.map(scenariosPathToChecksumMap.entrySet(), entry -> entry.getKey()), deletedScenariosMap);
    }
    return Pair.of(getUpdatedScenariosPath(scenariosPathToChecksumMap, updatedScenariosMap, deletedScenariosMap), deletedScenariosMap);
  }

  public List<String> collectAllLocatorsFilesPathToSend(final Map<String, String> locatorsPathToChecksumMap) {
    boolean isInitialMapEmpty = locatorsPathToChecksumMap.isEmpty();
    Map<String, String> locatorsToDeleteMap = new HashMap<>(locatorsPathToChecksumMap);
    Map<String, String> updatedLocatorsMap = new HashMap<>(locatorsPathToChecksumMap);
    locatorsPathToChecksumMap.clear();
    folderExtractor.getLocatorsFoldersPath().forEach(locatorsFolderPath -> {
      List<String> locatorsFilesPathFromResourcesDirectory = findLocatorFilesPath(locatorsFolderPath);
      locatorsFilesPathFromResourcesDirectory.forEach(locatorFilePathFromResourceFolder -> {
        locatorsPathToChecksumMap.put(locatorFilePathFromResourceFolder, getFileChecksum(locatorFilePathFromResourceFolder));
      });
    });
    Map<String, String> deletedLocatorsMap = deleteLocatorsFromServer(locatorsPathToChecksumMap, locatorsToDeleteMap);
    if (isInitialMapEmpty) {
      return ContainerUtil.map(locatorsPathToChecksumMap.entrySet(), entry -> entry.getKey());
    }
    return getUpdatedLocatorsPath(updatedLocatorsMap, deletedLocatorsMap);
  }

  public Optional<String> extractUIFileFromConfig(File directory) {
    File[] files = directory.listFiles();

    if (files != null) {
      for (File file : files) {
        if (file.isFile()) {
          if (file.getName().equalsIgnoreCase(GlobalConfigConstants.UI_SETTINGS_FILE_NAME)) {
            String websiteUrl = new FileXMLParser().extractURLFromUIFile(file);
            if (websiteUrl != null) {
              return Optional.of(websiteUrl);
            }
          }
        } else {
          Optional<String> result = extractUIFileFromConfig(file);
          if (result.isPresent()) {
            return result;
          }
        }
      }
    }

    return Optional.empty();
  }

  private List<String> deleteScenariosFromServer(final Map<String, String> scenariosPathToChecksumMap,
                                                        final Map<String, String> scenariosToDeleteMap) {
    scenariosToDeleteMap.keySet().removeAll(scenariosPathToChecksumMap.keySet());
    return scenariosToDeleteMap.keySet().stream().toList();
  }

  private Map<String, String> deleteLocatorsFromServer(final Map<String, String> locatorsPathToChecksumMap,
                                                       final Map<String, String> locatorsToDeleteMap) {
    locatorsToDeleteMap.keySet().removeAll(locatorsPathToChecksumMap.keySet());
    requestSender.sendDeleteLocatorRequest(locatorsToDeleteMap.keySet());
    return locatorsToDeleteMap;
  }

  private static List<String> getUpdatedScenariosPath(final Map<String, String> scenariosPathToChecksumMap,
                                                      final Map<String, String> updatedScenariosMap,
                                                      final List<String> deletedScenariosMap) {
    deletedScenariosMap.forEach(updatedScenariosMap.keySet()::remove);

    List<String> updatedScenariosPath = updatedScenariosMap.entrySet().stream()
      .filter(e -> !e.getValue().equals(scenariosPathToChecksumMap.get(e.getKey())))
      .map(m -> m.getKey())
      .collect(Collectors.toList());

    scenariosPathToChecksumMap.keySet().stream()
      .filter(key -> !updatedScenariosMap.containsKey(key))
      .forEach(key -> updatedScenariosPath.add(key));

    return updatedScenariosPath;
  }

  private static List<String> getUpdatedLocatorsPath(final Map<String, String> updatedLocatorsMap,
                                                     final Map<String, String> deletedLocatorsMap) {
    return ContainerUtil.filter(updatedLocatorsMap.keySet(), key -> !deletedLocatorsMap.containsKey(key));
  }

  private List<String> findScenarioFilesPath(final String startDir, final Path currentScenarioFilePath) {
    String projectName = folderExtractor.getProjectName();
    Path startPath = Paths.get(startDir);

    try (Stream<Path> stream = Files.walk(startPath)) {
      return stream
        .parallel()
        .filter(Files::isRegularFile)
        .filter(path -> path.getFileName().toString().equals(FileUtils.SCENARIO_FILE_NAME))
        .filter(path -> path.equals(currentScenarioFilePath))
        .map((Path fullPath) -> getFilePathFromResourceFolder(fullPath, projectName))
        .collect(Collectors.toList());
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private List<String> findLocatorFilesPath(final String startDir) {
    String projectName = folderExtractor.getProjectName();
    Path startPath = Paths.get(startDir);
    try (Stream<Path> stream = Files.walk(startPath)) {
      return stream
        .filter(Files::isRegularFile)
        .map((Path fullPath) -> getFilePathFromResourceFolder(fullPath, projectName))
        .collect(Collectors.toList());
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private static String getFilePathFromResourceFolder(final Path fullPath, final String projectName) {
    String escapedSeparator = File.separator.equals("\\") ? "\\\\" : File.separator;

    String regex = escapedSeparator + projectName + escapedSeparator + "(.*)";
    Pattern pattern = Pattern.compile(regex);

    Matcher matcher = pattern.matcher(fullPath.toString());
    if (matcher.find()) {
      return File.separator + matcher.group(1);
    }
    // TODO: handle exception
    throw new RuntimeException();
  }
}
