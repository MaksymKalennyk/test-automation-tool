// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Validation rule for <multipart/> file references.
 * <p>
 * For every <file fileName="…"/> nested in a <multipart/> tag, checks that a file with that
 * name actually exists.
 */
public class MultipartFileExistRule implements XmlValidationRule {

  private static final String MULTIPART_TAG = TestlumNodeNamesBundle.message("node.multipart");
  private static final String FILE_TAG = TestlumNodeNamesBundle.message("node.file");
  private static final String FILE_NAME_ATTR = TestlumAttributeNamesBundle.message("attribute.fileName");

  private static final String FILE_NOT_FOUND_ERROR_MESSAGE = "File is not found in the scenario's scope";
  private static final String EMPTY_FILE_NAME_ERROR_MESSAGE = "The 'fileName' attribute is empty";

  private final VirtualFile scenarioFile;

  public MultipartFileExistRule(final VirtualFile scenarioFile) {
    this.scenarioFile = scenarioFile;
  }

  @Override
  public void validate(final Document doc, final Document normalizedDocument,
                       final Map<Document, Set<Node>> invalidNodesByDoc, final Map<Node, String> errorMessageByNode) {
    if (doc == null || scenarioFile == null) {
      return;
    }
    VirtualFile scenarioDir = scenarioFile.getParent();
    if (scenarioDir == null) {
      return;
    }

    List<Element> fileTags = findMultipartFileTags(doc);
    for (Element fileTag : fileTags) {
      String fileName = fileTag.getAttribute(FILE_NAME_ATTR);
      if (fileName.isEmpty()) {
        addValidationError(doc, fileTag, invalidNodesByDoc, errorMessageByNode, EMPTY_FILE_NAME_ERROR_MESSAGE);
        continue;
      }
      if (findFileClosestFirst(scenarioDir, fileName) == null) {
        addValidationError(doc, fileTag, invalidNodesByDoc, errorMessageByNode, FILE_NOT_FOUND_ERROR_MESSAGE);
      }
    }
  }

  /**
   * Collects every <file/> element whose direct parent is a <multipart/> tag
   */
  private List<Element> findMultipartFileTags(final Document doc) {
    List<Element> targetFileTags = new ArrayList<>();
    NodeList fileNodes = doc.getElementsByTagName(FILE_TAG);
    for (int i = 0; i < fileNodes.getLength(); i++) {
      Node node = fileNodes.item(i);
      if (!(node instanceof Element fileElement)) {
        continue;
      }
      Node parentNode = fileElement.getParentNode();
      if (parentNode instanceof Element parentElement && MULTIPART_TAG.equals(parentElement.getTagName())) {
        targetFileTags.add(fileElement);
      }
    }
    return targetFileTags;
  }

  /**
   * The search for fileName starting at the scenario directory.
   * The same-level match is preferred over a deeper one; never searches above scenarioDir.
   */
  private VirtualFile findFileClosestFirst(final VirtualFile scenarioDir, final String fileName) {
    String targetFileName = FileUtils.cutLeadingSlash(fileName);
    Deque<VirtualFile> queueFiles = new ArrayDeque<>();
    queueFiles.add(scenarioDir);
    while (!queueFiles.isEmpty()) {
      int levelSize = queueFiles.size();
      List<VirtualFile> nextLevel = new ArrayList<>();
      for (int i = 0; i < levelSize; i++) {
        VirtualFile dir = queueFiles.poll();
        if (dir == null) {
          continue;
        }
        VirtualFile candidate = dir.findChild(targetFileName);
        if (candidate != null && !candidate.isDirectory()) {
          return candidate;
        }
        for (VirtualFile child : dir.getChildren()) {
          if (child.isDirectory()) {
            nextLevel.add(child);
          }
        }
      }
      queueFiles.addAll(nextLevel);
    }
    return null;
  }
}