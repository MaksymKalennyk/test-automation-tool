// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ActionUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.WebAssert;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Node;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The purpose of this class is to manage relationship between
 * a node of an XML scenario and a corresponding expected file
 * executing creation/deletion/renaming operations depending
 * on XML structure changes.
 * Works based on metadata which is kept by nodes.
 *
 * @author Serhii Diakonov
 * @see NodeNumerator
 */
public class FileManagerHelper {
  private static final String NUMBER_PATTERN = "\\d+";
  private static final String BODY_OR_EXPECTED_FILE_PATTERN = ".+_\\d+\\.json";
  private static final String TEMP_PREFIX = "tmp_";
  private static final String EMPTY_STRING = "";
  private static final Pattern STEP_NUMBER_PATTERN = Pattern.compile(NUMBER_PATTERN);
  private static final String BODY_OR_EXPECTED_FILE_NAME_FORMAT = ".+_%d\\.json";
  private static final String TEMP_FILE_FORMAT = "tmp_%s";
  private static final List<String> IGNORE_FILE_DELETION_NODE_NAMES = List.of("query");

  /**
   * Method is responsible for deletion and renaming files while removing current node.
   * <p>
   * The step number is stored in the node’s user data using a {@link NodeNumerator.NodeNumberMetadata} object.
   * The ignored node information is stored in the node's user data using a {@link NodeNumerator.NodeCountIgnored} object.
   * {@link NodeNumerator.NodeCountIgnored} object is a object that might be null, if node is <b>NOT</b> ignored, that is why
   * we check it in the first condition and process renaming/removal of files as usual.
   * <p>
   * Second condition is necessary to update renaming/removal of files only if it is a ignored node {@link WebAssert}
   * and we enter condition only when we have child nodes, to prevent renaming of files when we have only ignored node without children
   * @param node              The current XML node to numerate.
   * @param scenario          Scenario file to keep track of files directory
   * @return The highest step number found within this node and its subtree.
   */
  public static void processNodeRemoving(Node node, VirtualFile scenario) {
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.getNodeNumberMetadata(node);
    NodeNumerator.NodeCountIgnored ignoredNode = NodeNumerator.getNodeIgnoreData(node);
    Path scenarioDir = scenario.getParent().toNioPath();
    if (metadata != null && ignoredNode == null) {
      deleteFilesForNode(scenario, node);
      renameFilesWithOffset(scenarioDir, node, -1, false);
    } else if (!XMLUtil.getElementNodes(node).isEmpty()){
      deleteFilesForNode(scenario, node);
      renameFilesWithOffset(scenarioDir, node, -1, false);
    }
  }

  public static void processNodeAdding(Node node, VirtualFile scenario) {
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.tryFindNodeNumberMetadataByHierarchy(node);
    Object isIgnoredNode = NodeNumerator.getNodeIgnoreData(node);
    Path scenarioDir = scenario.getParent().toNioPath();
    if (metadata != null && isIgnoredNode == null) {
      renameFilesWithOffset(scenarioDir, node, -1, true);
      List<FileNameStrategy> fileNameStrategy = FileNameStrategyHolder.getStrategiesByNode(node);
      for(FileNameStrategy strategy : fileNameStrategy) {
        int stepNumberToAdd = metadata.stepNumber();
        createFileForStepNumber(scenario, stepNumberToAdd, strategy);
      }
    }
  }

  public static void processEnablingFile(Node node, VirtualFile scenario, FileNameStrategy strategy) {
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.tryFindNodeNumberMetadataByHierarchy(node);
    if (metadata != null) {
      int stepNumberToAdd = metadata.stepNumber();
      String bodyFileName = strategy.getFileName(stepNumberToAdd);
      Path scenarioDir = scenario.getParent().toNioPath();
      try (Stream<Path> stream = Files.list(scenarioDir)) {
        boolean isFileExist = stream.map(p -> p.getFileName().toString())
          .anyMatch(name -> name.matches(bodyFileName));
        if (!isFileExist) {
          createFileForStepNumber(scenario, stepNumberToAdd, strategy);
        }
      }
      catch (IOException e) {
        e.printStackTrace();
      }
    }
  }

