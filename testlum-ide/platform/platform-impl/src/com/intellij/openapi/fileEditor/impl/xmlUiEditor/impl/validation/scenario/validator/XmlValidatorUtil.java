// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.ContextAwareSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.file.finder.ScenarioPathQueryableFilesFinder;
import org.w3c.dom.Element;

import javax.swing.tree.DefaultMutableTreeNode;
import java.nio.file.Path;
import java.util.function.Predicate;

public final class XmlValidatorUtil {

  public static Predicate<String> getPathVarFileValidationTest(final XmlPreviewFileEditor fileEditor) {
    ScenarioPathQueryableFilesFinder filesFinder = new ScenarioPathQueryableFilesFinder();
    Path scenarioParentDirectory = fileEditor.getFile().toNioPath().getParent();
    return fieldText -> filesFinder.getFilesFromScenarioDirectory(scenarioParentDirectory)
      .stream().map(SuggestionItem::getSuggestion)
      .anyMatch(suggestion -> suggestion.equals(fieldText));
  }

  public static Predicate<String> getPathVarVariableValidationTest(final XmlPreviewFileEditor fileEditor) {
    SuggestionProvider provider = AggregatedSuggestionProvider.getSuggestionProvider(
      fileEditor.getProject(),
      AggregatedSuggestionProvider.Keys.PATH_VAR_SUGGESTION_PROVIDER
    );

    XmlPreviewTree tree = fileEditor.getXmlTree();
    DefaultMutableTreeNode selectedTreeNode = (DefaultMutableTreeNode)tree.getLastSelectedPathComponent();
    Element selectedElement = fileEditor.getXmlNodeByUiNode(selectedTreeNode);

    if (provider instanceof ContextAwareSuggestionProvider contextSuggestionProvider) {
      contextSuggestionProvider.init(fileEditor, selectedElement);
    }

    return fieldText -> {
      if (fieldText == null || fieldText.isBlank()) {
        return false;
      }

      String normalizedFieldText = normalizeVariable(fieldText);

      if (normalizedFieldText == null || normalizedFieldText.isBlank()) {
        return false;
      }

      return provider.getSuggestions()
        .stream()
        .map(SuggestionItem::getSuggestion)
        .map(XmlValidatorUtil::normalizeVariable)
        .anyMatch(variable -> variable != null && variable.equals(normalizedFieldText));
    };
  }

  private static String normalizeVariable(String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    if (trimmed.startsWith("{{") && trimmed.endsWith("}}")) {
      String innerValue = trimmed.substring(2, trimmed.length() - 2).trim();
      return innerValue.isEmpty() ? null : innerValue;
    }

    return trimmed;
  }

}
