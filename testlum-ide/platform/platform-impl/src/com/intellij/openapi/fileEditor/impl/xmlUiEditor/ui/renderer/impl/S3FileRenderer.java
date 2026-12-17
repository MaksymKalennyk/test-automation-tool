// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.ExpectedOrBodyFileProcessor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.util.text.StringUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class S3FileRenderer extends DefaultTagRenderer {

  private Tag<?> getS3FileDownloadTag() {
    return TagHolder.getTags().get("s3FileDownload");
  }

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    List<String> fileActions = TagUtils.getSortedSubTags(getTag());

    LabeledComboBox s3FileOptionsComboBox = PanelFactory.createComboBox("Choose Action", fileActions, xmlTreeNode);
    JPanel s3FilePanel = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));

    panel.add(s3FileOptionsComboBox);
    panel.add(s3FilePanel);

    updateAction(xmlTreeNode, s3FileOptionsComboBox.getSelectedItem().toString(), s3FilePanel, fileEditor);

    UIFieldUtil.addChangeListener(s3FileOptionsComboBox, xmlTreeNode, selectedAction -> {
      XMLUtil.removeAllChildren(xmlTreeNode);
      updateAction(xmlTreeNode, selectedAction, s3FilePanel, fileEditor);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  private void updateAction(Element xmlTreeNode, String selectedAction, JPanel s3FilePanel, XmlPreviewFileEditor fileEditor) {
    Node actionNode = XMLUtil.getExistingNode(xmlTreeNode, selectedAction);
    s3FilePanel.removeAll();

    if ("download".equals(selectedAction)) {
      setupDownloadPanel(s3FilePanel, actionNode, fileEditor);
    } else if ("upload".equals(selectedAction)) {
      setupUploadPanel(s3FilePanel, actionNode, fileEditor);
    }

    scheduleUIRefresh(s3FilePanel);
  }

  private void setupDownloadPanel(JPanel s3FilePanel, Node actionNode, XmlPreviewFileEditor fileEditor) {
    List<String> downloadOptions = TagUtils.getSortedSubTags(getS3FileDownloadTag());
    LabeledComboBox s3DownloadFileOptionsComboBox = PanelFactory.createComboBox("Download Type", downloadOptions, actionNode);

    String selectedType = s3DownloadFileOptionsComboBox.getSelectedItem().toString();
    Node downloadTypeNode = XMLUtil.getExistingNode(actionNode, selectedType);

    AtomicReference<LabeledTextField> valueFieldRef = new AtomicReference<>(
      PanelFactory.createAutocompleteLabeledTextField(StringUtil.capitalize(selectedType), downloadTypeNode, fileEditor));

    processDownloadValueField(valueFieldRef.get(), actionNode, selectedType, fileEditor);
    s3FilePanel.add(s3DownloadFileOptionsComboBox);
    s3FilePanel.add(valueFieldRef.get());

    configureS3DownloadPanel(s3FilePanel, actionNode, s3DownloadFileOptionsComboBox, valueFieldRef, fileEditor);
  }

  private void setupUploadPanel(JPanel s3FilePanel, Node actionNode, XmlPreviewFileEditor fileEditor) {
    LabeledTextField uploadField = new LabeledTextField("Upload Value");
    uploadField.setText(actionNode.getTextContent());
    uploadField.markLabelAsRequired();
    UIFieldUtil.addValidationForSubClass(getTag(), actionNode.getNodeName(), uploadField);
    UIFieldUtil.addChangeListener(uploadField, actionNode, actionNode::setTextContent, fileEditor.getAttributesPanel().getListenersHolder());
    s3FilePanel.add(uploadField);
  }

  private void configureS3DownloadPanel(JPanel s3FilePanel,
                                        Node actionNode,
                                        LabeledComboBox s3DownloadFileOptionsComboBox,
                                        AtomicReference<LabeledTextField> valueFieldRef,
                                        XmlPreviewFileEditor fileEditor) {
    UIFieldUtil.addChangeListener(s3DownloadFileOptionsComboBox, actionNode, selectedType -> {
      XMLUtil.removeAllChildren(actionNode);
      Node newDownloadNode = XMLUtil.getExistingNode(actionNode, selectedType);

      s3FilePanel.remove(valueFieldRef.get());

      LabeledTextField newValueField = PanelFactory.createAutocompleteLabeledTextField(StringUtil.capitalize(selectedType), newDownloadNode, fileEditor);
      processDownloadValueField(newValueField, actionNode, selectedType, fileEditor);
      valueFieldRef.set(newValueField);
      s3FilePanel.add(newValueField);
      scheduleUIRefresh(s3FilePanel);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  private void processDownloadValueField(LabeledTextField field, Node actionNode, String selectedFile, XmlPreviewFileEditor fileEditor) {
    if(field != null) {
      field.markLabelAsRequired();
      addFieldValidation(actionNode, "value", field);
      if(selectedFile.equals("file")) {
        ExpectedOrBodyFileProcessor.processEnablingFiles(actionNode, fileEditor, field);
        field.setEditable(false);
        field.setFocusable(false);
      }
    }
  }

  private void addFieldValidation(Node actionNode, String fieldName, LabeledTextField newValueField) {
    if(newValueField != null) {
      getTag().getSubTagClasses().stream()
        .filter(subTag -> subTag.getXmlTagName().equals(actionNode.getNodeName()))
        .findFirst()
        .ifPresent((subTag) -> UIFieldUtil.addValidationForSubClass(subTag, fieldName, newValueField));
    }
  }
}