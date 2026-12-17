// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.condition;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.ContextAwareSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.FileSubscriber;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.ConditionSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class ConditionSuggestionProvider extends SuggestionProvider implements ContextAwareSuggestionProvider {

  private final List<Consumer<List<String>>> listeners = new ArrayList<>();
  private final ConditionParser conditionParser;
  private final Project project;
  private Document xmlDocument;
  private Node xmlNode;
  private List<SuggestionItem> suggestions = new ArrayList<>();
  private SuggestionTriggerStrategy triggerStrategy;

  public ConditionSuggestionProvider(Project project) {
    this.project = project;
    conditionParser = new ConditionParser();
    triggerStrategy = new ConditionSuggestStrategy();
  }

  @Override
  public void init(XmlPreviewFileEditor fileEditor, Node xmlNode) {
    this.xmlDocument = fileEditor.getDOMDocument();
    this.xmlNode = xmlNode;
  }

  @Override
  public List<SuggestionItem> getSuggestions() {
    if(suggestions.isEmpty()) {
      List<SuggestionItem> variableNames = conditionParser.getConditionsFromScenario(project.getBasePath(), xmlDocument, xmlNode);
      suggestions.addAll(variableNames);
      startFilesChangeSubscription();
    }
    return suggestions;
  }

  @Override
  public void deregisterListeners(AutocompleteLabeledTextField component) {
    super.deregisterListeners(component);
    listeners.clear();
  }

  @Override
  public AggregatedSuggestionProvider.Keys getProviderKey() {
    return SuggestionProviderHolder.getProviderKey(Keys.CONDITION);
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
   * Starts a subscription to listen for file system changes in the given project.
   * It listens to VFS changes (specifically content changes) and updates the list of suggestions
   * if relevant files are created/deleted.
   */
  private void startFilesChangeSubscription() {
    List<String> filesToListen = conditionParser.getFilesToListen();
    VirtualFile[] files = FileEditorManager.getInstance(project).getSelectedFiles();
    if(files.length > 0){
      String currentFilePath = files[0].getPath();
      if( !filesToListen.contains( currentFilePath ) ) {
        filesToListen.add(currentFilePath);
      }
    }
    for (String filePath : filesToListen) {
      Path path = Path.of(filePath);
      ApplicationManager.getApplication().invokeLater(() -> {
        startFileChangeSubscription(path);
      });
    }
  }

  private void startFileChangeSubscription(Path filePath) {
    FileSubscriber.getInstance().subscribe(filePath, changedPath -> {
      getSuggestions();
      listeners.forEach(consumer -> consumer.accept(ContainerUtil.map(suggestions, SuggestionItem::getSuggestion)));
    });
  }
}
