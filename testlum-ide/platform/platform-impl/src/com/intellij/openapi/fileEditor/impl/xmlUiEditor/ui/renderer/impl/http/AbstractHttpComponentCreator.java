// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Param;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.PartFile;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.project.Project;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.ui.components.JBScrollPane;
import org.apache.http.entity.ContentType;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractHttpComponentCreator {

  protected static final Dimension FILE_LABEL_SIZE = new Dimension(80, 25);

  protected static final Dimension PARAM_LABEL_SIZE = new Dimension(80, 25);

  protected static final Dimension TEXT_FIELD_PREF_SIZE = new Dimension(420, 40);

  protected static final Dimension TEXT_FIELD_MAX_SIZE = new Dimension(160, 40);

  protected static final Dimension FILE_LABEL_MIN_SIZE = new Dimension(30, 25);

  protected Project project;

  protected Node parentNode;

  protected JPanel rowPanelWrapper;

  protected JPanel mainPanel;

  protected JPanel formPanel;

  protected JButton addButton;

  protected JButton removeButton;

  protected List<JPanel> paramPanels = new ArrayList<>();

  protected XmlPreviewFileEditor fileEditor;

  protected abstract JPanel createControlPanel();

  protected abstract void initializeFormFields();

  protected abstract void addNewFormRow(Node childNode, RowData rowData, boolean fromXml);

  public AbstractHttpComponentCreator(Node node, Project project, XmlPreviewFileEditor xmlPreviewFileEditor) {
    this.parentNode = node;
    this.project = project;
    this.fileEditor = xmlPreviewFileEditor;
    createMainPanel();
    initializeFormFields();
    updateUIComponents();
  }

  private void createMainPanel() {
    mainPanel = PanelFactory.createHttpBodyParamMainPanel();
    JPanel controlPanel = createControlPanel();
    mainPanel.add(controlPanel, BorderLayout.NORTH);
    formPanel = new JPanel();
    formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
    JBScrollPane scrollPane = new JBScrollPane(formPanel);
    scrollPane.getHorizontalScrollBar().setEnabled(false);
    mainPanel.add(scrollPane, BorderLayout.CENTER);
    addResizedListenerToPanel(mainPanel);
  }

  protected void addResizedListenerToPanel(JPanel panel) {
    panel.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        JBScrollPane scrollPane = (JBScrollPane) SwingUtilities.getAncestorOfClass(JBScrollPane.class, panel);
        if (scrollPane != null) {
          scrollPane.revalidate();
          scrollPane.repaint();
        }
      }
    });
  }

  protected void createAddButtonWithListener() {
    addButton = PanelFactory.createStyledAddButton();
    addButton.addActionListener(e -> {
      addNewFormRow(null, null, false);
      updateUIComponents();
      mainPanel.revalidate();
      mainPanel.repaint();
    });
  }

  protected void updateUIComponents() {
    formPanel.revalidate();
    formPanel.repaint();
  }

  protected String getElementAttributeValue(Element node, String attributeName) {
    String attributeValue = node.getAttribute(attributeName);
    return attributeValue.isEmpty() ? "" : attributeValue;
  }

  public JPanel getPanel() {
    return mainPanel;
  }

  protected void createRemoveButtonWithListener(JPanel parentWrapper, Node currentNode) {
    removeButton = PanelFactory.createStyledRemoveButton();
    removeButton.addActionListener((e) -> {
      removeDataAndUpdateUI(parentWrapper, currentNode);
    });
  }

  private void removeDataAndUpdateUI(JPanel parentWrapper, Node currentNode) {
    removeNodeAndRow(parentWrapper, currentNode);
    updateUIComponents();
  }

  protected LabeledTextField createTextComponentWithListener(String labelName, String attributeName, Node currentNode) {
    LabeledTextField attributeTextField = PanelFactory
      .createLabeledTextFieldWithAttribute(labelName, currentNode, attributeName, true, fileEditor);
    setComponentSizes(attributeTextField);
    UIFieldUtil.addFieldValidationWithClass(attributeTextField, attributeName, Param.class);
    return attributeTextField;
  }

  protected LabeledTextField createContentTypeTextComponentWithListener(boolean isFileType, String content, Node currentNode) {
    SuggestionProvider contentTypeSuggestionProvider = AggregatedSuggestionProvider
      .createProvidersAggregation(project, SuggestionProviderHolder.getProviderKey(SuggestionProvider.Keys.HTTP_CONTENT_TYPE));
    AutocompleteLabeledTextField contentTypeField = new AutocompleteLabeledTextField(TestlumComponentNamesBundle.message("contentType.label"), contentTypeSuggestionProvider);
    setComponentSizes(contentTypeField);
    String contentTypeValue = setDefaultOrExistingContentType(isFileType, content, contentTypeField);
    XMLUtil.setAttribute(currentNode, TestlumAttributeNamesBundle.message("attribute.contentType"), contentTypeValue);
    UIFieldUtil.addChangeListener(contentTypeField, currentNode, contentType
      -> XMLUtil.setAttribute(currentNode, TestlumAttributeNamesBundle.message("attribute.contentType"), contentType),
                                  fileEditor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addFieldValidationWithClass(contentTypeField, TestlumAttributeNamesBundle.message("attribute.contentType"), PartFile.class);
    return contentTypeField;
  }

  private String setDefaultOrExistingContentType(boolean isFileType, String content, AutocompleteLabeledTextField contentTypeField) {
    String defaultContentType = isFileType ? ContentType.APPLICATION_OCTET_STREAM.getMimeType() : ContentType.TEXT_PLAIN.getMimeType();
    String contentTypeValue = (content != null && !content.isEmpty() ? content : defaultContentType);
    contentTypeField.setText(contentTypeValue);
    return contentTypeValue;
  }

  private void setComponentSizes(LabeledTextField attributeTextField) {
    attributeTextField.setPreferredSize(TEXT_FIELD_PREF_SIZE);
    attributeTextField.setMaximumSize(TEXT_FIELD_MAX_SIZE);
  }

  private void removeNodeAndRow(JPanel parentWrapper, Node currentNode) {
    formPanel.remove(parentWrapper);
    paramPanels.remove(parentWrapper);
    XMLUtil.removeNodeFromParent(currentNode);
  }

  public static class RowData {

    private boolean isFileType;

    private String name;

    private String data;

    private String contentType;

    public RowData(boolean isFileType) {
      this.isFileType = isFileType;
    }

    public RowData() {
    }

    public String getName() {
      return name;
    }

    public void setName(String name) { this.name = name; }

    public String getData() { return data; }

    public void setData(String data) { this.data = data; }

    public String getContentType() { return contentType; }

    public void setContentType(String contentType) { this.contentType = contentType; }

    public boolean isFileType() {
      return isFileType;
    }

    public void setFileType(boolean fileType) {
      isFileType = fileType;
    }
  }
}
