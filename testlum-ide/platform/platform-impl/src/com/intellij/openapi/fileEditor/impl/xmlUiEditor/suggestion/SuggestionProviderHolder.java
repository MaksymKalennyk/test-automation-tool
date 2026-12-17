// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion;

import com.intellij.openapi.project.Project;

import java.util.Map;

public class SuggestionProviderHolder {

  private static final Map<String, AggregatedSuggestionProvider.Keys> providers = Map.ofEntries(
    Map.entry(SuggestionProvider.Keys.LOCATOR, AggregatedSuggestionProvider.Keys.LOCATOR_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.FROM_LOCATOR, AggregatedSuggestionProvider.Keys.LOCATOR_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.TO_LOCATOR, AggregatedSuggestionProvider.Keys.LOCATOR_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.TAGS, AggregatedSuggestionProvider.Keys.SETTINGS_TAG_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.VARIATIONS, AggregatedSuggestionProvider.Keys.VARIATIONS_FILE_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.Alias, AggregatedSuggestionProvider.Keys.ALIAS_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.API_ALIAS, AggregatedSuggestionProvider.Keys.ALIAS_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.HTTP_CONTENT_TYPE, AggregatedSuggestionProvider.Keys.HTTP_CONTENT_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.CONDITION, AggregatedSuggestionProvider.Keys.CONDITION_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.EXPECTED_FILES, AggregatedSuggestionProvider.Keys.EXPECTED_FILES_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.PATH_VAR, AggregatedSuggestionProvider.Keys.PATH_VAR_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.PATH_QUERYABLE_FILES, AggregatedSuggestionProvider.Keys.PATH_QUERYABLE_FILES_SUGGESTION_PROVIDER),
    Map.entry(SuggestionProvider.Keys.DATASET, AggregatedSuggestionProvider.Keys.DATASET_SUGGESTION_PROVIDER)
  );

  public static SuggestionProvider getProvider(String id, Project project) {
    return AggregatedSuggestionProvider.createProvidersAggregation(project, getProviderKey(id));
  }

  public static AggregatedSuggestionProvider.Keys getProviderKey(String id) {
    try {
      AggregatedSuggestionProvider.Keys providerKey = null;
      if (providers.containsKey(id)) {
        providerKey = providers.get(id);
      }
      return providerKey;
    } catch (Exception e) {
      System.err.println("Unable to initialize provider");
      e.printStackTrace();
    }
    return null;
  }
}
