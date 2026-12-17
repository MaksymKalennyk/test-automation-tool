// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.ui.components.JBScrollPane;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;

public class SwipeBaseRenderer extends DefaultTagRenderer {

  private static final String DEFAULT_PERCENT_VALUE = "70";

  private static final String DEFAULT_DIRECTION_VALUE = "right";

  @Override
  public Component createAttributesComponent(DefaultMutableTreeNode uiTreeNode) {
    this.uiTreeNode = uiTreeNode;
    JPanel mainPanel = createComponentView();
    Element xmlTreeNode = fileEditor.getXmlNodeByUiNode(uiTreeNode);
    super.createAttributeFields(mainPanel, xmlTreeNode);
    super.addAllOptionalAttributeFieldsToDropDownSection(mainPanel);
    setupDefaultDirection(xmlTreeNode);
    setupDefaultPercentage(xmlTreeNode);
    super.createSubTagFields(mainPanel, xmlTreeNode);
    return new JBScrollPane(mainPanel);
  }

  private JPanel createComponentView() {
    JPanel mainPanel = BasicComponentFactory.transparent();
    mainPanel.setLayout(UIConstant.Layout.VERTICAL_LAYOUT);
    return mainPanel;
  }

  private void setupDefaultPercentage(Node xmlTreeNode) {
    if (XMLUtil.getNodeAttributeValue(xmlTreeNode, TestlumAttributeNamesBundle.message("percent.attribute")).isEmpty()) {
      XMLUtil.setAttribute(xmlTreeNode, TestlumAttributeNamesBundle.message("percent.attribute"), DEFAULT_PERCENT_VALUE);
    }
  }

  private void setupDefaultDirection(Node xmlTreeNode) {
    if (XMLUtil.getNodeAttributeValue(xmlTreeNode, TestlumAttributeNamesBundle.message("direction.attribute")).isBlank()) {
      XMLUtil.setAttribute(xmlTreeNode, TestlumAttributeNamesBundle.message("direction.attribute"), DEFAULT_DIRECTION_VALUE);
    }
  }
}
