// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variation;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileCreateEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileDeleteEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import com.intellij.openapi.vfs.newvfs.events.VFilePropertyChangeEvent;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.util.messages.MessageBusConnection;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

public abstract class DataFileAbstractSuggestionProvider extends SuggestionProvider {

  private final List<String> suggestions = new ArrayList<>();
  private final List<Consumer<List<String>>> listeners = new ArrayList<>();
  private SuggestionTriggerStrategy triggerStrategy;
  private MessageBusConnection eventBus;

  private final Project project;

  public DataFileAbstractSuggestionProvider(Project project) {
    this.project = project;
    triggerStrategy = new AlwaysSuggestStrategy();
    startFilesChangeSubscription();
  }

  /**
   * Retrieves a list of data files suggestions based on the current project.
   *
   * @param project the current project from which to retrieve suggestions
   * @return a list of files suggestions, populated from data directory in the project
   */
  @Override
  public List<SuggestionItem> getSuggestions() {
    if (suggestions.isEmpty()) {
      suggestions.addAll(DataFilesCollector.getFilteredDataFiles(project, getFilesFilter()));
    }
    return mapSuggestionsToItems(Map.of(TestlumComponentNamesBundle.message("suggestion.variations.file.label"), suggestions));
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
    return SuggestionProviderHolder.getProviderKey(Keys.VARIATIONS);
  }

  public abstract Predicate<Path> getFilesFilter();

  /**
   * Starts a subscription to listen for file system changes in the given project.
   * It listens to VFS changes (specifically content changes) and updates the list of suggestions
   * if relevant files are created/deleted.
   */
  private void startFilesChangeSubscription() {
    eventBus = project.getMessageBus().connect(project);
    eventBus.subscribe(VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
      @Override
      public void after(@NotNull List<? extends VFileEvent> events) {
        for (VFileEvent event : events) {
          if (event instanceof VFileCreateEvent) {
            Path newFilePath = Path.of(Objects.requireNonNull(event.getFile()).getPath());
            if (newFilePath.startsWith(DataFilesCollector.getDataDir(project)) &&
                getFilesFilter().test(newFilePath)) {
              suggestions.add(DataFilesCollector.getFileNameFromPath(newFilePath));
              listeners.forEach(consumer -> consumer.accept(suggestions));
            }
          } else if (event instanceof VFileDeleteEvent) {
            Path deletedFilePath = Path.of(Objects.requireNonNull(event.getFile()).getPath());
            if (deletedFilePath.startsWith(DataFilesCollector.getDataDir(project))) {
              suggestions.remove(DataFilesCollector.getFileNameFromPath(deletedFilePath));
              listeners.forEach(consumer -> consumer.accept(suggestions));
            }
          } else if (event instanceof VFilePropertyChangeEvent changeEvent){
            if(VirtualFile.PROP_NAME.equals(changeEvent.getPropertyName())){
              Path oldFilePath = Path.of(Objects.requireNonNull(changeEvent.getOldPath()));
              Path newFilePath = Path.of(Objects.requireNonNull(changeEvent.getNewPath()));
              if(newFilePath.startsWith(DataFilesCollector.getDataDir(project)) &&
                 getFilesFilter().test(newFilePath)
                 && suggestions.contains(DataFilesCollector.getFileNameFromPath(oldFilePath))){
                suggestions.remove(DataFilesCollector.getFileNameFromPath(oldFilePath));
                suggestions.add(DataFilesCollector.getFileNameFromPath(newFilePath));
                listeners.forEach(consumer -> consumer.accept(suggestions));
              }
            }
          }
        }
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

}
