// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variation.DataFilesCollector;
import com.intellij.openapi.util.text.Strings;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class NonExistedVariationsFileRule implements XmlValidationRule {

  @Override
  public void validate(Document doc, Document normalizedDocument, Map<Document, Set<Node>> invalidNodesMap, Map<Node, String> errorMessageMap) {
    if (doc == null) {
      return;
    }
    getVariationNodeValue(doc).ifPresent(variationsValue -> {
      List<String> existingVariations = DataFilesCollector.getFilteredDataFiles(ActiveProjectHolder.getActiveProject(), DataFilesCollector::isCSVFile);
      if (!existingVariations.contains(variationsValue)) {
        Node settingsTag = getSettingsTag(doc);
        addValidationError(doc, settingsTag, invalidNodesMap, errorMessageMap,
                           "Provided variations file doesn't exist");
      }
    });
  }

  public static Optional<String> getVariationNodeValue(final Document doc) {
    if (doc == null) {
      return Optional.empty();
    }
    Node settingsTag = getSettingsTag(doc);
    if (settingsTag == null) {
      return Optional.empty();
    }
    Node variationsNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.settings.variations"), settingsTag, false);
    if (variationsNode == null || Strings.isEmptyOrSpaces(variationsNode.getTextContent())) {
      return Optional.empty();
    }
    return Optional.of(variationsNode.getTextContent().trim());
  }

  private static Node getSettingsTag(final Document doc) {
    return XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.settings"), doc.getDocumentElement(), false);
  }
}