  public static void processNodeMoving(Node oldXmlNode, Node newXmlNode, VirtualFile scenario) {
    NodeNumerator.NodeNumberMetadata oldXmlNodeMetadata = NodeNumerator.getNodeNumberMetadata(oldXmlNode);
    Path scenarioDir = scenario.getParent().toNioPath();
    int nodeMovedFromStep = oldXmlNodeMetadata.stepNumber();
    int nodeMovedStepsRange = oldXmlNodeMetadata.biggestNodeStepNumber();
    int nodeMovedToStep = NodeNumerator.getNodeNumberMetadata(newXmlNode).stepNumber();
    boolean isNodeMovedUp = nodeMovedFromStep > nodeMovedToStep;
    // rename files associated with moved node to temporary files
    if (isNodeAssociatedWithAnyFile(oldXmlNode, scenarioDir)) {
      renameFiles(scenarioDir, nodeMovedFromStep, nodeMovedStepsRange, 0, true, true);
    }
    // perform renaming of files which are under/above moved node using offset to reserve position for temporary files
    if (isNodeMovedUp) {
      renameFilesWithOffset(scenarioDir, newXmlNode, nodeMovedFromStep, true);
    }
    else {
      renameFilesWithOffset(scenarioDir, oldXmlNode, nodeMovedToStep, false);
    }
    // rename files associated with moved node back from temporary files using offset to take position which was reserved on previous step
    if (isNodeAssociatedWithAnyFile(oldXmlNode, scenarioDir)) {
      int renamingOffset = nodeMovedToStep - nodeMovedFromStep;
      renameFiles(scenarioDir, nodeMovedFromStep, nodeMovedStepsRange, renamingOffset, false, true);
    }
  }

  public static void processNodeCopying(Node sourceXmlNode, Node newXmlNode, VirtualFile scenario) {
    NodeNumerator.NodeNumberMetadata oldXmlNodeMetadata = NodeNumerator.getNodeNumberMetadata(sourceXmlNode);
    Path scenarioDir = scenario.getParent().toNioPath();
    if (oldXmlNodeMetadata == null) {
      return;
    }
    int nodeCopiedFromStep = oldXmlNodeMetadata.stepNumber();
    int nodeCopiedStepsRange = oldXmlNodeMetadata.biggestNodeStepNumber();
    int nodeCopiedToStep = NodeNumerator.getNodeNumberMetadata(newXmlNode).stepNumber();
    // reduce step if node has been copied above source node
    // (because numerator of XML has been incremented but files remains with old number)
    if (nodeCopiedToStep <= nodeCopiedFromStep) {
      nodeCopiedFromStep--;
      nodeCopiedStepsRange--;
    }
    // rename files associated with copied node to temporary files
    if (isStepAssociatedWithAnyFile(scenarioDir, nodeCopiedFromStep, nodeCopiedStepsRange)) {
      renameFiles(scenarioDir, nodeCopiedFromStep, nodeCopiedStepsRange, 0, true, false);
    }
    // perform renaming of files which are under new node using offset to reserve position for temporary files
    renameFilesWithOffset(scenarioDir, newXmlNode, -1, true);
    // rename files associated with copied node back from temporary files using offset to take position which was reserved on previous step
    if (isStepAssociatedWithAnyFile(scenarioDir, nodeCopiedFromStep, nodeCopiedStepsRange)) {
      int renamingOffset = nodeCopiedToStep - nodeCopiedFromStep;
      renameFiles(scenarioDir, nodeCopiedFromStep, nodeCopiedStepsRange, renamingOffset, false, true);
    }
  }

  private static void deleteFilesForNode(VirtualFile scenario, Node node) {
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.tryFindNodeNumberMetadataByHierarchy(node);
    if (IGNORE_FILE_DELETION_NODE_NAMES.contains(node.getNodeName())) {
      return;
    }
    for (int stepNumber = metadata.stepNumber(); stepNumber <= metadata.biggestNodeStepNumber(); stepNumber++) {
      deleteFilesForStepNumber(scenario, stepNumber);
    }
  }

  private static void deleteFilesForStepNumber(VirtualFile file, int stepNumberToRemove) {
    Path scenarioDir = file.getParent().toNioPath();
    ActionUtils.runWriteCommandAction(() -> {
      try {
        List<VirtualFile> vf = findFilesByStepNumber(scenarioDir, stepNumberToRemove);
        for( VirtualFile f : vf) {
          f.delete(FileManagerHelper.class);
        }
      }
      catch (IOException e) {
        System.err.println("Failed to delete orphaned file for step: " + stepNumberToRemove);
        e.printStackTrace();
      }
    });
  }

