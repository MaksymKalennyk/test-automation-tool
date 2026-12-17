// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.alias;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.ContextAwareSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import org.w3c.dom.Node;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service(Service.Level.PROJECT)
public final class AliasSuggestionProvider extends SuggestionProvider implements ContextAwareSuggestionProvider {

  private Node xmlNode;
  private SuggestionTriggerStrategy triggerStrategy;

  public AliasSuggestionProvider() {
    triggerStrategy = new AlwaysSuggestStrategy();
  }

  @Override
  public List<SuggestionItem> getSuggestions() {
    if (xmlNode == null) {
      return List.of();
    }
    AliasReferenceFindService service = AliasReferenceFindService.getInstance(ActiveProjectHolder.getActiveProject());
    String scenarioTagName = xmlNode.getLocalName();
    List<String> aliases = service.getAllIdentifiersForScenarioTag(CrossReferenceType.INTEGRATION, scenarioTagName);
    return mapSuggestionsToItems(Map.of(TestlumComponentNamesBundle.message("suggestion.alias.label"), aliases));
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

  @Override
  public void init(XmlPreviewFileEditor fileEditor, Node xmlNode) {
    this.xmlNode = xmlNode;
  }
}
