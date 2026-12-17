// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variable.VariableParser;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.traversal.DocumentTraversal;
import org.w3c.dom.traversal.NodeFilter;
import org.w3c.dom.traversal.TreeWalker;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class InjectedValueExistRule implements XmlValidationRule {

  private static final Pattern INJECTED_VALUE_PATTERN = Pattern.compile("\\{\\{([^}]+)}}");
  public static final String INJECTED_VALUE_ERROR_MESSAGE_FORMAT = "Injected value %s cannot be found";
  public static final List<String> POSSIBLE_PARENT_NODES = List.of(
    TestlumNodeNamesBundle.message("node.scenario"),
    TestlumNodeNamesBundle.message("node.web"),
    TestlumNodeNamesBundle.message("node.mobileBrowser"),
    TestlumNodeNamesBundle.message("node.native"),
    TestlumNodeNamesBundle.message("node.repeat"),
    TestlumNodeNamesBundle.message("node.auth"));
  private final VariableParser variableParser =  new VariableParser(true, ScenarioXmlValidator.getInstance());

  @Override
  public void validate(final Document doc, final Document normamizedDocument, final Map<Document, Set<Node>> invalidNodesMap,
                       final Map<Node, String> errorMessageMap) {

    DocumentTraversal traversal = (DocumentTraversal)doc;
    TreeWalker walker = traversal.createTreeWalker(
      doc.getDocumentElement(),
      NodeFilter.SHOW_ELEMENT | NodeFilter.SHOW_TEXT,
      null,
      true
    );
    Node currentNode;
    while ((currentNode = walker.nextNode()) != null) {
      if (currentNode.getNodeType() == Node.TEXT_NODE) {
        checkNodeContentForInjectedValue(currentNode, invalidNodesMap, errorMessageMap);
      } else if (currentNode.getNodeType() == Node.ELEMENT_NODE) {
        checkNodeAttributesForInjectedValue(currentNode, invalidNodesMap, errorMessageMap);
      }
    }
  }

  private void checkNodeContentForInjectedValue(final Node currentNode, final Map<Document, Set<Node>> invalidNodesMap,
                                                final Map<Node, String> errorMessageMap) {
    Node ownerElement = currentNode.getParentNode();
    Set<String> errors = collectInjectedValueErrors(currentNode.getNodeValue(), currentNode);
    if (!errors.isEmpty()) {
      addValidationError(ownerElement.getOwnerDocument(), ownerElement,
                         invalidNodesMap, errorMessageMap, formatErrorSet(errors));
    }
  }

  private void checkNodeAttributesForInjectedValue(final Node currentNode, final Map<Document, Set<Node>> invalidNodesMap,
                                                   final Map<Node, String> errorMessageMap) {
    NamedNodeMap attrs = currentNode.getAttributes();
    Set<String> errors = new LinkedHashSet<>();
    for (int i = 0; i < attrs.getLength(); i++) {
      Attr a = (Attr) attrs.item(i);
      errors.addAll(collectInjectedValueErrors(a.getValue(), currentNode));
    }
    if (!errors.isEmpty()) {
      addValidationError(currentNode.getOwnerDocument(), currentNode,
                         invalidNodesMap, errorMessageMap, formatErrorSet(errors));
    }
  }

  /**
   * Checks every {{...}} token in the given text against the variables visible
   * from the context node. Returns one error message per unresolved token
   */
  private Set<String> collectInjectedValueErrors(final String text, final Node contextNode) {
    Set<String> errors = new LinkedHashSet<>();
    Matcher matcher = INJECTED_VALUE_PATTERN.matcher(text);
    Set<String> available = null;
    while (matcher.find()) {
      if (available == null) {
        available = loadAvailableSuggestions(contextNode);
      }
      String tokenWithBraces = matcher.group();
      String bareName = matcher.group(1);
      if (!available.contains(tokenWithBraces) && !available.contains(bareName)) {
        errors.add(String.format(INJECTED_VALUE_ERROR_MESSAGE_FORMAT, tokenWithBraces));
      }
    }
    return errors;
  }

  private Set<String> loadAvailableSuggestions(final Node contextNode) {
    return variableParser.getVariablesFromScenario(
        ActiveProjectHolder.getActiveProject().getBasePath(),
        contextNode.getOwnerDocument(),
        findValidScenarioParentNode(contextNode))
      .stream()
      .map(item -> item.getSuggestion())
      .collect(Collectors.toSet());
  }

  private Node findValidScenarioParentNode(final Node targetNode) {
    Node currentNode = targetNode;
    while (currentNode.getParentNode() != null && !POSSIBLE_PARENT_NODES.contains(currentNode.getParentNode().getNodeName())) {
      currentNode = currentNode.getParentNode();
    }
    return currentNode;
  }

  private String formatErrorSet(final Set<String> errors) {
    return String.join("; ", errors);
  }
}
