// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.SesTextContent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;

public class SesRenderer extends DefaultTagRenderer {

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    super.createSubTagFields(panel, xmlTreeNode);

    JPanel bodyPanel = PanelFactory.createRoundedPanel(TestlumComponentNamesBundle.message("html.label"));
    addSesBodyFields(bodyPanel, xmlTreeNode, fileEditor);
    panel.add(bodyPanel);
  }

  private void addSesBodyFields(JPanel panel, Element xmlTreeNode, XmlPreviewFileEditor fileEditor) {
    Node messageNode = XMLUtil.findNodeByName(TestlumAttributeNamesBundle.message("attribute.message"), xmlTreeNode, false);
    Node bodyNode = XMLUtil.findNodeByName(TestlumAttributeNamesBundle.message("attribute.body"), messageNode, false);

    panel.add(createSesFieldPanel(bodyNode, "html", TestlumComponentNamesBundle.message("html.label"), fileEditor));
    panel.add(createSesFieldPanel(bodyNode, "text", TestlumComponentNamesBundle.message("text.label"), fileEditor));
    panel.add(createSesFieldPanel(messageNode, "subject", TestlumComponentNamesBundle.message("subject.label"), fileEditor));
  }

  private JPanel createSesFieldPanel(Node parentNode, String nodeName, String label, XmlPreviewFileEditor fileEditor) {
    Node sesBodyNode = XMLUtil.findNodeByName(nodeName, parentNode, false);

    JPanel fieldPanel = BasicComponentFactory.transparent();
    fieldPanel.setLayout(new VerticalFlowLayout(14, 20));

    addSesBodyNodeField(label, nodeName, fileEditor, sesBodyNode, fieldPanel);

    JCheckBox charsetCheckBox = BasicComponentFactory.checkBox("Enable Charset");
    fieldPanel.add(charsetCheckBox);

    LabeledTextField charsetField = createCharsetField(sesBodyNode, charsetCheckBox, fileEditor);
    fieldPanel.add(charsetField);

    configureCharsetCheckBox(charsetCheckBox, charsetField, sesBodyNode, fieldPanel, fileEditor);
    return fieldPanel;
  }

  private void addSesBodyNodeField(String label, String nodeName, XmlPreviewFileEditor fileEditor, Node sesBodyNode, JPanel fieldPanel) {
    if(sesBodyNode != null) {
      if ("html".equals(nodeName)) {
        FileEditor editor = PanelFactory.createFileEditor(sesBodyNode, uiTreeNode, fileEditor, FileUtils.FileType.HTML.getFileType());
        JComponent editorComponent = editor.getComponent();
        fieldPanel.add(editorComponent);
      }
      else {
        LabeledTextField sesBodyNodeTextField = PanelFactory.createAutocompleteLabeledTextField(label, sesBodyNode, fileEditor, true);
        fieldPanel.add(sesBodyNodeTextField);
        try {
          UIFieldUtil.addFieldValidation(sesBodyNodeTextField, SesTextContent.class.getDeclaredField("value").getDeclaredAnnotations());
        }
        catch (NoSuchFieldException e) {
          e.printStackTrace();
        }
      }
      addResizedListener(fieldPanel);
    }
  }

  private LabeledTextField createCharsetField(Node node, JCheckBox charsetCheckBox, XmlPreviewFileEditor fileEditor) {
    String charsetValue = XMLUtil.getNodeAttributeValue(node, "charset");
    boolean hasCharset = !charsetValue.isEmpty();

    LabeledTextField charsetField = PanelFactory.createLabeledTextFieldWithAttribute("Charset", node, fileEditor);
    charsetField.setVisible(hasCharset);
    charsetCheckBox.setSelected(hasCharset);
    return charsetField;
  }

  private void configureCharsetCheckBox(JCheckBox checkBox, LabeledTextField charsetField, Node node, JPanel fieldPanel, XmlPreviewFileEditor fileEditor) {
    UIFieldUtil.addChangeListener(checkBox, node, selected -> {
      charsetField.setVisible(selected);
      if (selected) {
        XMLUtil.setAttribute(node, "charset", charsetField.getText());
      } else {
        XMLUtil.removeAttribute(node, "charset");
      }
      scheduleUIRefresh(fieldPanel);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }
}