// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.condition;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.contextAwareParser.NodeSuggestionParser;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.*;

public class ConditionParser extends NodeSuggestionParser{

  public List<SuggestionItem> getConditionsFromScenario(String projectBasePath, Document xmlDocument, Node xmlNode) {
    filesToListen.clear();
    return parseScenarioForNodeSuggestions(TestlumNodeNamesBundle.message("node.condition"), projectBasePath,
                                           xmlDocument, xmlNode, true, null);
  }

  @Override
  public String formatVariableName(String variableName) {
    return variableName;
  }

}
