// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledSpinner;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util.DeduplicatedScheduler;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.util.ArrayUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import javax.swing.*;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class RepeatRenderer extends DefaultTagRenderer {

  private static final long UPDATE_NODES_NUMERATION_DEDUPLICATION_WINDOWS = 500L;

  private static final String EMPTY_STRING = "";

  private static final String VARIATIONS_ATTRIBUTE = TestlumAttributeNamesBundle.message("attribute.variations");

  private static final String TIMES_ATTRIBUTE = TestlumAttributeNamesBundle.message("attribute.times");

  @Override
  protected void createSubTagFields(JPanel panel, Element currentNode) {
    //no-op
  }

  @Override
  protected void createAttributeFields(JPanel panel, Element currentNode) {
    super.createAttributeFields(panel, currentNode);
    super.addAllOptionalAttributeFieldsToDropDownSection(panel);
    JPanel optionalPanelComponent = PanelFactory.getOptionalPanelComponent(panel);
    if (optionalPanelComponent == null) {
      return;
    }
    cleanupPanelsForFutureCreation(optionalPanelComponent);
    String selectedState = determineInitialState(currentNode);
    LabeledComboBox repeatOptions = createRepeatTypeOptions(selectedState, optionalPanelComponent);
    updateAttributeField(optionalPanelComponent, selectedState, currentNode, fileEditor);
    repeatOptions.addActionListener(e -> updateAttributeField(optionalPanelComponent, (String)repeatOptions.getSelectedItem(), currentNode, fileEditor));
  }

  private void cleanupPanelsForFutureCreation(JPanel optionalPanelComponent) {
    removeTimesComponentsFromPanel(optionalPanelComponent);
    removeVariationsComponentsFromPanel(optionalPanelComponent);
  }

  private void removeTimesComponentsFromPanel(JPanel optionalPanelComponent) {
    Optional<LabeledSpinner> timesComponent = PanelFactory.findLabeledComponentByLabel(optionalPanelComponent, LabeledSpinner.class, TestlumComponentNamesBundle.message("times.spinner.label"), LabeledSpinner::getLabelName);
    timesComponent.ifPresent(optionalPanelComponent::remove);
  }

  private void removeVariationsComponentsFromPanel(JPanel optionalPanelComponent) {
    Arrays.stream(optionalPanelComponent.getComponents())
      .filter(AutocompleteLabeledTextField.class::isInstance)
      .map(AutocompleteLabeledTextField.class::cast)
      .filter(component -> component.getLabelText().startsWith(
              TestlumComponentNamesBundle.message("variations.autocomplete.label")))
      .findFirst()
      .ifPresent(optionalPanelComponent::remove);
  }

  private String determineInitialState(Element node) {
    return node.hasAttribute(VARIATIONS_ATTRIBUTE) ? VARIATIONS_ATTRIBUTE : TIMES_ATTRIBUTE;
  }

  private LabeledComboBox createRepeatTypeOptions(String selectedState, JPanel optionalPanelComponent) {
    LabeledComboBox repeatOptions = new LabeledComboBox(TestlumComponentNamesBundle.message("combobox.label"));
    repeatOptions.setModel(new DefaultComboBoxModel<>(ArrayUtil.toStringArray(List.of(TIMES_ATTRIBUTE, VARIATIONS_ATTRIBUTE))));
    repeatOptions.setSelectedItem(selectedState);
    optionalPanelComponent.add(repeatOptions, 0);
    return repeatOptions;
  }

  protected void updateAttributeField(JPanel targetPanel, String selectedState, Node currentNode, XmlPreviewFileEditor fileEditor) {
    cleanupPanelsForFutureCreation(targetPanel);
    if (TIMES_ATTRIBUTE.equals(selectedState)) {
      XMLUtil.removeAttribute(currentNode, VARIATIONS_ATTRIBUTE);
      targetPanel.add(createTimesSpinner(selectedState, currentNode, fileEditor));
    }
    else {
      XMLUtil.removeAttribute(currentNode, TIMES_ATTRIBUTE);
      SuggestionProvider variationsProvider = SuggestionProviderHolder.getProvider(SuggestionProvider.Keys.VARIATIONS, fileEditor.getProject());
      targetPanel.add(createVariationsField(selectedState, currentNode, variationsProvider));
    }
    ScenarioXmlValidator.getInstance().validate(fileEditor.getDOMDocument());
    updateNodesNumeration();
    scheduleUIRefresh(targetPanel);
  }

  private LabeledSpinner createTimesSpinner(String selectedState, Node currentNode, XmlPreviewFileEditor fileEditor) {
    String labelName = UIFieldUtil.formatFieldName(selectedState, false);
    Consumer<Integer> spinnerChangeConsumer = newValue -> {
      XMLUtil.setAttribute(currentNode, TIMES_ATTRIBUTE, String.valueOf(newValue));
      ApplicationManager.getApplication().invokeLater(this::updateNodesNumeration);
    };
    LabeledSpinner spinner = PanelFactory.createSpinner(labelName, currentNode, TIMES_ATTRIBUTE, spinnerChangeConsumer, fileEditor);
    UIFieldUtil.addFieldValidation(spinner, TIMES_ATTRIBUTE, getTag());
    return spinner;
  }

  private AutocompleteLabeledTextField createVariationsField(String selectedState, Node currentNode, SuggestionProvider provider) {
    String labelName = UIFieldUtil.formatFieldName(selectedState, true);
    AutocompleteLabeledTextField variationsField = new AutocompleteLabeledTextField(labelName, provider);
    String variationsValue = XMLUtil.getNodeAttributeValue(currentNode, VARIATIONS_ATTRIBUTE).isEmpty() ? EMPTY_STRING : XMLUtil.getNodeAttributeValue(currentNode, VARIATIONS_ATTRIBUTE);
    variationsField.setText(variationsValue);
    XMLUtil.setAttribute(currentNode, VARIATIONS_ATTRIBUTE, variationsValue);
    UIFieldUtil.addFieldValidation(variationsField, VARIATIONS_ATTRIBUTE, getTag());
    DeduplicatedScheduler scheduler = new DeduplicatedScheduler(UPDATE_NODES_NUMERATION_DEDUPLICATION_WINDOWS);
    UIFieldUtil.addChangeListener(variationsField, currentNode, newValue -> {
      XMLUtil.setAttribute(currentNode, VARIATIONS_ATTRIBUTE, newValue);
      scheduler.scheduleTask(this::updateNodesNumeration);
    }, fileEditor.getAttributesPanel().getListenersHolder());
    return variationsField;
  }

  private void updateNodesNumeration() {
    NodeNumerator.numerateNodes(fileEditor.getDOMDocument().getDocumentElement(), fileEditor);
  }
}
