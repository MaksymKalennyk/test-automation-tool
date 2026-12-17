// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceChangeListener;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.locator.LocatorReferenceFindService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.util.messages.MessageBusConnection;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A suggestion provider implementation that retrieves locator suggestions from XML files.
 * It monitors changes in the Virtual File System (VFS) and updates the suggestions accordingly
 * when relevant files are modified. It also listens to editor events to ensure suggestions are refreshed
 * when necessary.
 */
@Service(Service.Level.PROJECT)
public final class LocatorSuggestionProvider extends SuggestionProvider {

  private final Project project;
  private final LocatorIdsHolder locatorIdsHolder = LocatorIdsHolder.getInstance();
  private final List<Consumer<List<String>>> listeners = new ArrayList<>();
  private SuggestionTriggerStrategy triggerStrategy;
  private MessageBusConnection eventBus;

  public LocatorSuggestionProvider(@NotNull Project project) {
    this.project = project;
    this.triggerStrategy = new AlwaysSuggestStrategy();
    subscribeToChanges();
  }

  /**
   * Retrieves a list of locator suggestions based on the current project.
   * If the suggestions are not yet populated, they are fetched using the {@link LocatorFilesParser}.
   *
   * @return a list of locator suggestions, populated from XML files in the project
   */
  @Override
  public List<SuggestionItem> getSuggestions() {
    List<String> locatorIds = LocatorReferenceFindService.getInstance(project).getAllIdentifiers(CrossReferenceType.LOCATOR);
    locatorIdsHolder.updateLocatorSuggestions(locatorIds);
    return mapSuggestionsToItems(Map.of(TestlumComponentNamesBundle.message("suggestion.locator.label"), locatorIds));
  }

  @Override
  public void deregisterListeners(AutocompleteLabeledTextField component) {
    super.deregisterListeners(component);
    if(eventBus != null) {
      eventBus.disconnect();
      eventBus = null;
    }
    listeners.clear();
  }

  @Override
  public AggregatedSuggestionProvider.Keys getProviderKey() {
    return SuggestionProviderHolder.getProviderKey(Keys.LOCATOR);
  }

  private void subscribeToChanges() {
    eventBus = project.getMessageBus().connect(project);
    eventBus.subscribe(CrossReferenceChangeListener.TOPIC, typeId -> {
      if (CrossReferenceType.LOCATOR.getTypeId().equals(typeId)) {
        List<String> locatorIds = LocatorReferenceFindService.getInstance(project).getAllIdentifiers(CrossReferenceType.LOCATOR);
        locatorIdsHolder.updateLocatorSuggestions(locatorIds);
        listeners.forEach(consumer -> consumer.accept(locatorIds));
      }
    });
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

  public List<String> getLocatorIds() {
    if (DumbService.isDumb(project)) {
      return Collections.emptyList();
    }
    return LocatorReferenceFindService.getInstance(project).getAllIdentifiers(CrossReferenceType.LOCATOR);
  }
}
