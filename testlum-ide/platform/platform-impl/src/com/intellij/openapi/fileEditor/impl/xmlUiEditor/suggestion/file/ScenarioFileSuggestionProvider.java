// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.file;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.ContextAwareSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.file.finder.ScenarioFileFinder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.openapi.vfs.newvfs.BulkFileListener;
import com.intellij.openapi.vfs.newvfs.events.VFileCreateEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileDeleteEvent;
import com.intellij.openapi.vfs.newvfs.events.VFileEvent;
import com.intellij.util.containers.ContainerUtil;
import com.intellij.util.messages.MessageBusConnection;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Node;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public abstract class ScenarioFileSuggestionProvider extends SuggestionProvider implements ContextAwareSuggestionProvider {

  private final List<Consumer<List<String>>> listeners = new ArrayList<>();
  private final ScenarioFileFinder filesFinder;
  private final Project project;
  private Node xmlNode;
  private List<SuggestionItem> suggestions = new ArrayList<>();
  private SuggestionTriggerStrategy triggerStrategy;
  private XmlPreviewFileEditor xmlPreviewFileEditor;
  private MessageBusConnection eventBus;

  protected ScenarioFileSuggestionProvider(Project project, ScenarioFileFinder filesFinder, SuggestionTriggerStrategy triggerStrategy) {
    this.project = project;
    this.filesFinder = filesFinder;
    this.triggerStrategy = triggerStrategy;
  }

  @Override
  public void init(XmlPreviewFileEditor fileEditor, Node xmlNode) {
    this.xmlPreviewFileEditor = fileEditor;
    this.xmlNode = xmlNode;
  }

  @Override
  public List<SuggestionItem> getSuggestions() {
    if(suggestions.isEmpty()) {
      VirtualFile parentDir = xmlPreviewFileEditor.getFile().getParent();
      startDirChangeSubscription(parentDir);
      suggestions.addAll(filesFinder.getFilesFromScenarioDirectory(parentDir.toNioPath()));
    }
    return suggestions;
  }

  @Override
  public void deregisterListeners(AutocompleteLabeledTextField component) {
    super.deregisterListeners(component);
    listeners.clear();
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

  /**
   * Starts a subscription to listen for file system changes in the given directory.
   * It listens to VFS changes (created/deleted) and updates the list of suggestions.
   */
  private void startDirChangeSubscription(VirtualFile directory) {
    eventBus = project.getMessageBus().connect(project);
    eventBus.subscribe(VirtualFileManager.VFS_CHANGES, new BulkFileListener() {
      @Override
      public void after(@NotNull List<? extends VFileEvent> events) {
        for (VFileEvent event : events) {
          if (event instanceof VFileCreateEvent || event instanceof VFileDeleteEvent) {
            String changedFilePath = Objects.requireNonNull(event.getFile()).getPath();
            if (changedFilePath.contains(directory.getPath()) && filesFinder.isFileApplicable(Path.of(changedFilePath))) {
              suggestions.clear();
              suggestions.addAll(filesFinder.getFilesFromScenarioDirectory(directory.toNioPath()));
              listeners.forEach(consumer -> consumer.accept(ContainerUtil.map(suggestions, SuggestionItem::getSuggestion)));
            }
          }
        }
      }
    });
  }

}
