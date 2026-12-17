// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.file;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.file.finder.ScenarioPathQueryableFilesFinder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.project.Project;

public final class PathQueryableFileSuggestionProvider extends ScenarioFileSuggestionProvider {

  public PathQueryableFileSuggestionProvider(Project project) {
    super(project, new ScenarioPathQueryableFilesFinder(), new AlwaysSuggestStrategy());
  }

  @Override
  public AggregatedSuggestionProvider.Keys getProviderKey() {
    return SuggestionProviderHolder.getProviderKey(Keys.PATH_QUERYABLE_FILES);
  }

}
