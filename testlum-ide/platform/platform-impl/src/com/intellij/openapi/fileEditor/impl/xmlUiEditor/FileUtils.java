// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor;

import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants;
import com.intellij.openapi.util.Key;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VfsUtilCore;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testFramework.LightVirtualFile;
import com.intellij.testlum.impl.TestlumProjectDataBundle;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import java.util.Arrays;
import java.util.function.BiPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static java.nio.charset.StandardCharsets.UTF_8;


public class FileUtils {

  public static final String SCENARIO_FILE_NAME = "scenario.xml";
  public static final String VFS_SEPARATOR = "/";
  public static final String XML_FILE_EXTENSION = ".xml";
  public static final String CSV_FILE_EXTENSION = ".csv";
  private static final String DUPLICATE_FILENAME = "The %s folder and its subfolders contain "
                                                   + "files with duplicate filenames - %s. Each file should have a unique name";
  public static final Key<Boolean> RAW_INPUT_FILE_KEY = Key.create("testlum.raw.input.file");

  public static Document getDocumentFromPath(Path filePath) {
    String absolutePath = filePath.toAbsolutePath().toString();
    VirtualFile file = LocalFileSystem.getInstance().refreshAndFindFileByPath(absolutePath);
    return getDocumentFromFile(file);
  }

  public static Document getDocumentFromFile(VirtualFile file) {
    if (file == null) {
      System.err.println("VirtualFile not found");
      return null;
    }
    return ReadAction.compute(() -> FileDocumentManager.getInstance().getDocument(file));
  }

