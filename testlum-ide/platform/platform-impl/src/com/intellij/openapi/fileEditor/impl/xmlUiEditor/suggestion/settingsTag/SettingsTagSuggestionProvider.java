// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.settingsTag;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ConfigFileChangeListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments.ProgramArgumentsChangedListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.tags.SettingsTagXmlDataCollector;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.CommaSeparatorSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.project.Project;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.util.messages.MessageBusConnection;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.*;
import java.util.function.Consumer;

@Service(Service.Level.PROJECT)
public final class SettingsTagSuggestionProvider extends SuggestionProvider {

  private final Set<String> suggestions = new HashSet<>();
  private static volatile boolean isVfsSubscribed = false;
  private Path lastSavedGlobalConfigurationPath;
  private List<Consumer<List<String>>> listeners = new ArrayList<>();
  private final Project project;
  private SuggestionTriggerStrategy triggerStrategy;
  private MessageBusConnection eventBus;

  public SettingsTagSuggestionProvider(@NotNull Project project) {
    this.project = project;
    triggerStrategy = new CommaSeparatorSuggestStrategy();
    lastSavedGlobalConfigurationPath = ActiveProjectHolder.getGlobalConfigPath();
    startFilesChangeSubscription();
    startProgramArgumentsChangeSubscription();
  }

  /**
   * Retrieves a list of tags suggestions based on the global configuration
   * ({@code global-config.xml} by default) file passed to {@code TestlumRunner.jar} for tests execution.
   * These tags can be used as comma-separated values of {@code <tags>} tag content
   * of {@code <settings>} tag inside a {@code scenario.xml} file for filtering
   * scenarios which should be executed
   *
   * @return a list of tags suggestions retrieved from {@code <runScenariosByTag>} tag
   * from global configuration passed to JAR
   */
  @Override
  public List<SuggestionItem> getSuggestions() {
    if (suggestions.isEmpty()) {
      try {
        List<String> collectedTags = SettingsTagXmlDataCollector.retrieveTagsFromGlobalConfig(lastSavedGlobalConfigurationPath);
        suggestions.addAll(collectedTags);
      }
      catch (Exception e) {
        System.err.println(e.getMessage());
      }
    }
    return mapSuggestionsToItems(Map.of(TestlumComponentNamesBundle.message("suggestion.settings.label"), suggestions.stream().toList()));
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
    return SuggestionProviderHolder.getProviderKey(Keys.TAGS);
  }

  /**
   * Starts a subscription to listen for event {@link ConfigFileChangeListener}
   * (that triggers when content of config file changes) and updates the list of suggestions.
   */
  private void startFilesChangeSubscription() {
    if(eventBus == null) {
      eventBus = project.getMessageBus().connect(project);
    }
    eventBus.subscribe(ConfigFileChangeListener.TOPIC, new ConfigFileChangeListener() {
      @Override
      public void configFileChanged() {
        updateTagsSuggestions();
      }
    });
  }

  /**
   * Starts the subscription to listen for changes in program arguments and updates the tag suggestions
   * accordingly.
   * <p>
   * This method subscribes to the {@link ProgramArgumentsChangedListener#TOPIC} event that is
   * getting triggered when the program arguments change.
   * <p>
   * This subscription ensures that the tag suggestions remain consistent with any changes in the program arguments
   * passed to the application.
   */
  private void startProgramArgumentsChangeSubscription() {
    if(eventBus == null) {
      eventBus = project.getMessageBus().connect(project);
    }
    eventBus.subscribe(ProgramArgumentsChangedListener.TOPIC, () -> {
      lastSavedGlobalConfigurationPath = ActiveProjectHolder.getGlobalConfigPath();
      updateTagsSuggestions();
    });
  }

  /**
   * Attaches a listener to suggestions change event.
   * <p>
   * The main use-case for such listeners is adding a possibility to update
   * {@code suggestions} used in UI components without the necessity to redraw
   * (recreate) these components to reflect proper changes in suggestions' values.
   *
   * @param listener action to perform when {@code suggestions} are updated
   *                 in scope of {@link #startFilesChangeSubscription} method
   */
  @Override
  public void addSuggestionsChangeListener(Consumer<List<String>> listener) {
    //todo think about of mechanism of releasing resources and removing
    // unused listeners (e.g. for components which were destroyed and repainted).
    // Perhaps use Weak/PhantomReference for that?? + test the solution if decided to use it
    listeners.add(listener);
  }

  private void updateTagsSuggestions() {
    suggestions.clear();
    List<String> tags = SettingsTagXmlDataCollector.retrieveTagsFromGlobalConfig(lastSavedGlobalConfigurationPath);
    suggestions.addAll(tags);
    listeners.forEach(consumer -> consumer.accept(new ArrayList<>(suggestions)));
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
