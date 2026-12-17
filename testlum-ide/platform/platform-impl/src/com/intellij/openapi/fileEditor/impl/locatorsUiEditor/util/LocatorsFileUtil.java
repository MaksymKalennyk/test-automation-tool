// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util;

import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ProgramArgumentUtil;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Document;

import java.util.List;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.LOCATORS_NODE_NAME;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.LOCATOR_NODE_NAME;

public class LocatorsFileUtil {

  public static final String SCENARIOS_BASE_PATH = "/scenarios/";

  public static boolean isLocatorsFileValid(VirtualFile file) {
    if (file == null || file.getLength() == 0) {
      return false;
    }
    var uiDocument = FileDocumentManager.getInstance().getDocument(file);
    if (uiDocument == null) {
      return false;
    }
    String xmlContent = uiDocument.getText();
    try {
      Document document = DOMUtil.parseStringIntoDocument(xmlContent);
      return isLocatorDocumentValid(document);
    } catch (Exception e) {
      return false;
    }
  }

  public static boolean isLocatorDocumentValid(Document document) {
    return isDocumentContainData(document) && List.of("page", "component").contains(document.getDocumentElement().getNodeName());
  }

  private static boolean isDocumentContainData(Document document) {
    return document != null && document.toString() != null && document.getDocumentElement() != null;
  }

  public static boolean isFileContainsToLocators(VirtualFile file) {
    return isFileLocatedInLocatorsSubfolder(file) && file.getName().endsWith(FileUtils.XML_FILE_EXTENSION)
      && !file.getName().startsWith("patch_");
  }

  private static boolean isFileLocatedInLocatorsSubfolder(VirtualFile file) {
    VirtualFile parentDir = file.getParent();
    if (parentDir == null || parentDir.getName().equals(ProgramArgumentUtil.BASE_PROJECT_DIR)) {
      return false;
    } else if (parentDir.getName().equals(LOCATORS_NODE_NAME)) {
      return true;
    }
    return isFileLocatedInLocatorsSubfolder(parentDir);
  }

  public static String getFullyQualifiedLocatorId(String selectedLocatorId, VirtualFile file) {
    return getLocatorPrefix(file).concat(".").concat(selectedLocatorId);
  }

  public static String getFormattedScenariosName(String path) {
    return path.substring(path.lastIndexOf(SCENARIOS_BASE_PATH) + SCENARIOS_BASE_PATH.length());
  }

  public static String getLocatorPrefix(VirtualFile locatorVFile) {
    return locatorVFile.getPath().substring(locatorVFile.getPath().lastIndexOf(FileUtils.VFS_SEPARATOR) + 1,
                                            locatorVFile.getPath().lastIndexOf(FileUtils.XML_FILE_EXTENSION));
  }
}
