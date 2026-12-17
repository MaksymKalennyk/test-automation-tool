// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DynamicFieldContainer;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.List;

public class RedisQueryRenderer extends DefaultTagRenderer {

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    Tag<?> tag = getTag();
    Node commandNode = XMLUtil.getExistingNode(xmlTreeNode, TestlumNodeNamesBundle.message("node.command"));
    LabeledTextField textField = PanelFactory
      .createAutocompleteLabeledTextField(TestlumComponentNamesBundle.message("command.label"), commandNode, fileEditor);
    textField.markLabelAsRequired();
    UIFieldUtil.addFieldValidation(textField, commandNode.getNodeName(), tag);
    panel.add(textField);

    List<Node> argsNodes = XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.arg"), xmlTreeNode, false);
    if (argsNodes.isEmpty()) {
      argsNodes.add(xmlTreeNode.appendChild(xmlTreeNode.getOwnerDocument().createElement(TestlumNodeNamesBundle.message("node.arg"))));
    }
    DynamicFieldContainer<LabeledTextField> argsFields =
      new DynamicFieldContainer<>(xmlTreeNode, fileEditor, tag.getFieldAnnotations(), getMinimalRequiredNumberOfFields(tag));
    argsNodes.forEach(e -> {
      LabeledTextField argField = PanelFactory.createAutocompleteLabeledTextField(TestlumComponentNamesBundle.message("arg.label"), e, fileEditor);
      argField.markLabelAsRequired();
      UIFieldUtil.addFieldValidation(argField, e.getNodeName(), tag);
      argsFields.addField(e, argField);
    });
    panel.add(argsFields);
  }
}
