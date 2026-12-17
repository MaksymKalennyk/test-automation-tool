// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ui.imageMask.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.util.Collection;
import java.util.Optional;

public class ImageEditorUtil {

  private static final String SCENARIOS_DIR = "scenarios";

  public static boolean isMaskCouldBeAppliedOnImage(VirtualFile file) {
    boolean isImage = file != null && file.getFileType().getName().equals("Image");
    if (!isImage) {
      return false;
    }
    VirtualFile parent = file.getParent();
    if (parent == null) {
      return false;
    }
    VirtualFile scenarioFile = parent.findChild(FileUtils.SCENARIO_FILE_NAME);
    return scenarioFile != null && !scenarioFile.isDirectory() && isInsideScenariosSubfolder(file) && isFileRelatedToCorrectImageNode(file);
  }

  private static boolean isInsideScenariosSubfolder(VirtualFile file) {
    VirtualFile parent = file.getParent();
    if (parent == null) {
      return false;
    }
    VirtualFile ancestor = parent.getParent();
    while (ancestor != null) {
      if (ancestor.isDirectory() && SCENARIOS_DIR.equals(ancestor.getName())) {
        return true;
      }
      ancestor = ancestor.getParent();
    }
    return false;
  }

  private static boolean isFileRelatedToCorrectImageNode(VirtualFile file) {
    return getDocumentOfScenarioFile(file)
      .map(document -> XMLUtil.findNodesByName("image", document.getDocumentElement(), true))
      .stream()
      .flatMap(Collection::stream)
      .map(Element.class::cast)
      .filter(imageNode -> file.toNioPath().endsWith(imageNode.getAttribute("file")))
      .anyMatch(imageNode -> !XMLUtil.findNodesByName("fullScreen", imageNode, false).isEmpty());
  }

  private static Optional<Document> getDocumentOfScenarioFile(VirtualFile file) {
    VirtualFile parent = file.getParent();
    if (parent == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(FileUtils.findFile(parent.toNioPath(), FileUtils.SCENARIO_FILE_NAME))
      .map(FileUtils::getDocumentFromPath)
      .flatMap(ImageEditorUtil::getXmlDocumentFromUiDocument);
  }

  private static Optional<Document> getXmlDocumentFromUiDocument(com.intellij.openapi.editor.Document uiDocument) {
    try {
      Document xmlDocument = DOMUtil.parseStringIntoDocument(uiDocument.getText());
      return Optional.ofNullable(xmlDocument);
    }
    catch (Exception e) {
      System.err.println("XML document cannot be converted");
    }
    return Optional.empty();
  }
}
