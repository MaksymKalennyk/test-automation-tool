// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.JPanel;
import java.util.List;

public class DragAndDropRenderer extends DefaultTagRenderer {

  private LabeledComboBox locatorComboBox;

  private static final String FROM_LOCATOR_LABEL = TestlumComponentNamesBundle.message("from.locator.label");

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    List<String> dragAndDropSubClasses = TagUtils.getSortedSubTags(getTag());
    LabeledComboBox comboBox = PanelFactory
      .createComboBox(TestlumComponentNamesBundle.message("combobox.label"), dragAndDropSubClasses, xmlTreeNode);
    panel.add(comboBox);
    JPanel comboBoxSelectedOptionPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));
    panel.add(comboBoxSelectedOptionPanel);
    configureSelectedOptionPanel(comboBoxSelectedOptionPanel, comboBox.getSelectedItem().toString(), xmlTreeNode, fileEditor);
    UIFieldUtil.addChangeListener(comboBox, xmlTreeNode, e -> {
      XMLUtil.removeAllChildren(xmlTreeNode);
      configureSelectedOptionPanel(comboBoxSelectedOptionPanel, e, xmlTreeNode, fileEditor);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  private void configureSelectedOptionPanel(JPanel panel, String selectedValue, Node node, XmlPreviewFileEditor fileEditor) {
    panel.removeAll();
    LabeledTextField field;
    if (TestlumNodeNamesBundle.message("node.file.name").equals(selectedValue)) {
      Node fileNode = XMLUtil.getExistingNode(node, TestlumNodeNamesBundle.message("node.file.name"));
      field = PanelFactory.createAutocompleteLabeledTextField(TestlumComponentNamesBundle.message("file.label"), fileNode, fileEditor);
    }
    else {
      Node fromLocatorNode = XMLUtil.getExistingNode(node, TestlumNodeNamesBundle.message("node.from.locator"));
      SuggestionProvider provider = AggregatedSuggestionProvider
        .createProvidersAggregation(fileEditor.getProject(), SuggestionProviderHolder.getProviderKey(SuggestionProvider.Keys.LOCATOR),
                                    AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER)
        .initProviders(fileEditor);
      field = new AutocompleteLabeledTextField(FROM_LOCATOR_LABEL, provider);
      field.setName(FROM_LOCATOR_LABEL);
      field.setText(fromLocatorNode.getTextContent());
      UIFieldUtil.addChangeListener(field, fromLocatorNode, e -> {
        fromLocatorNode.setTextContent(e);
      }, fileEditor.getAttributesPanel().getListenersHolder());
      UIFieldUtil.addInjectedValuesValidation(provider, field);
    }
    field.markLabelAsRequired();
    UIFieldUtil.addValidationForSubClass(getTag(), selectedValue, field);
    panel.add(field);
    processLocatorStrategyForFromLocator(node, panel, fileEditor);
    scheduleUIRefresh(panel);
  }

  @Override
  protected void processLocatorStrategyAttribute(String fieldName,
                                                 Node nodeValue,
                                                 Node node,
                                                 Tag<?> tag,
                                                 JPanel panel,
                                                 LabeledComboBox comboBox) {
    if(UIFieldUtil.strategyMap.containsKey(fieldName)) {
      this.locatorComboBox = comboBox;
    }
    super.processLocatorStrategyAttribute(fieldName, nodeValue, node, tag, panel, comboBox);
  }

  protected void processLocatorStrategyForFromLocator(Node parentNode, JPanel panel, XmlPreviewFileEditor fileEditor) {
    UIFieldUtil.LocatorInfo locatorInfo = new
              UIFieldUtil.LocatorInfo(FROM_LOCATOR_LABEL, TestlumAttributeNamesBundle.message("toLocator.attribute"));
    Node fromLocatorStrategyNode = XMLUtil.getNodeAttribute(parentNode, TestlumAttributeNamesBundle.message("toLocatorStrategy.attribute"));
    if (fromLocatorStrategyNode != null) {
      super.processLocatorFieldForStrategy(locatorInfo, getTag(), fromLocatorStrategyNode.getNodeValue(), panel);
    }
    if(locatorComboBox != null) {
      UIFieldUtil.addChangeListener(locatorComboBox, fromLocatorStrategyNode, selectedItem -> {
        super.processLocatorFieldForStrategy(locatorInfo, getTag(), selectedItem, panel);
      }, fileEditor.getAttributesPanel().getListenersHolder());
    }
  }
}
