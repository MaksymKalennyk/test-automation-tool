// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.contextAwareParser;

import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants.SCENARIOS_FOLDER_NAME;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.contextAwareParser.SuggestionDomUtils.isNodePositionBefore;

public abstract class NodeSuggestionParser {

  protected final List<String> filesToListen = new ArrayList<>();

  protected List<SuggestionItem> parseScenarioForNodeSuggestions(String nodeName, String projectBasePath, Node xmlDocument, Node xmlNode, boolean compareNodes, String fileName){
    List<SuggestionItem> suggestions = new ArrayList<>();
    for (Node node : XMLUtil.findNodesByName(nodeName, xmlDocument, true)) {
      String name = XMLUtil.getNodeAttributeValue(node, TestlumAttributeNamesBundle.message("attribute.name"));
      if(name != null && !name.isEmpty()) {
        String formattedVariableName = formatVariableName(name);
        if (compareNodes) {
          if (isNodePositionBefore(node, xmlNode)) {
            String label = String.format("%s from current file", nodeName);
            if (NodeNumerator.getNodeNumberMetadata(node) != null) {
              label = String.format("%s from step %d", nodeName, NodeNumerator.getNodeNumberMetadata(node).stepNumber());
            }
            suggestions.add(new SuggestionItem(label, formattedVariableName));
          }
        } else {
          suggestions.add(new SuggestionItem(
            String.format("from include: %s", fileName.substring(1, fileName.lastIndexOf("/"))),
            formattedVariableName));
        }
      }
    }
    for (Node include : XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.include"), xmlDocument, true)) {
      if (compareNodes && !isNodePositionBefore(include, xmlNode)) {
        break;
      }
      suggestions.addAll(getIncludedScenarioNodeSuggestions(nodeName, projectBasePath, include));
    }
    return suggestions;
  }

  public abstract String formatVariableName(String variableName);

  protected List<SuggestionItem> getIncludedScenarioNodeSuggestions(String nodeName, String projectBasePath, Node xmlDocument) {
    List<SuggestionItem> includedScenarioNodes = new ArrayList<>();
    String scenarioFileName = XMLUtil.getNodeAttributeValue(xmlDocument, TestlumAttributeNamesBundle.message("attribute.scenario"));
    Document document = getIncludedScenarioDocument(projectBasePath, xmlDocument);
      if (document != null) {
        includedScenarioNodes.addAll(
          parseScenarioForNodeSuggestions(nodeName, projectBasePath, document.getDocumentElement(), null, false, scenarioFileName));
      }
    return includedScenarioNodes;
  }

  protected Document getIncludedScenarioDocument(String projectBasePath, Node xmlDocument) {
    String scenarioFileName = XMLUtil.getNodeAttributeValue(xmlDocument, TestlumAttributeNamesBundle.message("attribute.scenario"));
    try {
      Path scenarioDirectory = FileUtils.findDirectory(Path.of(projectBasePath), SCENARIOS_FOLDER_NAME);
      Path includedFilePath = Paths.get(String.valueOf(scenarioDirectory), scenarioFileName);
      if(Files.exists(includedFilePath) && !Files.isDirectory(includedFilePath)) {
        if(!filesToListen.contains(includedFilePath.toString())) {
          filesToListen.add(includedFilePath.toString());
        }
        Optional<String> text = readFreshIncludedText(includedFilePath);
        if (text.isPresent()) {
          Document document = DOMUtil.parseStringIntoDocument(text.get());
          if (document != null) {
            return document;
          }
        }
      }
    } catch (Exception e) {
      System.err.println("Error while reading file " + scenarioFileName);
      e.printStackTrace();
    }
    return null;
  }

  /**
   * Reads the included file's current content, including unsaved editor changes,
   * instead of reading stale bytes from disk (IntelliJ flushes to disk only periodically).
   */
  private Optional<String> readFreshIncludedText(final Path includedFilePath) {
    return ReadAction.compute(() -> {
      VirtualFile vf = LocalFileSystem.getInstance().findFileByNioFile(includedFilePath);
      if (vf == null) {
        try {
          return Optional.of(Files.readString(includedFilePath));
        } catch (IOException e) {
          return Optional.empty();
        }
      }
      com.intellij.openapi.editor.Document ideDocument = FileDocumentManager.getInstance().getDocument(vf);
      if (ideDocument != null) {
        return Optional.of(ideDocument.getText());
      }
      try {
        return Optional.of(Files.readString(includedFilePath));
      } catch (IOException e) {
        return Optional.empty();
      }
    });
  }

  public List<String> getFilesToListen(){
    return filesToListen;
  }

}
