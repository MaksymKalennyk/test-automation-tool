// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.LocatorStrategy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.ArrayUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.Arrays;
import java.util.List;

public class SwitchToFrameRenderer extends DefaultTagRenderer {

  private static final String LOCATOR_STRATEGY_LABEL = TestlumComponentNamesBundle.message("locator.strategy.label");

  private static final String LOCATOR_STRATEGY_NODE_NAME = TestlumNodeNamesBundle.message("node.locatorStrategy");

  private static final String LOCATOR_NAME_NAME = TestlumNodeNamesBundle.message("node.locator");

  private static final String LOCATOR_LABEL = TestlumComponentNamesBundle.message("locator.label");

  private static final String INDEX_LABEL = TestlumComponentNamesBundle.message("index.label");

  private static final String INDEX_NODE_NAME = TestlumNodeNamesBundle.message("node.index");

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    // No sub-tags for switchToFrame
  }

  @Override
  protected void createAttributeFields(JPanel panel, Element xmlTreeNode) {
    super.createAttributeFields(panel, xmlTreeNode);
    super.addAllOptionalAttributeFieldsToDropDownSection(panel);
    JPanel optionalPanel = PanelFactory.getOptionalPanelComponent(panel);
    removeFieldsFromOptionalPanel(optionalPanel);

    List<String> switchOptions = List.of(INDEX_LABEL, LOCATOR_LABEL);
    LabeledComboBox switchComboBox = new LabeledComboBox(TestlumComponentNamesBundle.message("combobox.label"));
    switchComboBox.setModel(new DefaultComboBoxModel<>(ArrayUtil.toStringArray(switchOptions)));

    panel.add(switchComboBox, 1);
    configureSelectedItem(switchComboBox, xmlTreeNode);
    JPanel dynamicFieldsPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));

    configureComboBoxContent(switchComboBox.getSelectedItem().toString(), dynamicFieldsPanel, optionalPanel, xmlTreeNode, fileEditor);
    UIFieldUtil.addChangeListener(switchComboBox, xmlTreeNode, selected -> configureSwitchBoxListener(
      xmlTreeNode, fileEditor, selected, dynamicFieldsPanel, optionalPanel, switchComboBox), fileEditor.getAttributesPanel().getListenersHolder());
    panel.add(dynamicFieldsPanel, 2);
  }

  private void configureSwitchBoxListener(Element xmlTreeNode,
                                          XmlPreviewFileEditor fileEditor,
                                          String currentSelection,
                                          JPanel dynamicFieldsPanel,
                                          JPanel optionalPanel,
                                          LabeledComboBox switchComboBox) {
    dynamicFieldsPanel.removeAll();
    PanelFactory.findLabeledComponentByLabel(optionalPanel, LabeledComboBox.class, LOCATOR_STRATEGY_LABEL, LabeledComboBox::getLabelText) .ifPresent(optionalPanel::remove);

    if (isIndexOptionSelected(currentSelection)) {
      XMLUtil.removeAttribute(xmlTreeNode, LOCATOR_NAME_NAME);
      XMLUtil.removeAttribute(xmlTreeNode, LOCATOR_STRATEGY_NODE_NAME);
      XMLUtil.setAttribute(xmlTreeNode, INDEX_NODE_NAME, "");
    }
    else {
      XMLUtil.removeAttribute(xmlTreeNode, INDEX_NODE_NAME);
      XMLUtil.setAttribute(xmlTreeNode, LOCATOR_NAME_NAME, "");
      XMLUtil.setAttribute(xmlTreeNode, LOCATOR_STRATEGY_NODE_NAME, "locatorId");
    }
    configureComboBoxContent((String)switchComboBox.getSelectedItem(), dynamicFieldsPanel, optionalPanel, xmlTreeNode, fileEditor);
    scheduleUIRefresh(dynamicFieldsPanel);
  }

  private static boolean isIndexOptionSelected(String currentSelection) {
    return INDEX_LABEL.equals(currentSelection);
  }

  private void configureComboBoxContent(String currentSelection,
                                        JPanel targetPanel,
                                        JPanel optionalPanel,
                                        Element xmlElement,
                                        XmlPreviewFileEditor editor) {
    if (isIndexOptionSelected(currentSelection)) {
      LabeledTextField indexField = PanelFactory.createAutocompleteLabeledTextFieldWithAttribute(INDEX_LABEL
        , xmlElement, TestlumNodeNamesBundle.message("node.index"), editor, true);
      UIFieldUtil.addFieldValidation(indexField, INDEX_NODE_NAME, getTag());
      targetPanel.add(indexField);
    }
    else {
      SuggestionProvider provider = AggregatedSuggestionProvider
        .createProvidersAggregation(editor.getProject(), SuggestionProviderHolder.getProviderKey(SuggestionProvider.Keys.LOCATOR),
                                    AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER)
        .initProviders(editor);
      createAndAddLocatorFieldToPanel(targetPanel, xmlElement, provider, getTag(), editor);
      createAndAddLocatorStrategyComboBoxToPanel(targetPanel, optionalPanel, xmlElement, editor);
    }
  }

  private void createAndAddLocatorStrategyComboBoxToPanel(JPanel mainPanel, JPanel optionalPanel, Element xmlElement, XmlPreviewFileEditor editor) {
    List<String> strategyOptions = Arrays.stream(LocatorStrategy.values())
      .map(LocatorStrategy::value)
      .toList();
    LabeledComboBox strategyComboBox = PanelFactory.createComboBoxForAttributeNode(LOCATOR_STRATEGY_LABEL, strategyOptions, xmlElement,
                                                                                   LOCATOR_STRATEGY_NODE_NAME, editor);
    optionalPanel.add(strategyComboBox);
    processLocatorStrategyAttribute(LOCATOR_STRATEGY_LABEL, XMLUtil.getNodeAttribute(xmlElement, LOCATOR_STRATEGY_NODE_NAME),
                                    xmlElement, getTag(), mainPanel, strategyComboBox);
  }

  private void createAndAddLocatorFieldToPanel(JPanel targetPanel,
                                               Element xmlElement,
                                               SuggestionProvider locatorProvider,
                                               Tag<?> tag,
                                               XmlPreviewFileEditor editor) {
    AutocompleteLabeledTextField locatorField = new AutocompleteLabeledTextField(LOCATOR_LABEL, locatorProvider);
    locatorField.setName(LOCATOR_LABEL);
    locatorField.markLabelAsRequired();
    locatorField.setText(XMLUtil.getNodeAttributeValue(xmlElement, LOCATOR_NAME_NAME));
    UIFieldUtil.addFieldValidation(locatorField, LOCATOR_NAME_NAME, tag);
    UIFieldUtil.addChangeListener(locatorField, xmlElement, newValue ->
      XMLUtil.setAttribute(xmlElement, LOCATOR_NAME_NAME, newValue), editor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addInjectedValuesValidation(locatorProvider, locatorField);
    targetPanel.add(locatorField);
  }

  private void configureSelectedItem(LabeledComboBox comboBox, Node node) {
    boolean isIndexSelected = XMLUtil.getNodeAttribute(node, INDEX_NODE_NAME) != null;
    if (isIndexSelected) {
      comboBox.setSelectedItem(INDEX_LABEL);
    }
    else {
      comboBox.setSelectedItem(LOCATOR_LABEL);
    }
  }

  private void removeFieldsFromOptionalPanel(JPanel panel) {
    if (panel == null) {
      return;
    }
    PanelFactory.findLabeledComponentByLabel(panel, LabeledTextField.class, INDEX_LABEL,
                                             LabeledTextField::getLabelText).ifPresent(panel::remove);
    PanelFactory.findLabeledComponentByLabel(panel, LabeledTextField.class, LOCATOR_LABEL,
                                             LabeledTextField::getLabelText).ifPresent(panel::remove);
    PanelFactory.findLabeledComponentByLabel(panel, LabeledComboBox.class, LOCATOR_STRATEGY_LABEL,
                                             LabeledComboBox::getLabelText).ifPresent(panel::remove);
  }
}
