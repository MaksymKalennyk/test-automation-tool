// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion;

import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.suggestion.LocatorFilesSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.suggestion.LocatorsIdSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.alias.AliasSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.condition.ConditionSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.dataset.DatasetSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.file.ExpectedFilesSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.file.PathQueryableFileSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.http.contentType.HttpContentTypeSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator.LocatorSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.settingsTag.SettingsTagSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.AlwaysSuggestStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.strategy.SuggestionTriggerStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variable.VariableSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variation.VariationsSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.project.Project;
import org.w3c.dom.Element;

import javax.swing.tree.DefaultMutableTreeNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public class AggregatedSuggestionProvider extends SuggestionProvider {

  static Map<Keys, ProviderConstructor> providers = Map.ofEntries(
    Map.entry(
      Keys.LOCATOR_SUGGESTION_PROVIDER,
      new ProviderConstructor(LocatorSuggestionProvider.class, (Project project) -> project.getService(LocatorSuggestionProvider.class))
    ),
    Map.entry(
      Keys.SETTINGS_TAG_SUGGESTION_PROVIDER,
      new ProviderConstructor(SettingsTagSuggestionProvider.class, (Project project) -> project.getService(SettingsTagSuggestionProvider.class))
    ),
    Map.entry(
      Keys.VARIABLE_SUGGESTION_PROVIDER,
      new ProviderConstructor(VariableSuggestionProvider.class, (Project project) -> new VariableSuggestionProvider.Builder(project).doubleBracesSuggestProvider().build())
    ),
    Map.entry(
      Keys.VARIATIONS_FILE_SUGGESTION_PROVIDER,
      new ProviderConstructor(VariationsSuggestionProvider.class, (Project project) ->  project.getService(VariationsSuggestionProvider.class))
    ),
    Map.entry(
      Keys.DATASET_SUGGESTION_PROVIDER,
      new ProviderConstructor(DatasetSuggestionProvider.class, (Project project) ->  project.getService(DatasetSuggestionProvider.class))
    ),
    Map.entry(
      Keys.ALIAS_SUGGESTION_PROVIDER,
      new ProviderConstructor(AliasSuggestionProvider.class, (Project project) -> project.getService(AliasSuggestionProvider.class))
    ),
    Map.entry(
      Keys.HTTP_CONTENT_SUGGESTION_PROVIDER,
      new ProviderConstructor(HttpContentTypeSuggestionProvider.class, (Project project) ->  project.getService(HttpContentTypeSuggestionProvider.class))
    ),
    Map.entry(
      Keys.CONDITION_SUGGESTION_PROVIDER,
      new ProviderConstructor(ConditionSuggestionProvider.class, (Project project) -> new ConditionSuggestionProvider(project))
    ),
    Map.entry(
      Keys.EXPECTED_FILES_SUGGESTION_PROVIDER,
      new ProviderConstructor(ExpectedFilesSuggestionProvider.class, (Project project) -> new ExpectedFilesSuggestionProvider(project))
    ),
    Map.entry(
      Keys.PATH_QUERYABLE_FILES_SUGGESTION_PROVIDER,
      new ProviderConstructor(PathQueryableFileSuggestionProvider.class, (Project project) -> new PathQueryableFileSuggestionProvider(project))
    ),
    Map.entry(
      Keys.PATH_VAR_SUGGESTION_PROVIDER,
      new ProviderConstructor(VariableSuggestionProvider.class, (Project project) -> new VariableSuggestionProvider.Builder(project).alwaysSuggestProvider().build())
    ),
    Map.entry(
      Keys.LOCATOR_ID_CONFIG_SUGGESTION_PROVIDER,
      new ProviderConstructor(LocatorsIdSuggestionProvider.class, (Project project) -> new LocatorsIdSuggestionProvider(project))
    ),
    Map.entry(
      Keys.LOCATOR_FILES_CONFIG_SUGGESTION_PROVIDER,
      new ProviderConstructor(LocatorFilesSuggestionProvider.class, (Project project) -> new LocatorFilesSuggestionProvider(project))
    )
  );

  private final List<SuggestionProvider> suggestionProviders;

  private AggregatedSuggestionProvider(List<SuggestionProvider> suggestionProviders) {
    this.suggestionProviders = suggestionProviders;
  }

  public static AggregatedSuggestionProvider createProvidersAggregation(Project project, Keys ... keys) {
    List<SuggestionProvider> suggestionProviders = new ArrayList<>();
    for(Keys key : keys) {
      if(key != null && providers.containsKey(key)) {
        suggestionProviders.add(getSuggestionProvider(project, key));
      }
    }
    return new AggregatedSuggestionProvider(suggestionProviders);
  }

  public static SuggestionProvider getSuggestionProvider(Project project, Keys key) {
    return providers.get(key).constructor.apply(project);
  }

  public <T extends SuggestionProvider> Optional<T> getProvider(final Class<T> providerClass) {
    for (SuggestionProvider provider : suggestionProviders) {
      if (providerClass.isInstance(provider)) {
        return Optional.of((T) provider);
      }
    }
    return Optional.empty();
  }

  public AggregatedSuggestionProvider initProviders(XmlPreviewFileEditor fileEditor) {
    XmlPreviewTree tree = fileEditor.getXmlTree();
    DefaultMutableTreeNode selectedTreeNode = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
    Element selectedElement = fileEditor.getXmlNodeByUiNode(selectedTreeNode);

    for (SuggestionProvider provider : suggestionProviders) {
      if(provider instanceof ContextAwareSuggestionProvider contextSuggestionProvider) {
        contextSuggestionProvider.init(fileEditor, selectedElement);
      }
    }
    return this;
  }

  @Override
  public List<SuggestionItem> getSuggestions() {
    // no-op
    return List.of();
  }

  @Override
  public void addSuggestionsChangeListener(Consumer<List<String>> listener) {
    for (SuggestionProvider provider : suggestionProviders) {
      provider.addSuggestionsChangeListener(listener);
    }
  }

  @Override
  public void showSuggestions(boolean isShownForcibly, AutocompleteLabeledTextField component) {
    // no-op
  }

  @Override
  public SuggestionTriggerStrategy getTriggerStrategy() {
    // no-op
    return new AlwaysSuggestStrategy();
  }

  @Override
  public void setTriggerStrategy(SuggestionTriggerStrategy strategy) {
    // no-op
  }

  @Override
  public void addDocumentListener(AutocompleteLabeledTextField component) {
    for (SuggestionProvider provider : suggestionProviders) {
      provider.addDocumentListener(component);
    }
  }

  @Override
  public void deregisterListeners(AutocompleteLabeledTextField component) {
    for (SuggestionProvider provider : suggestionProviders) {
      provider.deregisterListeners(component);
    }
  }

  @Override
  public int getInsertPosition(AutocompleteLabeledTextField component, String value) {
    int index = 0;
    for(SuggestionProvider suggestionProvider : suggestionProviders){
      int providerIndex = suggestionProvider.getInsertPosition(component, value);
      if(providerIndex != -1){
        index = providerIndex;
      }
    }
    return index;
  }

  @Override
  public int getEndPosition(AutocompleteLabeledTextField component, String value) {
    int index = component.getText().length();
    for (SuggestionProvider suggestionProvider : suggestionProviders) {
      index = suggestionProvider.getEndPosition(component, value);
    }
    return index;
  }

  @Override
  public Keys getProviderKey() {
    // no-op
    return null;
  }

  public enum Keys{
    LOCATOR_SUGGESTION_PROVIDER,
    SETTINGS_TAG_SUGGESTION_PROVIDER,
    VARIABLE_SUGGESTION_PROVIDER,
    VARIATIONS_FILE_SUGGESTION_PROVIDER,
    ALIAS_SUGGESTION_PROVIDER,
    HTTP_CONTENT_SUGGESTION_PROVIDER,
    CONDITION_SUGGESTION_PROVIDER,
    EXPECTED_FILES_SUGGESTION_PROVIDER,
    PATH_VAR_SUGGESTION_PROVIDER,
    PATH_QUERYABLE_FILES_SUGGESTION_PROVIDER,
    DATASET_SUGGESTION_PROVIDER,
    LOCATOR_ID_CONFIG_SUGGESTION_PROVIDER,
    LOCATOR_FILES_CONFIG_SUGGESTION_PROVIDER,
    GLOBAL_CONFIG_TAG_SUGGESTION_PROVIDER,
  }

  record ProviderConstructor(
    Class<? extends SuggestionProvider> providerClass,
    Function<Project, SuggestionProvider> constructor) {}
}
