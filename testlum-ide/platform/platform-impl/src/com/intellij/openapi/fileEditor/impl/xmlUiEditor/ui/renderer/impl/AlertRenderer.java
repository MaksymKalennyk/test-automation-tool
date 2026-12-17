// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Attribute;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.util.text.Strings;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.ui.components.JBScrollPane;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.List;
import java.util.Optional;

public class AlertRenderer extends DefaultTagRenderer {

  private static final String ALERT_TYPE = TestlumAttributeNamesBundle.message("attribute.alert");
  private static final String PROMPT_TYPE = TestlumAttributeNamesBundle.message("attribute.prompt");
  private static final String TEXT_ATTRIBUTE = TestlumAttributeNamesBundle.message("attribute.text");
  public static final String TYPE_ATTRIBUTE = TestlumAttributeNamesBundle.message("attribute.type");

  private final JPanel inputPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(20));

  private LabeledComboBox tabOptionsBox;

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    List<String> typeList = List.of(ALERT_TYPE, PROMPT_TYPE);
    tabOptionsBox = PanelFactory.createComboBoxForAttributeNode("Choose option", typeList, xmlTreeNode, TYPE_ATTRIBUTE, fileEditor);
    panel.add(tabOptionsBox);
    panel.add(inputPanel);
    String selectedValue = ((String)tabOptionsBox.getSelectedItem());
    updateAttributeField(selectedValue, xmlTreeNode, fileEditor);
    tabOptionsBox.addActionListener(listener -> {
      processTabTypesBox(xmlTreeNode, fileEditor);
      scheduleUIRefresh(panel);
    });
  }

  private void processTabTypesBox(Element xmlTreeNode, XmlPreviewFileEditor fileEditor) {
    String selectedValue = ((String)tabOptionsBox.getSelectedItem());
    updateAttributeField(selectedValue, xmlTreeNode, fileEditor);
    ScenarioXmlValidator.getInstance().validate(xmlTreeNode.getOwnerDocument());
  }

  private void updateAttributeField(String selectedTag, Node xmlTreeNode, XmlPreviewFileEditor fileEditor) {
    inputPanel.removeAll();
    inputPanel.setLayout(new VerticalFlowLayout(0,20));
    addAndPopulateLabeledTextField(inputPanel, (Element)xmlTreeNode, selectedTag, fileEditor);
    inputPanel.revalidate();
    inputPanel.repaint();
  }

  private void addAndPopulateLabeledTextField(JPanel panel, Element element, String attributeName, XmlPreviewFileEditor fileEditor){
    if (attributeName.equals(PROMPT_TYPE)) {
      addPromptTextField(element, fileEditor);
    } else {
      XMLUtil.removeAttribute(element, TEXT_ATTRIBUTE);
    }
    SwingUtilities.invokeLater(() -> {
      ensurePanelUpdateOnEdt(panel);
      updateParentScrollPane(panel);
    });
  }

  private void addPromptTextField(Element element, XmlPreviewFileEditor fileEditor) {
    LabeledTextField tabValueTextField = new LabeledTextField(StringUtil.capitalize(TEXT_ATTRIBUTE));
    tabValueTextField.setText(XMLUtil.getNodeAttributeValue(element, TEXT_ATTRIBUTE));
    setPromptTextFieldChangeListener(element, tabValueTextField, fileEditor);
    inputPanel.add(tabValueTextField);
  }

  private void setPromptTextFieldChangeListener(Element element, LabeledTextField tabValueTextField, XmlPreviewFileEditor fileEditor) {
    UIFieldUtil.addChangeListener(tabValueTextField, element, injectedValue -> {
      element.setAttribute(TEXT_ATTRIBUTE, injectedValue);
      if (Strings.isEmptyOrSpaces(injectedValue)){
        XMLUtil.removeAttribute(element, TEXT_ATTRIBUTE);
      }
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  private void updateParentScrollPane(JPanel panel) {
    Optional.ofNullable(SwingUtilities.getAncestorOfClass(JBScrollPane.class, panel))
      .ifPresent(scrollPane -> {
        scrollPane.validate();
        scrollPane.repaint();
      });
  }

  @Override
  protected boolean shouldAttributeBeAdded(Attribute<?> attr) {
    String attrName = attr.getName();
    return !attrName.equals(TYPE_ATTRIBUTE) && !attrName.equals(TEXT_ATTRIBUTE);
  }
}
