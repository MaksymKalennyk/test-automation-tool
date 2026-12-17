// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variable;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.contextAwareParser.NodeSuggestionParser;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.*;
import java.util.stream.Collectors;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.contextAwareParser.SuggestionDomUtils.*;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants.*;

public class VariableParser extends NodeSuggestionParser{

  protected final boolean withDoubleBraces;
  private final VariationsFileCache variationsCache;
  private final VariationsFileCache.VariationsUpdatedSubscriber variationsUpdatedSubscriber;

  public VariableParser(boolean withDoubleBraces, VariationsFileCache.VariationsUpdatedSubscriber subscriber) {
    this.withDoubleBraces = withDoubleBraces;
    this.variationsCache = VariationsFileCache.getInstance();
    this.variationsUpdatedSubscriber = subscriber;
  }

  public List<SuggestionItem> getVariablesFromScenario(String projectBasePath, Document xmlDocument, Node xmlNode) {
    filesToListen.clear();
    return parseActiveScenarioForSuggestions(projectBasePath, xmlDocument, xmlNode);
  }

  private List<SuggestionItem> parseActiveScenarioForSuggestions(String projectBasePath, Document xmlDocument, Node xmlNode) {
    List<SuggestionItem> variables = new ArrayList<>(parseScenarioForVariables(projectBasePath, xmlDocument, xmlNode, true, null));
    for (Node repeatNode : XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.repeat"), xmlDocument, true)) {
      if(repeatNode.getChildNodes().getLength() > 0 && isDescendant(repeatNode, xmlNode)) {
        String fileName = XMLUtil.getNodeAttributeValue(repeatNode, TestlumAttributeNamesBundle.message("attribute.variations"));
        variables.addAll(getVariations(fileName));
      }
    }
    variables.addAll(parseIncludedScenarioForVariations(projectBasePath, xmlDocument, xmlNode));
    return variables;
  }

  private List<SuggestionItem> parseScenarioForVariables(String projectBasePath, Node xmlDocument, Node xmlNode, boolean compareNodes, String fileName) {
        List<String> nodeTypes = List.of(
      TestlumNodeNamesBundle.message("node.var"),
      TestlumNodeNamesBundle.message("node.ai")
    );
    List<SuggestionItem> suggestions = nodeTypes.stream()
      .flatMap(type -> parseScenarioForNodeSuggestions(type, projectBasePath, xmlDocument, xmlNode, compareNodes, fileName).stream())
      .collect(Collectors.toCollection(ArrayList::new));

    Optional.ofNullable(getVariationFileName(xmlDocument))
      .ifPresent(varFile -> suggestions.addAll(getVariations(varFile)));

    return suggestions;
  }

  private List<SuggestionItem> parseIncludedScenarioForVariations(String projectBasePath, Node xmlDocument, Node xmlNode) {
    for (Node include : XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.include"), xmlDocument, true)) {
      if (!isNodePositionBefore(include, xmlNode)) {
        break;
      }
      Document includedScenarioDocument = getIncludedScenarioDocument(projectBasePath, include);
      String variationFileName = getVariationFileName(includedScenarioDocument);
      if(variationFileName != null) {
        return getVariations(variationFileName);
      }
    }
    return List.of();
  }

  @Override
  public String formatVariableName(String variableName) {
    return withDoubleBraces ? (DOUBLE_CURLY_BRACES_BEGINNING + variableName + DOUBLE_CURLY_BRACES_ENDING) : variableName;
  }

  private static String getVariationFileName(Node xmlDocument) {
    Node settingsNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.settings"), xmlDocument, true);
    if(settingsNode != null) {
      Node variationsNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.settings.variations"), settingsNode, true);
      if(variationsNode != null) {
        return variationsNode.getTextContent();
      }
    }
    return null;
  }

  private List<SuggestionItem> getVariations(String variationFileName) {
    variationsCache.scheduleVariationsUpdate(variationFileName, variationsUpdatedSubscriber);
    List<SuggestionItem> cached = variationsCache.getVariations(variationFileName);
    return cached.stream()
      .map(s -> new SuggestionItem(s.getLabel(), formatVariableName(s.getSuggestion())))
      .toList();
  }

}
