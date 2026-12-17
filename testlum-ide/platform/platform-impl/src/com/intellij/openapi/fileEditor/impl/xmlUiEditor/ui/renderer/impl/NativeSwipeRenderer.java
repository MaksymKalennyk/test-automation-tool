// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.ui.components.JBScrollPane;
import org.w3c.dom.Element;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.util.*;

public class NativeSwipeRenderer extends DefaultTagRenderer {

  @Override
  public Component createAttributesComponent(DefaultMutableTreeNode uiTreeNode) {
    this.uiTreeNode = uiTreeNode;
    JPanel mainPanel = createComponentView();
    Element xmlTreeNode = fileEditor.getXmlNodeByUiNode(uiTreeNode);
    super.createAttributeFields(mainPanel, xmlTreeNode);
    super.createSubTagFields(mainPanel, xmlTreeNode);
    super.addAllOptionalAttributeFieldsToDropDownSection(mainPanel);
    removePageAndElementComponentsFromParent(mainPanel);
    return new JBScrollPane(mainPanel);
  }

  private static void removePageAndElementComponentsFromParent(JPanel panel) {
    Optional<LabeledTextField> pageComponent =
      PanelFactory.findLabeledComponentByLabel(panel, LabeledTextField.class, TestlumComponentNamesBundle.message("page.type.input.label"), LabeledTextField::getLabelText);
    pageComponent.ifPresent(panel::remove);
    Optional<LabeledTextField> elementComponent =
      PanelFactory.findLabeledComponentByLabel(panel, LabeledTextField.class, TestlumComponentNamesBundle.message("element.type.input.label"), LabeledTextField::getLabelText);
    elementComponent.ifPresent(panel::remove);
  }

  private JPanel createComponentView() {
    JPanel mainPanel = BasicComponentFactory.transparent();
    mainPanel.setLayout(UIConstant.Layout.VERTICAL_LAYOUT);
    return mainPanel;
  }
}
