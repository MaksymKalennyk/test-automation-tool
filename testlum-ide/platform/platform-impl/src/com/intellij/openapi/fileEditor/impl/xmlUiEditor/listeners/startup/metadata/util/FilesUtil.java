// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FilesUtil {

  public static Path buildPath(final String initialFolder, final String... folders) {
    return Paths.get(initialFolder, folders).normalize();
  }

  public static Path getResolvedPath(final String basePath, final String relativePath) {
    String cleanRelative = relativePath.startsWith("/") ? relativePath.substring(1) : relativePath;
    return Path.of(basePath).resolve(cleanRelative).normalize();
  }

  public static List<Path> findFilesRecursivelyWithinDirectory(final Path startDirPath, final String fileName) {
    try (Stream<Path> walkStream = Files.walk(startDirPath)) {
      return walkStream
        .filter(Files::isRegularFile)
        .filter(p -> p.getFileName().toString().equals(fileName))
        .collect(Collectors.toList());
    } catch (IOException e) {
      return Collections.emptyList();
    }
  }

  public static List<Path> findFilesRecursivelyWithinDirectoryByExtension(final Path startDirPath, final String fileExtension) {
    try (Stream<Path> walkStream = Files.walk(startDirPath)) {
      return walkStream
        .filter(Files::isRegularFile)
        .filter(p -> resolveFileExtension(p).equals(fileExtension))
        .collect(Collectors.toList());
    } catch (IOException e) {
      return Collections.emptyList();
    }
  }

  private static String resolveFileExtension(final Path filePath) {
    String pathAsString = filePath.toString();
    int lastDotIndex = pathAsString.lastIndexOf('.');
    if (lastDotIndex > 0 && lastDotIndex < pathAsString.length() - 1) {
      return pathAsString.substring(lastDotIndex);
    } else {
      return "";
    }
  }

  public static String getFileNameWithoutExtension(final Path filePath) {
    if (filePath == null) {
      return null;
    }

    Path fileNameWithExtension = filePath.getFileName();
    if (fileNameWithExtension == null) {
      return "";
    }

    String fileName = fileNameWithExtension.toString();

    int lastDotIndex = fileName.lastIndexOf('.');

    if (lastDotIndex == -1) {
      return fileName;
    }

    return fileName.substring(0, lastDotIndex);
  }

  public static String computeFileNameFromLocatorAttribute(final String locatorAttributeValue) {
    if (locatorAttributeValue == null) {
      return "";
    }
    int firstDotIndex = locatorAttributeValue.indexOf('.');
    if (firstDotIndex == -1) {
      return "";
    }

    return locatorAttributeValue.substring(0, firstDotIndex);
  }

  public static String computeLocatorIdFromLocatorAttribute(final String locatorAttributeValue) {
    if (locatorAttributeValue == null) {
      return "";
    }
    int firstDotIndex = locatorAttributeValue.indexOf('.');
    if (firstDotIndex == -1) {
      return "";
    }

    return locatorAttributeValue.substring(firstDotIndex + 1);
  }

  public static String addExtensionToFileName(final String fileName, final String extension) {
    return fileName.concat(extension);
  }



}
