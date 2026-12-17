// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.ExpectedOrBodyFileProcessor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.WebsocketReceive;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.WebsocketSend;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.List;
import java.util.Optional;

public class MessagingRenderer extends DefaultTagRenderer {

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    JPanel messageRenderPanel = PanelFactory.createRoundedPanel(TestlumComponentNamesBundle.message("body.label"));
    panel.add(messageRenderPanel);

    List<String> subTags = List.of(TestlumAttributeNamesBundle.message("attribute.file"), getSecondParam(getTag().getClazz()));
    LabeledComboBox optionsComboBox = PanelFactory.createComboBox(TestlumComponentNamesBundle.message("combobox.body.type.label"), subTags, xmlTreeNode);
    messageRenderPanel.add(optionsComboBox);
    JPanel editorPanel = BasicComponentFactory.transparent(UIConstant.Layout.VERTICAL_LAYOUT);
    messageRenderPanel.add(editorPanel);
    UIFieldUtil.addChangeListener(optionsComboBox, xmlTreeNode, e -> {
      configureOptionComboBox(xmlTreeNode, fileEditor, optionsComboBox, editorPanel);
    }, fileEditor.getAttributesPanel().getListenersHolder());
    switchEditor(editorPanel, xmlTreeNode, fileEditor, optionsComboBox.getSelectedItem().toString());
  }

  private static String getSecondParam(Class<?> clazz) {
    return clazz.equals(WebsocketSend.class) || clazz.equals(WebsocketReceive.class) ? TestlumAttributeNamesBundle.message("attribute.message")
                                                                                     :  TestlumAttributeNamesBundle.message("attribute.value");
  }

  private void configureOptionComboBox(Element xmlTreeNode,
                                       XmlPreviewFileEditor fileEditor,
                                       LabeledComboBox optionsComboBox,
                                       JPanel editorPanel) {
    String selectedOption = optionsComboBox.getSelectedItem().toString();
    Optional<Node> optionalFirstChild = XMLUtil.getFirstChildElement(xmlTreeNode);
    if (optionalFirstChild.isEmpty()) {
      switchEditor(editorPanel, xmlTreeNode, fileEditor, selectedOption);
      return;
    }
    String previousOption = optionalFirstChild.get().getNodeName();
    boolean isConfirmed = true;

    if (TestlumAttributeNamesBundle.message("attribute.file").equals(selectedOption)
        && (TestlumAttributeNamesBundle.message("attribute.value").equals(previousOption)
        || TestlumAttributeNamesBundle.message("attribute.message").equals(previousOption))) {

      isConfirmed = PanelFactory
        .showConfirmationDialog(fileEditor.getProject(), TestlumComponentNamesBundle.message("confirm.switch.label"), TestlumComponentNamesBundle.message("switch.to.file.warning"));
    }
    if (isConfirmed) {
      Node previous = XMLUtil.findNodeByName(previousOption, xmlTreeNode, true);
      if (previous != null) {
        XMLUtil.removeNodeFromParent(previous);
      }
      editorPanel.removeAll();
      switchEditor(editorPanel, xmlTreeNode, fileEditor, selectedOption);
    }
    else {
      optionsComboBox.setSelectedItem(previousOption);
    }
  }

  private void switchEditor(JPanel editorPanel, Element xmlTreeNode, XmlPreviewFileEditor fileEditor, String selectedOption) {
    Node targetNode = XMLUtil.findNodeByName(selectedOption, xmlTreeNode, false);
    if (targetNode == null) {
      final Node newTargetNode = xmlTreeNode.getOwnerDocument().createElement(selectedOption);
      XMLUtil.getFirstChildElement(xmlTreeNode)
        .ifPresentOrElse(firstChild -> xmlTreeNode.insertBefore(newTargetNode, firstChild), () -> xmlTreeNode.appendChild(newTargetNode));
      targetNode = newTargetNode;
    }
    if (TestlumAttributeNamesBundle.message("attribute.file").equals(selectedOption)) {
      LabeledTextField fileField = PanelFactory.createLabeledTextField(TestlumComponentNamesBundle.message("file.label"), targetNode, fileEditor);
      fileField.setFocusable(false);
      fileField.setEditable(false);
      editorPanel.add(fileField);
      ExpectedOrBodyFileProcessor.processEnablingFiles(xmlTreeNode, fileEditor, fileField);
    }
    else {
      FileEditor valueEditor = PanelFactory.createFileEditor(targetNode, uiTreeNode, fileEditor, FileUtils.FileType.JSON.getFileType());
      editorPanel.add(valueEditor.getComponent());
    }
    scheduleUIRefresh(editorPanel);
    addResizedListener(editorPanel);
  }
}