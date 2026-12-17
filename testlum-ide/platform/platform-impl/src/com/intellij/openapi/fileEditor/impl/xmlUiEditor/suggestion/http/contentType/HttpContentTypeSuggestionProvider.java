// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.http.contentType;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumProjectDataBundle;


import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Service(Service.Level.PROJECT)
public final class HttpContentTypeSuggestionProvider extends SuggestionProvider {

  private SuggestionTriggerStrategy triggerStrategy;
  private final List<String> contentTypeSuggestion = getHttpParamsFromPropertiesAsList();

  public HttpContentTypeSuggestionProvider() {
    super();
    triggerStrategy = new AlwaysSuggestStrategy();
  }

  private List<String> getHttpParamsFromPropertiesAsList() {
    return Arrays.stream(TestlumProjectDataBundle.message("http.contentType.options").split(",")).toList();
  }

  @Override
  public List<SuggestionItem> getSuggestions() {
    return mapSuggestionsToItems(Map.of(TestlumComponentNamesBundle.message("suggestion.content.type.label"), contentTypeSuggestion));
  }

  @Override
  public void addSuggestionsChangeListener(Consumer<List<String>> listener) {
    //no-op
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
    return SuggestionProviderHolder.getProviderKey(Keys.HTTP_CONTENT_TYPE);
  }
}
