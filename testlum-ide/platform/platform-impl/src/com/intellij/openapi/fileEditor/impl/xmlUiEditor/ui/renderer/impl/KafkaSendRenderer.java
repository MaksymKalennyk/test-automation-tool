// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DropdownSection;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class KafkaSendRenderer extends RabbitSendRenderer {

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    super.createSubTagFields(panel, xmlTreeNode);

    JPanel targetPanel = (JPanel) Arrays.stream(panel.getComponents())
      .filter(JPanel.class::isInstance)
      .findFirst()
      .orElseThrow(IllegalStateException::new);
    addKafkaKeyDropdown(targetPanel, xmlTreeNode, fileEditor);
  }

  private static void addKafkaKeyDropdown(JPanel panel, Element xmlTreeNode, XmlPreviewFileEditor fileEditor) {
    JPanel kafkaKeyPanel = BasicComponentFactory.transparent(new BorderLayout());
    DropdownSection kafkaKeyDropdown = new DropdownSection("Kafka Key", kafkaKeyPanel);
    panel.add(kafkaKeyDropdown);

    updateKafkaKeyPanel(kafkaKeyPanel, xmlTreeNode, fileEditor);
  }

  private static void updateKafkaKeyPanel(JPanel kafkaKeyPanel, Element xmlTreeNode, XmlPreviewFileEditor fileEditor) {
    kafkaKeyPanel.removeAll();

    Node keyNode = XMLUtil.findNodeByName("key", xmlTreeNode, false);
    if (keyNode == null) {
      keyNode = XMLUtil.getExistingNode(xmlTreeNode, "key");
    }
    LabeledTextField textField = PanelFactory.createAutocompleteLabeledTextField("Key", keyNode, fileEditor);
    kafkaKeyPanel.add(textField, BorderLayout.CENTER);
  }
}
