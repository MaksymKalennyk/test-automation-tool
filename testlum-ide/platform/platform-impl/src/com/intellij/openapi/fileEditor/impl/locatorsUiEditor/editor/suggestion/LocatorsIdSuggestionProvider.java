// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.suggestion;

import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsFileUtil;
import com.intellij.openapi.fileEditor.impl.shared.references.locator.LocatorReferenceFindService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.ArrayUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.LOCATORS_NODE_NAME;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.LOCATOR_ID_ATTRIBUTE;

public class LocatorsIdSuggestionProvider extends SuggestionProvider {

  private final Project project;
  private final List<Consumer<List<String>>> listeners = new ArrayList<>();
  private SuggestionTriggerStrategy triggerStrategy;
  private AggregatedSuggestionProvider.Keys providerKey;
  private String[] excludedLocators = ArrayUtil.EMPTY_STRING_ARRAY;
  private final LocatorReferenceFindService service;
  private VirtualFile virtualFile;
  private Document document;

  public LocatorsIdSuggestionProvider(Project project) {
    this.project = project;
    this.service = LocatorReferenceFindService.getInstance(project);
    this.triggerStrategy = new AlwaysSuggestStrategy();
    providerKey = AggregatedSuggestionProvider.Keys.LOCATOR_ID_CONFIG_SUGGESTION_PROVIDER;
  }

  public void init(VirtualFile virtualFile, Document document, String ... excludedLocators) {
    this.virtualFile = virtualFile;
    this.document = document;
    this.excludedLocators = excludedLocators;
  }

  @Override
  public List<SuggestionItem> getSuggestions() {
    Set<String> allLocators = new LinkedHashSet<>(service.getAllIdentifiers(CrossReferenceType.LOCATOR));
    collectCurrentDocumentLocators(allLocators);
    Set<String> excluded = Set.of(excludedLocators);
    return allLocators.stream()
      .filter(locator -> !excluded.contains(locator))
      .filter(this::excludeLocatorWithoutPrefix)
      .map(locator -> new SuggestionItem("locator id", locator))
      .toList();
  }

  private void collectCurrentDocumentLocators(Set<String> locators) {
    if (virtualFile == null || document == null || document.getDocumentElement() == null) {
      return;
    }
    Node locatorsNode = XMLUtil.findNodeByName(LOCATORS_NODE_NAME, document.getDocumentElement(), false);
    if (locatorsNode == null) {
      return;
    }
    XMLUtil.getChildElements(locatorsNode).stream()
      .map(locatorNode -> XMLUtil.getNodeAttribute(locatorNode, LOCATOR_ID_ATTRIBUTE))
      .filter(locatorIdAttr -> locatorIdAttr != null && !StringUtil.isEmptyOrSpaces(locatorIdAttr.getTextContent()))
      .map(locatorIdAttr -> LocatorsFileUtil.getFullyQualifiedLocatorId(locatorIdAttr.getTextContent(), virtualFile))
      .forEach(locators::add);
  }

  private boolean excludeLocatorWithoutPrefix(final String locator) {
    String pureName = locator.contains(".") ? locator.substring(locator.lastIndexOf('.') + 1) : locator;
    return Arrays.stream(excludedLocators)
      .map(ex -> ex.contains(".") ? ex.substring(ex.lastIndexOf('.') + 1) : ex)
      .noneMatch(pureName::equals);
  }

  @Override
  public void addSuggestionsChangeListener(Consumer<List<String>> listener) {
    listeners.add(listener);
  }

  @Override
  public SuggestionTriggerStrategy getTriggerStrategy() {
    return triggerStrategy;
  }

  @Override
  public void setTriggerStrategy(SuggestionTriggerStrategy strategy) {
    this.triggerStrategy = strategy;
  }

  @Override
  public AggregatedSuggestionProvider.Keys getProviderKey() {
    return providerKey;
  }
}