  /**
   * Finds the specified directory starting from the base project directory.
   * This method traverses the directory structure to locate the first directory with the given name.
   *
   * @param baseDirectory the base directory of the project
   * @return the path to the specified directory, or null if not found
   */
  public static Path findDirectory(Path baseDirectory, String dirName) {
    try (Stream<Path> pathStream = Files.walk(baseDirectory)) {
      return pathStream
        .filter(Files::isDirectory)
        .filter(path -> path.getFileName().toString().equalsIgnoreCase(dirName))
        .findFirst()
        .orElseThrow();
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
    return null;
  }

  /**
   * Finds the specified file starting from the base project directory.
   * This method traverses the project structure to locate the first file with the given name.
   *
   * @param baseDirectory the base directory of the project
   * @return the path to the specified directory, or null if not found
   */
  public static Path findFile(Path baseDirectory, String fileName) {
    try (Stream<Path> pathStream = Files.walk(baseDirectory)) {
      return pathStream
        .filter(Files::isRegularFile)
        .filter(path -> path.getFileName().toString().equalsIgnoreCase(fileName))
        .findFirst()
        .orElseThrow();
    }
    catch (Exception e) {
      System.err.println(e.getMessage());
    }
    return null;
  }

  public static List<String> findXmlFilesInDir(Path componentDir) {
    try (Stream<Path> pathStream = Files.walk(componentDir)) {
      return pathStream
        .filter(Files::isRegularFile)
        .map(Path::toString)
        .filter(string -> string.endsWith(XML_FILE_EXTENSION))
        .toList();
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public static VirtualFile createVirtualFileForRawInput(VirtualFile scenarioFile, String fileType, int httpTagIndex) {
    String filePath = scenarioFile.getPath();
    String formattedPath = filePath.substring(1)
      .replaceAll("/", "-")
      .replaceAll(FileUtils.SCENARIO_FILE_NAME, String.format("raw_%d.%s", httpTagIndex, fileType));
    LightVirtualFile file = new LightVirtualFile(formattedPath);
    file.putUserData(RAW_INPUT_FILE_KEY, Boolean.TRUE);
    return file;
  }

  public static void writeProgramParametersToFileInIdeaDir(String programParameters, String fileName, String projectDirectory) {
      try {
        if (!StringUtil.isEmpty(projectDirectory)) {
          Path filePath = getIdeaFolderPath(fileName, projectDirectory);
          Files.write(filePath, List.of(parseParametersForXmlFileName(programParameters)), StandardCharsets.UTF_8);
        }
      }
      catch (Exception e) {
        System.err.println(e.getMessage());
      }
    }

  private static String parseParametersForXmlFileName(String programParameters) {
    Pattern configPattern = Pattern.compile(TestlumProjectDataBundle.message("input.parameters.file.regex"));
    Matcher matcher = configPattern.matcher(programParameters);
    return matcher.find() ? matcher.group() : "";
  }

  public static Optional<String> readContentFromIdeaDirectoryFile(String projectRoot, String fileName) {
      try {
        if (!StringUtil.isEmpty(projectRoot)) {
          Path filePath = getIdeaFolderPath(fileName, projectRoot);
          if (Files.exists(filePath)) return Optional.of(Files.readString(filePath, StandardCharsets.UTF_8).trim());
        }
      }
      catch (Exception e) {
        System.err.println(e.getMessage());
      }
    return Optional.empty();
  }

  public static VirtualFile getVirtualFileRepresentationFromPath(Path path){
    return LocalFileSystem.getInstance().findFileByIoFile(path.toFile());
  }

  private static Path getIdeaFolderPath(String fileName, String path) {
    return Path.of(path, ".idea", fileName);
  }

  public static VirtualFile saveAndGetFile(Path filePath) {
    VirtualFile file = LocalFileSystem.getInstance().refreshAndFindFileByPath(filePath.toString());
    if (file != null) {
      Document document = FileDocumentManager.getInstance().getDocument(file);
      if (document != null) {
        FileDocumentManager.getInstance().saveDocument(document);
      }
    }
    return file;
  }

  public static Map<String, File> collectFilesFromFolder(final File folder, final BiPredicate<File, String> filter) {
    return collectFilesFromFolder(folder, filter, true);
  }

  private static Map<String, File> collectFilesFromFolder(final File folder, final BiPredicate<File, String> filter, final boolean recursive) {
    Map<String, File> files = new HashMap<>();
    List<File> fileEntities = new ArrayList<>();
    listFiles(folder, fileEntities, recursive, filter)
      .forEach(file -> {
        files.computeIfPresent(file.getName(), (key, value) -> {
          throw new RuntimeException(String.format(DUPLICATE_FILENAME, folder.getName(), file.getName()));
        });
        files.put(file.getName(), file);
      });
    return Collections.unmodifiableMap(files);
  }

  public static List<File> listFiles(File directory, List<File> files, boolean recursive, BiPredicate<File, String> filter) {
    File[] listFiles = directory.listFiles();
    if (listFiles != null) {
      List<File> dirs = recursive ? new ArrayList() : null;
      Arrays.stream(listFiles).forEach((f) -> {
        if (recursive && f.isDirectory()) {
          dirs.add(f);
        } else if (f.isFile() && filter.test(directory, f.getName())) {
          files.add(f);
        }

      });
      if (recursive) {
        dirs.forEach((d) -> listFiles(d, files, true, filter));
      }
    }
    return files;
  }

  public static String getRelativePathStartingFromDir(VirtualFile file, String newFileName, String dirName) {
    VirtualFile variationsDir = file.getParent();
    while (variationsDir != null && !variationsDir.getName().equals(dirName)) {
      variationsDir = variationsDir.getParent();
    }
    if (variationsDir == null || variationsDir.get() == null) {
      return null;
    }
    VirtualFile ancestor = variationsDir.getParent();
    String relativePathToParent = VfsUtilCore.getRelativePath(file.getParent(), ancestor);
    return relativePathToParent != null ?
           VFS_SEPARATOR + relativePathToParent + VFS_SEPARATOR + newFileName : null;
  }

  public static void writeToPhysicalFile(String content, VirtualFile file) {
    WriteCommandAction.runWriteCommandAction(null, () -> {
      try {
        file.setBinaryContent(content.getBytes(UTF_8));
        VfsUtil.markDirtyAndRefresh(true, false, false, file);
      } catch (IOException e) {
        e.printStackTrace();
      }
    });
  }

  public static Optional<VirtualFile> getScreenshotFile(String imagePath, XmlPreviewFileEditor fileEditor) {
    VirtualFile parentDir = fileEditor.getFile().getParent();
    try (Stream<Path> pathStream = Files.walk(parentDir.toNioPath())) {
      return pathStream
        .filter(Files::isRegularFile)
        .filter(path -> path.getFileName().toString().equalsIgnoreCase(imagePath))
        .findFirst()
        .map(LocalFileSystem.getInstance()::findFileByNioFile);
    }
    catch (IOException e) {
      System.err.println(e.getMessage());
    }
    return Optional.empty();
  }

  public static String toRelativeUnixPath(final Path relative) {
    return StreamSupport.stream(relative.spliterator(), false)
      .map(Path::toString)
      .collect(Collectors.joining("/"));
  }

  public static String extractFileNameFromPath(String filePath) {
    int lastSeparator = filePath.lastIndexOf("/");
    return lastSeparator >= 0 ? filePath.substring(lastSeparator + 1) : filePath;
  }

  public static String getFullyQualifiedScenarioPath(final String includedPath) {
    String fullScenarioPath = includedPath;
    fullScenarioPath = fullScenarioPath.startsWith(VFS_SEPARATOR) ? fullScenarioPath : VFS_SEPARATOR + fullScenarioPath;
    if (!fullScenarioPath.endsWith(SCENARIO_FILE_NAME)) {
      fullScenarioPath += fullScenarioPath.endsWith(VFS_SEPARATOR) ? SCENARIO_FILE_NAME : VFS_SEPARATOR + SCENARIO_FILE_NAME;
    }
    fullScenarioPath = ActiveProjectHolder.getResourcePath() + VFS_SEPARATOR
                       + CommonSuggestionConstants.SCENARIOS_FOLDER_NAME + fullScenarioPath;
    return fullScenarioPath;
  }

  public static String escapeHtml(final String s) {
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

  public static String cutLeadingSlash(final String name) {
    return name.startsWith(VFS_SEPARATOR) ? name.substring(1) : name;
  }

  public enum FileType {
    JSON("json"),
    HTML("html");

    private final String fileType;

    FileType(String fileType) {
      this.fileType = fileType;
    }

    public String getFileType() {
      return fileType;
    }

    @Override
    public String toString() {
      return fileType;
    }
  }
}

