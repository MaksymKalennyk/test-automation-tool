// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variable;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.FileEditorManagerEvent;
import com.intellij.openapi.fileEditor.FileEditorManagerListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.injectedValues.VariableValidationUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.ContextAwareSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.FileSubscriber;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.DoubleBraceSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.grid.editor.event.CsvColumnRenamedListener;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.Alarm;
import com.intellij.util.containers.ContainerUtil;
import com.intellij.util.messages.MessageBusConnection;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.tree.DefaultMutableTreeNode;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public final class VariableSuggestionProvider extends SuggestionProvider implements ContextAwareSuggestionProvider,
                                                                                    VariationsFileCache.VariationsUpdatedSubscriber {

  private final List<Consumer<List<String>>> listeners = new ArrayList<>();
  private final Project project;
  private Document xmlDocument;
  private Node xmlNode;
  private List<SuggestionItem> suggestions = new ArrayList<>();
  private VariableParser variableParser;
  private SuggestionTriggerStrategy triggerStrategy;
  private XmlPreviewFileEditor fileEditor;
  private AggregatedSuggestionProvider.Keys providerKey;
  private List<String> currentlyListeningFiles = new ArrayList<>();
  private Alarm refreshAlarm;
  private static final int REFRESH_COALESCE_DELAY_MS = 300;

  /**
   * It's for lazy recollection of suggestions. With {#startFilesChangeSubscription}
   * we start listening to project files changes. When the change happens,
   * we need to recollect suggestions. But it's overload to recollect on each file's changes
   * as it's a lot of I/O operations. So, we set this flag to true and recollect suggestions
   * only when FileEditor gains focus.
   */
  private final AtomicBoolean needToRecollect = new AtomicBoolean(false);

  public VariableSuggestionProvider(Project project) {
    this.project = project;
    variableParser = new VariableParser(true, this);
    triggerStrategy = new DoubleBraceSuggestStrategy();
    providerKey = AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER;
  }

  @Override
  public void init(XmlPreviewFileEditor fileEditor, Node xmlNode) {
    this.fileEditor = fileEditor;
    this.xmlDocument = fileEditor.getDOMDocument();
    this.xmlNode = xmlNode;
    this.refreshAlarm = new Alarm(Alarm.ThreadToUse.SWING_THREAD, fileEditor);
    fileEditor.getProject().getMessageBus().connect(fileEditor)
      .subscribe(CsvColumnRenamedListener.TOPIC, this::onCsvColumnRenamed);
    subscribeOnEditorFocusGain();
    Disposer.register(fileEditor, () -> VariationsFileCache.getInstance().unsubscribe(this));
  }

  private void flushIfDirty() {
    if (needToRecollect.compareAndSet(true, false)) {
      refreshOrDefer();
    }
  }

  @Override
  public List<SuggestionItem> getSuggestions() {
    return collectSuggestions(false);
  }

  private List<SuggestionItem> collectSuggestions(boolean forceRecollect) {
    if (fileEditor == null) {
      return Collections.emptyList();
    }
    Document xmlDocument = fileEditor.getDOMDocument();
    XmlPreviewTree tree = fileEditor.getXmlTree();
    DefaultMutableTreeNode selectedTreeNode = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
    Element selectedElement = fileEditor.getXmlNodeByUiNode(selectedTreeNode);

    if(suggestions.isEmpty() || forceRecollect) {
      suggestions.clear();
      List<SuggestionItem> variableNames = variableParser.getVariablesFromScenario(project.getBasePath(), xmlDocument, selectedElement);
      suggestions.addAll(variableNames);
      startFilesChangeSubscription();
    }
    return suggestions;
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
  public void deregisterListeners(AutocompleteLabeledTextField component) {
    super.deregisterListeners(component);
    listeners.clear();
    VariationsFileCache.getInstance().unsubscribe(this);
  }

  @Override
  public AggregatedSuggestionProvider.Keys getProviderKey() {
    return providerKey;
  }

  private void subscribeOnEditorFocusGain() {
    MessageBusConnection bus = fileEditor.getProject().getMessageBus().connect(fileEditor);
    bus.subscribe(FileEditorManagerListener.FILE_EDITOR_MANAGER, new FileEditorManagerListener() {
      @Override
      public void selectionChanged(@NotNull FileEditorManagerEvent event) {
        if (event.getNewEditor() == VariableSuggestionProvider.this.fileEditor) {
          flushIfDirty();
        }
      }
    });
  }

  private boolean isEditorVisible() {
    if (fileEditor == null) {
      return false;
    }
    FileEditor[] selected = FileEditorManager.getInstance(project).getSelectedEditors();
    return Arrays.asList(selected).contains(fileEditor);
  }

  /**
   * Starts a subscription to listen for file system changes in the given project.
   * It listens to VFS changes (specifically content changes) and updates the list of suggestions
   * if relevant files are created/deleted.
   */
  private void startFilesChangeSubscription() {
    List<String> filesToListen = getFilesThatAreNotBeingListened();
    if (filesToListen.isEmpty()) {
      return;
    }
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

  private List<String> getFilesThatAreNotBeingListened() {
    List<String> filesToListenParserCollected = new ArrayList<>(variableParser.getFilesToListen());

    List<String> filesThatAreCurrentlyBeingListened = new ArrayList<>(currentlyListeningFiles);
    filesToListenParserCollected.removeAll(filesThatAreCurrentlyBeingListened);
    currentlyListeningFiles.addAll(filesToListenParserCollected);
    return filesToListenParserCollected;
  }

  private void startFileChangeSubscription(Path filePath) {
    FileSubscriber.getInstance().subscribe(filePath, changedPath -> {
      refreshOrScheduleCollect();
    });
  }

  private void onCsvColumnRenamed(final VirtualFile changedCsvFile) {
    if (!VariableValidationUtil.shouldRevalidateInjectedValuesOnColumnRename(fileEditor, changedCsvFile)) {
      return;
    }
    refreshOrScheduleCollect();
  }

  private void refreshOrScheduleCollect() {
    if (isEditorVisible()) {
      refreshOrDefer();
    } else {
      needToRecollect.set(true);
    }
  }

  private void refreshOrDefer() {
    if (!isEditorVisible()) {
      needToRecollect.set(true);
      return;
    }
    if (refreshAlarm == null || refreshAlarm.isDisposed()) {
      return;
    }
    refreshAlarm.cancelAllRequests();
    refreshAlarm.addRequest(this::refreshAndNotify, REFRESH_COALESCE_DELAY_MS);
  }

  private void refreshAndNotify() {
    collectSuggestions(true);
    List<String> names = ContainerUtil.map(suggestions, SuggestionItem::getSuggestion);
    listeners.forEach(consumer -> consumer.accept(names));
  }

  @Override
  public void variationsUpdated(String fileName) {
    refreshOrScheduleCollect();
  }

  public static class Builder {

    private final Project project;
    private AggregatedSuggestionProvider.Keys providerKey;

    public Builder(Project project) {
      this.project = project;
    }

    public Builder doubleBracesSuggestProvider() {
      this.providerKey = AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER;
      return this;
    }

    public Builder alwaysSuggestProvider() {
      this.providerKey = AggregatedSuggestionProvider.Keys.PATH_VAR_SUGGESTION_PROVIDER;
      return this;
    }

    public VariableSuggestionProvider build() {
      VariableSuggestionProvider provider = new VariableSuggestionProvider(project);
      if (providerKey.equals(AggregatedSuggestionProvider.Keys.PATH_VAR_SUGGESTION_PROVIDER)) {
        provider.variableParser = new VariableParser(false, provider);
        provider.triggerStrategy = new AlwaysSuggestStrategy();
        provider.providerKey = AggregatedSuggestionProvider.Keys.PATH_VAR_SUGGESTION_PROVIDER;
      }
      return provider;
    }
  }
}
