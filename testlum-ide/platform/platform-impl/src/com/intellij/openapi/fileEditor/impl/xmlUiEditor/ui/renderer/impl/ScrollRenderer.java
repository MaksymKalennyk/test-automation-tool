// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.LocatorStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Element;

import javax.swing.*;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ScrollRenderer extends DefaultTagRenderer {

  private static final String ASTERISK = "*";

  private static final String INNER_TYPE = "inner";

  private static final String LOCATOR_STRATEGY_LABEL = TestlumComponentNamesBundle.message("locator.strategy.label");

  private static final String LOCATOR_STRATEGY_NODE_NAME = TestlumNodeNamesBundle.message("node.locatorStrategy");

  private static final String LOCATOR_NODE_NAME = TestlumNodeNamesBundle.message("node.locator");

  private static final String LOCATOR_LABEL = TestlumComponentNamesBundle.message("locator.label");

  private int positionToInsertComponents;

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    //no-op
  }

  @Override
  protected void createAttributeFields(JPanel panel, Element currentNode) {
    super.createAttributeFields(panel, currentNode);
    super.addAllOptionalAttributeFieldsToDropDownSection(panel);
    JPanel optionalRoundPanel = PanelFactory.getOptionalPanelComponent(panel);
    cleanUpLocatorRelatedComponentsBeforeCreation(optionalRoundPanel);
    Optional<LabeledComboBox> scrollTypeComboBox = PanelFactory.findComponentByClass(panel, LabeledComboBox.class);
    scrollTypeComboBox.ifPresent(typeOptionsBox -> handleComboboxUpdateLogicWithComponents(panel, optionalRoundPanel, currentNode, scrollTypeComboBox.get()));
  }

  private void handleComboboxUpdateLogicWithComponents(JPanel parentPanel, JPanel optionalRoundPanel, Element currentNode, LabeledComboBox scrollTypeComboBox) {
    positionToInsertComponents = parentPanel.getComponentCount() - 1;
    String selectedOption = ((String)scrollTypeComboBox.getSelectedItem());
    handleComponentsUpdateBasedOnScrollType(currentNode, selectedOption, parentPanel, optionalRoundPanel);
    scrollTypeComboBox.addActionListener(e -> {
      handleUpdateOfScrollTypeOptions(parentPanel,optionalRoundPanel, currentNode, scrollTypeComboBox);
    });
  }

  private void handleUpdateOfScrollTypeOptions(JPanel panel, JPanel optionalRoundPanel, Element currentNode, LabeledComboBox scrollTypeComboBox) {
    String stateChangedScrollType = (String)scrollTypeComboBox.getSelectedItem();
    handleComponentsUpdateBasedOnScrollType(currentNode, stateChangedScrollType, panel, optionalRoundPanel);
  }

  private void cleanUpLocatorRelatedComponentsBeforeCreation(JPanel panel) {
    removeLocatorFromPanel(panel, false);
    removeLocatorStrategyFromPanel(panel);
  }

  private void handleComponentsUpdateBasedOnScrollType(Element currentNode, String selectedOption, JPanel panel, JPanel optionalRoundPanel) {
    removeLocatorRelatedFields(panel, optionalRoundPanel);
    if (selectedOption.equals(INNER_TYPE)) {
      SuggestionProvider locatorProvider = SuggestionProviderHolder.getProvider(SuggestionProvider.Keys.LOCATOR, fileEditor.getProject());
      createLocatorRelatedData(currentNode, panel, locatorProvider, optionalRoundPanel);
    }
    else {
      removeLocatorRelatedFields(panel, optionalRoundPanel);
      XMLUtil.removeAttribute(currentNode, TestlumAttributeNamesBundle.message("locator.attribute"));
      XMLUtil.removeAttribute(currentNode, TestlumAttributeNamesBundle.message("locatorStrategy.attribute"));
    }
    scheduleUIRefresh(panel);
  }

  private void createLocatorRelatedData(Element currentNode, JPanel panel, SuggestionProvider locatorProvider, JPanel optionalRoundPanel) {
    addLocatorToThePanel(panel, currentNode, locatorProvider, getTag());
    addLocatorStrategyToThePanel(panel, optionalRoundPanel, currentNode);
  }

  private void removeLocatorRelatedFields(JPanel panel, JPanel optionalRoundPanel) {
    removeLocatorFromPanel(panel, true);
    removeLocatorStrategyFromPanel(optionalRoundPanel);
  }

  private void addLocatorToThePanel(JPanel targetPanel,
                                    Element xmlElement,
                                    SuggestionProvider locatorProvider,
                                    Tag<?> tag) {
    AutocompleteLabeledTextField locatorField = new AutocompleteLabeledTextField(LOCATOR_LABEL, locatorProvider);
    locatorField.markLabelAsRequired();
    locatorField.setText(XMLUtil.getNodeAttributeValue(xmlElement, LOCATOR_NODE_NAME));
    locatorField.setName(LOCATOR_LABEL);
    UIFieldUtil.addFieldValidation(locatorField, LOCATOR_NODE_NAME, tag);
    UIFieldUtil.addChangeListener(locatorField, xmlElement,
       newValue -> XMLUtil.setAttribute(xmlElement, LOCATOR_NODE_NAME, newValue), fileEditor.getAttributesPanel().getListenersHolder());
    targetPanel.add(locatorField, positionToInsertComponents);
  }

  private void addLocatorStrategyToThePanel(JPanel mainPanel, JPanel targetPanel, Element xmlElement) {
    List<String> strategyOptions = Arrays.stream(LocatorStrategy.values())
      .map(LocatorStrategy::value)
      .toList();
    LabeledComboBox strategyComboBox = PanelFactory.createComboBoxForAttributeNode(LOCATOR_STRATEGY_LABEL, strategyOptions, xmlElement,
                                                                                   LOCATOR_STRATEGY_NODE_NAME, fileEditor);
    targetPanel.add(strategyComboBox);
    processLocatorStrategyAttribute(LOCATOR_STRATEGY_LABEL, XMLUtil.getNodeAttribute(xmlElement, LOCATOR_STRATEGY_NODE_NAME), xmlElement, getTag(), mainPanel, strategyComboBox);
  }

  private void removeLocatorFromPanel(JPanel optionalPanel, boolean toRemoveRequiredField) {
    String componentLabelText = getComponentLabelName(toRemoveRequiredField, TestlumComponentNamesBundle.message("locator.label"));
    Optional<LabeledTextField> locatorComponent = PanelFactory.findLabeledComponentByLabel(optionalPanel, LabeledTextField.class, componentLabelText, LabeledTextField::getLabelText);
    locatorComponent.ifPresent(locator -> {
      optionalPanel.remove(locator);
    });
  }

  private void removeLocatorStrategyFromPanel(JPanel optionalPanel) {
    Optional<LabeledComboBox> locatorStrategyComponent = PanelFactory.findLabeledComponentByLabel(optionalPanel, LabeledComboBox.class,
                                                                                                  LOCATOR_STRATEGY_LABEL, LabeledComboBox::getLabelText);
    locatorStrategyComponent.ifPresent(optionalPanel::remove);
  }

  private String getComponentLabelName(boolean toRemoveRequired, String componentLabelName) {
    return toRemoveRequired ? componentLabelName + ASTERISK : componentLabelName;
  }
}
