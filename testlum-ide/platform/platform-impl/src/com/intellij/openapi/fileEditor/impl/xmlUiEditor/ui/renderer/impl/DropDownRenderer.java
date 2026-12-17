// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.SelectOrDeselectBy;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.TypeForAllValues;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.TypeForOneValue;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.List;

public class DropDownRenderer extends DefaultTagRenderer {
  private static final String ONE_VALUE_TAG_NAME = "oneValue";

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    List<String> dropDownOptions = TagUtils.getSortedSubTags(getTag());
    LabeledComboBox mainComboBox = PanelFactory.createComboBox(TestlumComponentNamesBundle.message("combobox.label"),
                                                               dropDownOptions, xmlTreeNode);
    panel.add(mainComboBox);

    JPanel dynamicPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));
    panel.add(dynamicPanel);

    configureComboBoxPanel(xmlTreeNode, (String)mainComboBox.getSelectedItem(), dynamicPanel, fileEditor);

    UIFieldUtil.addChangeListener(mainComboBox, xmlTreeNode, e -> {
      XMLUtil.removeAllChildren(xmlTreeNode);
      String selectedValue = (String)mainComboBox.getSelectedItem();
      configureComboBoxPanel(xmlTreeNode, selectedValue, dynamicPanel, fileEditor);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  private void configureComboBoxPanel(Node node, String selectedValue, JPanel panel, XmlPreviewFileEditor fileEditor) {
    panel.removeAll();
    if (TestlumNodeNamesBundle.message("node.allValues").equals(selectedValue)) {
      createAllValuesPanel(node, panel, fileEditor);
    }
    else {
      createOneValuePanel(node, panel, fileEditor);
    }
    scheduleUIRefresh(panel);
  }

  private void createAllValuesPanel(Node parentNode, JPanel panel, XmlPreviewFileEditor fileEditor) {
    Node allValuesNode = XMLUtil.getExistingNode(parentNode, TestlumNodeNamesBundle.message("node.allValues"));
    List<String> valueOptions = ContainerUtil.map(TypeForAllValues.values(), TypeForAllValues::value);

    LabeledComboBox comboBox = PanelFactory.createComboBoxForAttributeNode(TestlumComponentNamesBundle.message("combobox.label"),
                                                                           valueOptions, allValuesNode,
                                                                           TestlumNodeNamesBundle.message("node.type"),
                                                                           fileEditor);
    panel.add(comboBox);
  }

  private static void createOneValuePanel(Node parentNode, JPanel panel, XmlPreviewFileEditor fileEditor) {
    Node oneValueNode = XMLUtil.getExistingNode(parentNode, TestlumNodeNamesBundle. message("node.oneValue"));

    List<String> byOptions = ContainerUtil.map(SelectOrDeselectBy.values(), SelectOrDeselectBy::value);
    LabeledComboBox byComboBox = PanelFactory.createComboBoxForAttributeNode(TestlumComponentNamesBundle.message("by.label"),
                                                                             byOptions, oneValueNode,
                                                                             TestlumNodeNamesBundle.message("node.by"), fileEditor);
    byComboBox.markLabelAsRequired();
    panel.add(byComboBox);

    List<String> typeOptions = ContainerUtil.map(TypeForOneValue.values(), TypeForOneValue::value);
    LabeledComboBox typeComboBox = PanelFactory.createComboBoxForAttributeNode(TestlumComponentNamesBundle.message("type.label"),
                                                                               typeOptions, oneValueNode,
                                                                               TestlumNodeNamesBundle.message("node.type"), fileEditor);
    typeComboBox.markLabelAsRequired();
    panel.add(typeComboBox);

    LabeledTextField valueField = PanelFactory
      .createAutocompleteLabeledTextFieldWithAttribute(TestlumComponentNamesBundle.message("value.label"),
                                                       oneValueNode,
                                                       TestlumAttributeNamesBundle.message("attribute.value"),
                                                       fileEditor, true);
    valueField.markLabelAsRequired();
    UIFieldUtil.addFieldValidation(valueField, TestlumAttributeNamesBundle.message("attribute.value"),
                                   TagHolder.getTags().get(ONE_VALUE_TAG_NAME));
    panel.add(valueField);
  }
}