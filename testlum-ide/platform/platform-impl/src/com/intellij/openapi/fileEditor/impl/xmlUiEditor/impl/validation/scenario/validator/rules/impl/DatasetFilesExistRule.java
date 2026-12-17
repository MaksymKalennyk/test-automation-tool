// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variation.DataFilesCollector;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.*;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class DatasetFilesExistRule implements XmlValidationRule {

  @Override
  public void validate(final Document doc,
                       final Document normalizedDocument,
                       final Map<Document, Set<Node>> invalidNodesByDoc,
                       final Map<Node, String> errorMessageByNode) {
    if (doc == null) {
      return;
    }

    Set<String> dataFolderFilenames = new HashSet<>(
      DataFilesCollector.getFilteredDataFiles(
        ActiveProjectHolder.getActiveProject(),
        DataFilesCollector::isDatasetCompatibleFile
      )
    );

    NodeList migrateElements = doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.migrate"));
    for (int i = 0; i < migrateElements.getLength(); i++) {
      Element migrateElement = (Element) migrateElements.item(i);
      validateDatasets(doc, migrateElement, dataFolderFilenames, invalidNodesByDoc, errorMessageByNode);
    }
  }

  private void validateDatasets(final Document doc,
                                final Element migrateElement,
                                final Set<String> dataFolderFilenames,
                                final Map<Document, Set<Node>> invalidNodesByDoc,
                                final Map<Node, String> errorMessageByNode) {
    NodeList datasetElements = migrateElement.getElementsByTagName(TestlumNodeNamesBundle.message("node.dataset"));
    for (int j = 0; j < datasetElements.getLength(); j++) {
      Element datasetElement = (Element) datasetElements.item(j);

      if (datasetElement.getParentNode() != migrateElement) {
        continue;
      }

      String datasetName = datasetElement.getTextContent() == null ? "" : datasetElement.getTextContent().trim();

      if (!dataFolderFilenames.contains(datasetName)) {
        invalidNodesByDoc.computeIfAbsent(doc, d -> new HashSet<>()).add(datasetElement);
        addValidationError(
          doc,
          datasetElement.getParentNode(),
          invalidNodesByDoc,
          errorMessageByNode,
          "Provided dataset file doesn't exist"
        );
      }
    }
  }
}
