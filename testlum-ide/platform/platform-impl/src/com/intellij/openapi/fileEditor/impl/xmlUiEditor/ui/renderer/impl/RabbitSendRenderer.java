// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DropdownSection;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.HeaderTableComponent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.VariableAutocompleteTableConfigurer;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.ui.table.JBTable;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

public class RabbitSendRenderer extends MessagingRenderer {

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    super.createSubTagFields(panel, xmlTreeNode);
    JPanel targetPanel = (JPanel)Arrays.stream(panel.getComponents())
        .filter(JPanel.class::isInstance)
        .findFirst()
        .orElseThrow(IllegalStateException::new);
    addRabbitHeadersParam(targetPanel, xmlTreeNode, fileEditor);
  }

  private static void addRabbitHeadersParam(JPanel panel, Element xmlTreeNode, XmlPreviewFileEditor fileEditor) {
    JPanel headersTablePanel = BasicComponentFactory.transparent(new BorderLayout());
    DropdownSection dropdownSection = new DropdownSection("Headers Section", headersTablePanel);
    panel.add(dropdownSection);

    updateRabbitHeadersTable(headersTablePanel, xmlTreeNode, fileEditor);
  }

  private static void updateRabbitHeadersTable(JPanel headersTablePanel, Element xmlTreeNode, XmlPreviewFileEditor fileEditor) {
    headersTablePanel.removeAll();

    Node headersNode = XMLUtil.findNodeByName("headers", xmlTreeNode, false);
    List<Node> headerNodes = headersNode != null ? XMLUtil.findNodesByName("header", headersNode, false) : List.of();

    JBTable headersTable = new HeaderTableComponent(headerNodes, xmlTreeNode, fileEditor, true, new String[]{
      TestlumAttributeNamesBundle.message("attribute.name"), TestlumAttributeNamesBundle.message("attribute.value")});
    VariableAutocompleteTableConfigurer.applyAutocompleteEditor(
      fileEditor,
      rowIndex -> {
        if (rowIndex < headerNodes.size()) {
          return headerNodes.get(rowIndex);
        }
        return headersNode != null ? headersNode : xmlTreeNode;
      },
      headersTable,
      List.of(TestlumAttributeNamesBundle.message("attribute.name"),TestlumAttributeNamesBundle.message("attribute.value"))
    );
    headersTablePanel.add(new JScrollPane(headersTable), BorderLayout.CENTER);
  }
}
