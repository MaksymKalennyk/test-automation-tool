// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.suggestion;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ProgramArgumentsCollector;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.project.Project;
import com.intellij.util.ArrayUtil;
import com.intellij.util.containers.ContainerUtil;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class LocatorFilesSuggestionProvider extends SuggestionProvider {

  private final Project project;
  private final List<Consumer<List<String>>> listeners = new ArrayList<>();
  private SuggestionTriggerStrategy triggerStrategy;
  private AggregatedSuggestionProvider.Keys providerKey;
  private List<SuggestionItem> suggestions = new ArrayList<>();
  private String[] excludedFiles = ArrayUtil.EMPTY_STRING_ARRAY;

  public LocatorFilesSuggestionProvider(Project project) {
    this.project = project;
    this.triggerStrategy = new AlwaysSuggestStrategy();
    providerKey = AggregatedSuggestionProvider.Keys.LOCATOR_FILES_CONFIG_SUGGESTION_PROVIDER;
  }

  public void init(String ... excludedFiles) {
    this.excludedFiles = excludedFiles;
  }

  @Override
  public List<SuggestionItem> getSuggestions() {
    if (suggestions.isEmpty()) {
      Path locatorsDirPath = getComponentDirPath();
      return ContainerUtil.map(
        FileUtils.findXmlFilesInDir(locatorsDirPath).stream()
          .map(path -> FileUtils.toRelativeUnixPath(locatorsDirPath.relativize(Path.of(path))))
          .filter(filePath -> !ArrayUtil.contains(filePath, excludedFiles))
          .toList(),
        locator -> new SuggestionItem("locator file", locator));
    }
    return suggestions;
  }

  private Path getComponentDirPath() {
    String resourcePath = ActiveProjectHolder.getResourcePath();
    if (resourcePath == null) {
      ProgramArgumentsCollector.collectProgramArguments(project);
      resourcePath = ActiveProjectHolder.getResourcePath();
    }
    return Path.of(resourcePath + "/locators/component");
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
