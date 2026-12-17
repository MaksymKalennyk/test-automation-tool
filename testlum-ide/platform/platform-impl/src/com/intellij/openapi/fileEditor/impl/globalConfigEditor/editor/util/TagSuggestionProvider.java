// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class TagSuggestionProvider extends SuggestionProvider {

  private final GlobalConfigFileHelper fileHelper;
  private SuggestionTriggerStrategy triggerStrategy;
  private String excludedTag = "";

  public TagSuggestionProvider(GlobalConfigFileHelper helper) {
    fileHelper = helper;
    triggerStrategy = new AlwaysSuggestStrategy();
  }

  @Override
  public List<SuggestionItem> getSuggestions() {
    return fileHelper.getAllTagsFromGlobalConfig()
      .stream()
      .filter(tag -> !tag.equals(excludedTag))
      .map(tagName -> {
        return new SuggestionItem("", tagName);
      })
      .collect(Collectors.toList());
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
    return AggregatedSuggestionProvider.Keys.GLOBAL_CONFIG_TAG_SUGGESTION_PROVIDER;
  }

  public void setExcludedTag(String excludedTag) {
    this.excludedTag = excludedTag;
  }
}
