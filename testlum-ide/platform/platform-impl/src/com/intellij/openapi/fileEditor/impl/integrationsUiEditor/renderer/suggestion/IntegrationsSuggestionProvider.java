// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.suggestion;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.collector.IntegrationFileNodesCollector;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.TagUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.util.ArrayUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service(Service.Level.PROJECT)
public final class IntegrationsSuggestionProvider extends SuggestionProvider {

  private Node configNode;
  private VirtualFile file;
  private String[] excludedValues = ArrayUtil.EMPTY_STRING_ARRAY;
  private SuggestionTriggerStrategy triggerStrategy;

  public IntegrationsSuggestionProvider() {
    triggerStrategy = new AlwaysSuggestStrategy();
  }

  public void init(Node configNode, VirtualFile file, String ... excludedValues) {
    this.configNode = configNode;
    this.file = file;
    this.excludedValues = excludedValues;
  }

  @Override
  public List<SuggestionItem> getSuggestions() {
    if (configNode == null) {
      return Collections.emptyList();
    }
    UiTagSelectable tag = TagUtil.getTagByIntegrationNodeName(configNode.getParentNode());
    if (tag == null) {
      return Collections.emptyList();
    }
    return fetchAliasSuggestions(tag, configNode.getOwnerDocument());
  }

  private List<SuggestionItem> fetchAliasSuggestions(UiTagSelectable tag, Document document) {
    List<String> suggestions = IntegrationFileNodesCollector.
      collectExactConfigAliasesFromIntegrations(tag, document, file).stream()
      .filter(filePath -> !ArrayUtil.contains(filePath, excludedValues, IntegrationsXmlUtil.getAliasFromConfigNode(configNode)))
      .toList();
    return mapSuggestionsToItems(Map.of(TestlumComponentNamesBundle.message("suggestion.alias.label"), suggestions));
  }

  @Override
  public void addSuggestionsChangeListener(Consumer<List<String>> listener) {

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
    return SuggestionProviderHolder.getProviderKey(Keys.Alias);
  }

}
