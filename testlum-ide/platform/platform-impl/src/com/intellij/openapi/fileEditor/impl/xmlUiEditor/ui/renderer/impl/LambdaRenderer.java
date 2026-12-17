// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.ExpectedOrBodyFileProcessor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.util.InitialExpectedFileCreator;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.ui.components.JBRadioButton;
import com.intellij.ui.table.JBTable;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class LambdaRenderer extends DefaultTagRenderer {

  private static final String STRICT = "strict";
  private static final String LENIENT = "lenient";
  private static final String DEFAULT_RESPONSE_CODE = "200";

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    panel.add(createBodyPanel(xmlTreeNode, fileEditor));
    panel.add(createResponsePanel(xmlTreeNode, fileEditor));
  }

  private JPanel createBodyPanel(Element node, XmlPreviewFileEditor editor) {
    JPanel bodyPanel = PanelFactory.createRoundedPanel(TestlumComponentNamesBundle.message("body.label"));
    JPanel dynamicContentPanel = createDynamicContentPanel();
    JPanel radioButtonPanel = createRadioButtonPanel(node, editor, dynamicContentPanel, bodyPanel);

    bodyPanel.add(radioButtonPanel, BorderLayout.NORTH);
    bodyPanel.add(dynamicContentPanel, BorderLayout.CENTER);

    setupInitialBodyContent(node, editor, dynamicContentPanel);
    return bodyPanel;
  }

  private JPanel createDynamicContentPanel() {
    return BasicComponentFactory.transparent(new BorderLayout());
  }

  private JPanel createRadioButtonPanel(Element node, XmlPreviewFileEditor editor, JPanel dynamicContentPanel, JPanel bodyPanel) {
    JBRadioButton fromOption = BasicComponentFactory.radioButton(TestlumComponentNamesBundle.message("file.label"));
    JBRadioButton rawOption = BasicComponentFactory.radioButton(TestlumComponentNamesBundle.message("raw.label"));
    Node from = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.from"), node, true);
    if (from != null) {
      fromOption.setSelected(true);
    }
    else {
      rawOption.setSelected(true);
    }

    ButtonGroup buttonGroup = BasicComponentFactory.buttonGroup();
    buttonGroup.add(fromOption);
    buttonGroup.add(rawOption);

    fromOption.addActionListener(e -> handleFromOptionSelected(node, editor, dynamicContentPanel, bodyPanel, rawOption));
    rawOption.addActionListener(e -> handleRawOptionSelected(node, editor, dynamicContentPanel, bodyPanel));

    JPanel radioButtonPanel = BasicComponentFactory.leftFlowPanel();
    radioButtonPanel.setOpaque(false);
    radioButtonPanel.add(fromOption);
    radioButtonPanel.add(rawOption);

    return radioButtonPanel;
  }

  private void setupInitialBodyContent(Element lambdaParentNode,
                                       XmlPreviewFileEditor editor,
                                       JPanel dynamicContentPanel) {
    Node bodyNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.body"), lambdaParentNode, true);
    if (bodyNode == null) {
      bodyNode = lambdaParentNode.getOwnerDocument().createElement(TestlumNodeNamesBundle.message("node.body"));
      Element raw = lambdaParentNode.getOwnerDocument().createElement(TestlumNodeNamesBundle.message("node.raw"));
      bodyNode.appendChild(raw);
      lambdaParentNode.appendChild(bodyNode);
    }
    boolean hasRaw = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.raw"), bodyNode, false) != null;
    boolean isFromFile = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.from"), bodyNode, false) != null;

    if (hasRaw) {
      loadRawOption(dynamicContentPanel, bodyNode, editor);
    } else if (isFromFile) {
      loadFromOption(dynamicContentPanel, bodyNode, editor);
    }
  }

  private void handleFromOptionSelected(Element node,
                                        XmlPreviewFileEditor editor,
                                        JPanel dynamicContentPanel,
                                        JPanel bodyPanel,
                                        JBRadioButton rawOption) {
    boolean confirmed =
      PanelFactory.showConfirmationDialog(editor.getProject(), TestlumComponentNamesBundle.message("confirm.switch.label"),
                                          TestlumComponentNamesBundle.message("switch.to.file.warning"));

    if (confirmed) {
      Node bodyNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.body"), node, true);
      XMLUtil.removeAllChildren(bodyNode);
      loadFromOption(dynamicContentPanel, bodyNode, editor);
      scheduleUIRefresh(bodyPanel);
    }
    else {
      rawOption.setSelected(true);
    }
  }

  private void handleRawOptionSelected(Element node,
                                       XmlPreviewFileEditor editor,
                                       JPanel dynamicContentPanel,
                                       JPanel bodyPanel) {
    Node bodyNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.body"), node, true);
    XMLUtil.removeAllChildren(bodyNode);
    loadRawOption(dynamicContentPanel, bodyNode, editor);
    scheduleUIRefresh(bodyPanel);
  }

  private void loadFromOption(JPanel contentPanel, Node bodyNode, XmlPreviewFileEditor editor) {
    contentPanel.removeAll();
    Node fromNode = XMLUtil.getExistingNode(bodyNode, TestlumNodeNamesBundle.message("node.from"));
    if (fromNode == null) {
      return;
    }
    LabeledTextField fileField = PanelFactory
      .createAutocompleteLabeledTextFieldWithAttribute(TestlumComponentNamesBundle.message("file.label"), fromNode,
                                                       TestlumAttributeNamesBundle.message("attribute.file"), editor, true, false);
    UIFieldUtil.addFieldValidation(fileField, TestlumAttributeNamesBundle.message("attribute.file"),
                                   TagHolder.tryFindTagByXmlNode(fromNode));
    contentPanel.add(fileField, BorderLayout.CENTER);
    ExpectedOrBodyFileProcessor.processEnablingFiles(bodyNode, editor, fileField);
    scheduleUIRefresh(contentPanel);
  }

  private void loadRawOption(JPanel contentPanel, Node bodyNode, XmlPreviewFileEditor editor) {
    contentPanel.removeAll();
    Node rawNode = XMLUtil.getExistingNode(bodyNode, TestlumNodeNamesBundle.message("node.raw"));
    FileEditor rawEditor = PanelFactory.createFileEditor(rawNode, uiTreeNode, editor, FileUtils.FileType.JSON.getFileType());
    contentPanel.add(rawEditor.getComponent(), BorderLayout.CENTER);
    scheduleUIRefresh(contentPanel);
    addResizedListener(contentPanel);
    ScenarioXmlValidator.getInstance().validate(editor.getDOMDocument());
  }

  private JPanel createResponsePanel(Element lambdaParentNode, XmlPreviewFileEditor fileEditor) {
    JPanel responsePanel = PanelFactory.createRoundedPanel(TestlumComponentNamesBundle.message("response.panel.label"));
    Node responseNode = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.response"), lambdaParentNode, true);
    if (responseNode == null) {
      responseNode = lambdaParentNode.getOwnerDocument().createElement(TestlumNodeNamesBundle.message("node.response"));
      lambdaParentNode.appendChild(responseNode);
    }
    LabeledTextField codeTextField = PanelFactory.createAutocompleteLabeledTextFieldWithAttribute(
      TestlumComponentNamesBundle.message("code.label"),
      responseNode,
      TestlumAttributeNamesBundle.message("attribute.code"),
      fileEditor,
      false);

    if (responseNode.getAttributes().getNamedItem(TestlumAttributeNamesBundle.message("attribute.code")) == null) {
      codeTextField.setText(DEFAULT_RESPONSE_CODE);
    }
    responsePanel.add(codeTextField);

    LabeledTextField fileField = PanelFactory.createAutocompleteLabeledTextFieldWithAttribute(
      TestlumComponentNamesBundle.message("file.label"),
      responseNode,
      TestlumAttributeNamesBundle.message("attribute.file"),
      fileEditor,
      true,
      false);

    UIFieldUtil.addFieldValidation(fileField,
                                   TestlumAttributeNamesBundle.message("attribute.file"),
                                   TagHolder.tryFindTagByXmlNode(responseNode));
    UIFieldUtil.addFieldValidation(codeTextField,
                                   TestlumNodeNamesBundle.message("node.code"),
                                   TagHolder.tryFindTagByXmlNode(responseNode));

    if (responseNode instanceof Element responseElement) {
      responsePanel.add(fileField, BorderLayout.CENTER);
      InitialExpectedFileCreator.createInitialExpectedFileAfterUiSelection(new InitialExpectedFileCreator.InitialExpectedData(fileEditor,
                                                                                                                       lambdaParentNode,
                                                                                                                       fileField,
                                                                                                                       responseElement));
    }
    responsePanel.add(createLambdaModeComboBox(responseNode, fileEditor));
    responsePanel.add(createHeadersSection(responseNode, fileEditor), BorderLayout.CENTER);

    return responsePanel;
  }

  private static LabeledComboBox createLambdaModeComboBox(Node responseNode, XmlPreviewFileEditor fileEditor) {
    List<String> modeOptions = List.of(STRICT, LENIENT);
    return PanelFactory
      .createComboBoxForAttributeNode(TestlumComponentNamesBundle.message("mode.label"), modeOptions, responseNode,
                                      TestlumAttributeNamesBundle.message("attribute.mode"), fileEditor);
  }

  private DropdownSection createHeadersSection(Node responseNode, XmlPreviewFileEditor fileEditor) {
    List<Node> headerNodes = XMLUtil.findNodesByName(TestlumNodeNamesBundle.message("node.header"), responseNode, false);
    JBTable headersTable = new HeaderTableComponent(
      headerNodes, responseNode, fileEditor, false, new String[]{TestlumAttributeNamesBundle.message("attribute.name"),
      TestlumAttributeNamesBundle.message("attribute.data")});

    VariableAutocompleteTableConfigurer.applyAutocompleteEditor(
      fileEditor,
      rowIndex -> responseNode,
      headersTable,
      List.of(TestlumAttributeNamesBundle.message("attribute.name"), TestlumAttributeNamesBundle.message("attribute.data"))
    );

    JScrollPane tableScrollPane = new JScrollPane(headersTable);
    JPanel headersTablePanel = BasicComponentFactory.transparent(new BorderLayout());
    headersTablePanel.add(tableScrollPane, BorderLayout.CENTER);

    return new DropdownSection(TestlumComponentNamesBundle.message("headers.label"), headersTablePanel);
  }
}