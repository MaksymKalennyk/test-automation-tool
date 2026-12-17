// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variation;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.project.Project;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class DataFilesCollector {

  private static final String VARIATIONS_FOLDER = "data";
  private static final String CSV_EXTENSION = ".csv";
  private static final String SQL_EXTENSION = ".sql";
  private static final String TXT_EXTENSION = ".txt";
  private static final String PARTIQL_EXTENSION = ".partiql";
  private static final String JSON_EXTENSION = ".json";
  private static final String BSON_EXTENSION = ".bson";

  public static List<String> getFilteredDataFiles(Project project, Predicate<Path> filterPredicate) {
    List<String> dataFiles = new ArrayList<>();
    Path dataDir = getDataDir(project);
      try (Stream<Path> walk = Files.walk(dataDir)) {
        dataFiles.addAll(walk.filter(Files::isRegularFile)
                             .filter(filterPredicate)
                             .map(DataFilesCollector::getFileNameFromPath)
                             .toList());
      } catch (IOException ex) {
        System.err.println("Error while traversing directory " + dataDir.getFileName().toString());
        ex.printStackTrace();
      }
    return dataFiles;
  }

  public static Path getDataDir(Project project) {
    return FileUtils.findDirectory(Path.of(Objects.requireNonNull(project.getBasePath())), VARIATIONS_FOLDER);
  }

  public static boolean isCSVFile(Path path) {
    return path.getFileName().toString().endsWith(CSV_EXTENSION);
  }

  public static boolean isDatasetCompatibleFile(Path path) {
    String fileName = path.getFileName().toString();
    return fileName.endsWith(SQL_EXTENSION) ||
           fileName.endsWith(TXT_EXTENSION) ||
           fileName.endsWith(PARTIQL_EXTENSION) ||
           fileName.endsWith(JSON_EXTENSION) ||
           fileName.endsWith(BSON_EXTENSION);
  }

  public static String getFileNameFromPath(Path filePath) {
    return filePath.getName(filePath.getNameCount() - 1).toString();
  }
}