  private static void renameFiles(Path scenarioDir, int startStepNumber, int endStepNumber, int offset, boolean toTempFiles, boolean deleteSourceFile) {
    List<Path> filesToRename = collectFilesByStepNumberRange(scenarioDir, startStepNumber, endStepNumber);
    LocalFileSystem localFileSystem = LocalFileSystem.getInstance();
    filesToRename.stream()
      .filter(path -> toTempFiles || isTempFile(path))
      .forEach(path -> {
        VirtualFile file = localFileSystem.findFileByNioFile(path);
        if (file != null) {
          int newFileStepNumber = getStepNumberFromFile(path.getFileName().toString()) + offset;
          String newFileName = toTempFiles ? getFormattedTempFileName(path) : getFormattedFileName(path, newFileStepNumber);
          ActionUtils.runWriteCommandAction(() -> {
            try {
              if (deleteSourceFile) {
                file.rename(FileManagerHelper.class, newFileName);
              } else {
                saveVirtualFile(file);
                file.copy(FileManagerHelper.class, file.getParent(), newFileName);
              }
            }
            catch (IOException e) {
              System.out.println("Failed to rename " + path.getFileName());
              e.printStackTrace();
            }
          });
        }
      });
  }

  private static void saveVirtualFile(VirtualFile file) {
    FileDocumentManager documentManager = FileDocumentManager.getInstance();
    Document document = documentManager.getDocument(file);
    if (document != null) {
      documentManager.saveDocument(document);
    }
  }

  private static List<Path> collectFilesByStepNumberRange(Path scenarioDir, int startStepNumber, int endStepNumber) {
    List<Path> filesByRange = new ArrayList<>();
    try (Stream<Path> files = getAllFilesAssociatedWithScenarioSteps(scenarioDir, false)) {
      files.filter(f -> isFileInStepNumberBounds(startStepNumber, endStepNumber, f))
        .forEach(filesByRange::add);
    }
    catch (IOException e) {
      e.printStackTrace();
    }
    return filesByRange;
  }
  /**
   * File renaming is bound to {@link NodeNumerator.NodeNumberMetadata} object and a {@link NodeNumerator.NodeCountIgnored} object.
   * Step metadata is necessary to determine necessary offset for file renaming. Ignored node metadata is necessary for executing special
   * condition of {@link WebAssert} tag. In such case, renaming is handled by not adding an 1 step, to prevent + 1 value in expected file count
   * during renaming files.
   * {@link NodeNumerator.NodeCountIgnored} object is a object that might be null, if node is <b>NOT</b> ignored, that is why
   * we check it in the first condition and process renaming/removal of files as usual.
   * <p>
   * Second condition is necessary to update renaming/removal of files only if it is a ignored node {@link WebAssert}
   * and we enter condition only when we have child nodes, to prevent renaming of files when we have only ignored node without children
   * @param scenarioDir                                  scenario directory path
   * @param node                                         current node
   * @param endStepNumber                                endStepNumber that responsible for correct renaming offset within nodes numbers bounds
     @param incrementStepNumberForTargetFiles            necessary condition to increment renamed files
   * @return The highest step number found within this node and its subtree.
   */
  private static void renameFilesWithOffset(Path scenarioDir, Node node, int endStepNumber, boolean incrementStepNumberForTargetFiles) {
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.getNodeNumberMetadata(node);
    NodeNumerator.NodeCountIgnored nodeIgnoredData = NodeNumerator.getNodeIgnoreData(node);
    if (metadata == null) {
      return;
    }
    int startStepNumber = metadata.stepNumber();
    int biggestNodeStepNumber = metadata.biggestNodeStepNumber();
    int renamingOffset =  nodeIgnoredData != null ? biggestNodeStepNumber - startStepNumber : biggestNodeStepNumber - startStepNumber + 1;
    ActionUtils.runWriteCommandAction(() -> {
      LocalFileSystem localFileSystem = LocalFileSystem.getInstance();
      try (Stream<Path> stream = getAllFilesAssociatedWithScenarioSteps(scenarioDir, true)) {
        List<Path> list = stream.toList();
        ListIterator<Path> iterator = list.listIterator(incrementStepNumberForTargetFiles ? list.size() : 0);
        while (incrementStepNumberForTargetFiles ? iterator.hasPrevious() : iterator.hasNext()) {
          Path path = incrementStepNumberForTargetFiles ? iterator.previous() : iterator.next();
          String fileName = path.getFileName().toString();
          int stepNumber = getStepNumberFromFile(fileName);
          if (stepNumber != -1 && stepNumber >= startStepNumber && (endStepNumber == -1 || stepNumber <= endStepNumber + renamingOffset - 1)) {
            VirtualFile virtualFile = localFileSystem.findFileByNioFile(path);
            if (virtualFile != null) {
              virtualFile.rename(FileManagerHelper.class, updateStepNumberInFileName(
                fileName, incrementStepNumberForTargetFiles ? stepNumber + renamingOffset : stepNumber - renamingOffset));
            }
          }
        }
      }
      catch (IOException e) {
        System.err.println("Failed to list files in directory: " + scenarioDir);
        e.printStackTrace();
      }
    });
  }

