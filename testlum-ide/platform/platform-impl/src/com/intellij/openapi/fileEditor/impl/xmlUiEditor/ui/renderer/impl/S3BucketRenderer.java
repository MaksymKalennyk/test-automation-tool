// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.List;

public class S3BucketRenderer extends DefaultTagRenderer {

  private LabeledTextField valueField;

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    List<String> s3BucketSubTags = TagUtils.getSortedSubTags(getTag());
    LabeledComboBox s3BucketOptionsComboBox = PanelFactory.createComboBox("Choose option", s3BucketSubTags, xmlTreeNode);
    panel.add(s3BucketOptionsComboBox);

    createAndAddS3BucketTextFieldToPanel(panel, xmlTreeNode, s3BucketOptionsComboBox.getSelectedItem().toString(), fileEditor);

    configureS3BucketOptionsComboBox(panel, xmlTreeNode, s3BucketOptionsComboBox, fileEditor);
  }

  private void configureS3BucketOptionsComboBox(JPanel panel, Element xmlTreeNode, LabeledComboBox s3BucketOptionsComboBox, XmlPreviewFileEditor fileEditor) {
    UIFieldUtil.addChangeListener(s3BucketOptionsComboBox, xmlTreeNode, selectedAction -> {
      XMLUtil.removeAllChildren(xmlTreeNode);
      createAndAddS3BucketTextFieldToPanel(panel, xmlTreeNode, selectedAction, fileEditor);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  private void createAndAddS3BucketTextFieldToPanel(JPanel panel, Element xmlTreeNode, String selectedAction, XmlPreviewFileEditor fileEditor) {
    if (valueField != null) {
      panel.remove(valueField);
    }
    Node actionNode = XMLUtil.getExistingNode(xmlTreeNode, selectedAction);
    valueField = PanelFactory.createAutocompleteLabeledTextField("Value", actionNode, fileEditor);
    valueField.markLabelAsRequired();
    UIFieldUtil.addValidationForSubClass(getTag(), selectedAction, valueField);
    panel.add(valueField,2);
    panel.revalidate();
    panel.repaint();
  }
}