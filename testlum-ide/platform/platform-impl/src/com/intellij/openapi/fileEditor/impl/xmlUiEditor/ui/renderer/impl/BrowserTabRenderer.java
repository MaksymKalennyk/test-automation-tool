// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.util.text.Strings;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.List;
import java.util.Locale;

public class BrowserTabRenderer extends DefaultTagRenderer {

  private static final String URL_LABEL = "Url";

  private static final String INDEX_LABEL = "Index";

  private final JPanel inputPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(20));

  private LabeledComboBox tabOptionsBox;

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    List<String> subTagNames = TagUtils.getSortedSubTags(getTag());
    tabOptionsBox = PanelFactory.createComboBox("Choose option", subTagNames, xmlTreeNode);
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
    XMLUtil.removeAllChildren(xmlTreeNode);
    Node currentNode = XMLUtil.getExistingNode(xmlTreeNode, selectedValue);
    xmlTreeNode.appendChild(currentNode);
    updateAttributeField(selectedValue, xmlTreeNode, fileEditor);
    ScenarioXmlValidator.getInstance().validate(xmlTreeNode.getOwnerDocument());
  }

  private void updateAttributeField(String selectedTag, Node xmlTreeNode, XmlPreviewFileEditor fileEditor) {
    inputPanel.removeAll();
    inputPanel.setLayout(new VerticalFlowLayout(0,20));
    Node element = XMLUtil.getExistingNode(xmlTreeNode, selectedTag);
    addAndPopulateLabeledTextField(inputPanel, element, element.getNodeName().equals("open") ? URL_LABEL : INDEX_LABEL, fileEditor);
    inputPanel.revalidate();
    inputPanel.repaint();
  }

  private void addAndPopulateLabeledTextField(JPanel panel, Node element, String attributeName, XmlPreviewFileEditor fileEditor){
    LabeledTextField tabValueTextField;
    if (attributeName.equals(URL_LABEL)) {
      tabValueTextField = PanelFactory.createLabeledTextFieldWithAttribute(attributeName, element, fileEditor);
      tabValueTextField.markLabelAsRequired();
    } else {
      tabValueTextField = new LabeledTextField(attributeName);
      String attributeNameLowerCase = attributeName.toLowerCase(Locale.getDefault());
      tabValueTextField.setText(XMLUtil.getNodeAttributeValue(element, attributeNameLowerCase));
      UIFieldUtil.addChangeListener(tabValueTextField, element, injectedValue -> {
        ((Element)element).setAttribute(attributeNameLowerCase, injectedValue);
        if (Strings.isEmptyOrSpaces(injectedValue)){
          XMLUtil.removeAttribute(element, attributeNameLowerCase);
        }
      }, fileEditor.getAttributesPanel().getListenersHolder());
    }
    getTag().getSubTagClasses().stream()
      .filter(subTag -> subTag.getXmlTagName().equalsIgnoreCase(element.getNodeName()))
      .findFirst()
      .map(subTag -> TagHolder.getTags().get(StringUtil.decapitalize(subTag.getName())))
      .ifPresent((subTag) -> UIFieldUtil.addValidationForAttribute(subTag, attributeName, tabValueTextField));
    panel.add(tabValueTextField);
  }
}