  private static void createFileForStepNumber(VirtualFile file, int stepNumberToAdd, FileNameStrategy fileNameStrategy) {
    Path scenarioDir = file.getParent().toNioPath();
    String targetFileName = fileNameStrategy.getFileName(stepNumberToAdd);
    ActionUtils.runWriteCommandAction(() -> {
      try {
        LocalFileSystem localFileSystem = LocalFileSystem.getInstance();
        VirtualFile parentDir = localFileSystem.findFileByNioFile(scenarioDir);
        assert parentDir != null;
        localFileSystem.createChildFile(FileManagerHelper.class, parentDir, targetFileName);
        VfsUtil.markDirtyAndRefresh(false, false, true, parentDir);
      }
      catch (IOException e) {
        System.err.println("Failed to create new target file: " + targetFileName);
        e.printStackTrace();
      }
    });
  }

  private static List<VirtualFile> findFilesByStepNumber(Path scenarioDir, int stepNumber) {
    String formattedFileNameForStepNumber = getFileNamePatternForStepNumber(stepNumber);
    return getFilesByName(scenarioDir, formattedFileNameForStepNumber);
  }

  private static List<VirtualFile> getFilesByName(Path scenarioDir, String fileName) {
    LocalFileSystem localFileSystem = LocalFileSystem.getInstance();
    try (Stream<Path> stream = Files.list(scenarioDir)) {
      return stream.filter(p -> p.getFileName().toString().matches(fileName))
        .map(localFileSystem::findFileByNioFile)
        .toList();
    } catch (IOException e) {
      e.printStackTrace();
    }
    return List.of();
  }

  private static Stream<Path> getAllFilesAssociatedWithScenarioSteps(Path scenarioDir, boolean ignoreTempFiles) throws IOException {
    return Files.walk(scenarioDir, 1)
      .filter(p -> isFileAssociatedWithAnyScenarioStep(p))
      .filter(p -> !ignoreTempFiles || !isTempFile(p))
      .sorted(Comparator.comparingInt(a -> getStepNumberFromFile(a.getFileName().toString())));
  }

  private static boolean isNodeAssociatedWithAnyFile(Node node, Path scenarioDir) {
    NodeNumerator.NodeNumberMetadata metadata = NodeNumerator.getNodeNumberMetadata(node);
    return isStepAssociatedWithAnyFile(scenarioDir, metadata.stepNumber(), metadata.biggestNodeStepNumber());
  }

  private static boolean isStepAssociatedWithAnyFile(Path scenarioDir, int startStepNumber, int endStepNumber) {
    return !collectFilesByStepNumberRange(scenarioDir, startStepNumber, endStepNumber).isEmpty();
  }

  private static boolean isFileInStepNumberBounds(int startStepNumber, int endStepNumber, Path path) {
    int fileStepNumber = getStepNumberFromFile(path.getFileName().toString());
    return startStepNumber <= fileStepNumber && fileStepNumber <= endStepNumber;
  }

  private static boolean isFileAssociatedWithAnyScenarioStep(Path p) {
    return p.getFileName().toString().matches(BODY_OR_EXPECTED_FILE_PATTERN);
  }

  private static boolean isTempFile(Path path) {
    return path.getFileName().toString().startsWith(TEMP_PREFIX);
  }

  private static String updateStepNumberInFileName(String fileName, int stepNumber) {
    return fileName.replaceFirst(NUMBER_PATTERN, String.valueOf(stepNumber));
  }

  private static int getStepNumberFromFile(String fileName) {
    Matcher m = STEP_NUMBER_PATTERN.matcher(fileName);
    if (m.find()) {
      return Integer.parseInt(m.group());
    }
    return -1;
  }

  private static String getFileNamePatternForStepNumber(int stepNumber) {
    return String.format(BODY_OR_EXPECTED_FILE_NAME_FORMAT, stepNumber);
  }

  private static String getFormattedTempFileName(Path path) {
    return String.format(TEMP_FILE_FORMAT, path.getFileName().toString());
  }

  private static String getFormattedFileName(Path path, int stepNumber) {
    String fileName = path.getFileName().toString();
    if (fileName.startsWith(TEMP_PREFIX)) {
      fileName = fileName.replace(TEMP_PREFIX, EMPTY_STRING);
    }
    return fileName.replaceFirst(NUMBER_PATTERN, String.valueOf(stepNumber));
  }
}
