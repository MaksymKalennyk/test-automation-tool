// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.common.MinusButtonMouseListener;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.common.PlusButtonMouseListener;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.env.EnvFieldFocusListener;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.env.EnvThreadsFieldDocumentListener;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.tag.TagFieldDocumentListener;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.tag.TagFieldFocusListener;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.tag.TagFieldMouseListener;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.*;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.enums.NodeType;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui.creator.ButtonCreator;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.ConfigComponentValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBPanel;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.ArrayList;
import java.util.Map;
import java.util.function.Supplier;

public class DynamicRowCreator {

  private final GlobalConfigFileHelper fileHelper;
  private final ParsingService parsingService;
  private final GlobalConfigContext editorContext;

  public DynamicRowCreator(final GlobalConfigFileHelper helper,
                           final ParsingService service,
                           final GlobalConfigContext context) {
    this.fileHelper = helper;
    this.parsingService = service;
    this.editorContext = context;
  }

  public void createOrPutDynamicRow(Node rowNode,
                                    JBPanel<?> parent,
                                    int index,
                                    int staticCount,
                                    Map<JBPanel<?>, JLabel> dynamicRows,
                                    NodeType nodeType) {

    if (parent == null || dynamicRows == null) return;

    Node node = (rowNode != null)
                ? rowNode
                : createDefaultNode(nodeType);

    if (node.getAttributes() == null) return;

    JBPanel<?> rowPanel = createRowPanel();
    JLabel minusButton = createMinusButton();
    JLabel plusButton = createPlusButton();

    JBPanel<?> buttonsPanel = createButtonsPanel(minusButton, plusButton);
    JBPanel<?> innerPanel = createInnerPanel();

    fillInnerPanel(innerPanel, node, nodeType, rowPanel, parent);

    rowPanel.add(innerPanel);
    rowPanel.add(Box.createHorizontalStrut(UiConstants.FIELD_SPACING));
    rowPanel.add(buttonsPanel);

    addShowScenariosButton(rowPanel, node, nodeType);

    dynamicRows.put(rowPanel, minusButton);
    insertRowPanel(parent, rowPanel, rowNode, index);

    setupPlusAction(plusButton, rowPanel, parent, staticCount, dynamicRows, nodeType);
    setupMinusAction(minusButton, rowPanel, parent, staticCount, dynamicRows, nodeType);

    parent.revalidate();
    PanelUiHelper.updateMinusButtonIcons(dynamicRows);
  }

  private Node createDefaultNode(NodeType type) {
    return type == NodeType.TAG
           ? NodeCreator.createNewTagNode(TestlumConfigurationUiLabelsBundle.message("global.config.tag.name.default"),
                                          parsingService.getDom())
           : NodeCreator.createNewEnvNode(TestlumConfigurationUiLabelsBundle.message("global.config.environments.name.default"),
                                          null, parsingService.getDom());
  }

  private JBPanel<?> createRowPanel() {
    JBPanel<?> p = new JBPanel<>();
    p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
    p.setOpaque(false);
    p.setAlignmentX(Component.LEFT_ALIGNMENT);
    return p;
  }

  private JBPanel<?> createInnerPanel() {
    JBPanel<?> p = new JBPanel<>();
    p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
    p.setOpaque(false);
    return p;
  }

  private JLabel createMinusButton() {
    JLabel b = new JLabel(AllIcons.Testlum.Icons.Minus_icon);
    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return b;
  }

  private JLabel createPlusButton() {
    JLabel b = new JLabel(AllIcons.Testlum.Icons.Plus_icon);
    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return b;
  }

  private JBPanel<?> createButtonsPanel(JLabel minus, JLabel plus) {
    JBPanel<?> panel = new JBPanel<>();
    panel.setOpaque(false);
    panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
    panel.add(minus);
    panel.add(Box.createHorizontalStrut(UiConstants.FIELD_SPACING));
    panel.add(plus);
    return panel;
  }

  private void insertRowPanel(JBPanel<?> parent, JBPanel<?> row, Node existingNode, int index) {
    if (existingNode == null) {
      parent.add(row, index);
    }
    else {
      parent.add(row);
    }
  }

  private void fillInnerPanel(JBPanel<?> panel, Node node, NodeType type, JBPanel<?> rowPanel, JBPanel<?> parent) {

    Node enabledAttr = node.getAttributes().getNamedItem(
      TestlumConfigurationTagNamesBundle.message("config.enabled")
    );

    panel.add(ButtonCreator.createButton(enabledAttr));

    if (type == NodeType.TAG) {
      fillTagRow(panel, node, rowPanel, parent);
    } else {
      fillEnvRow(panel, node);
    }
  }

  private void fillTagRow(JBPanel<?> panel, Node tagNode, JBPanel<?> rowPanel, JBPanel<?> parent) {

    Node tagNameNode = tagNode.getAttributes().getNamedItem(
      TestlumConfigurationTagNamesBundle.message("global.config.name")
    );
    if (tagNameNode == null) return;

    JTextComponent tagField = new ConfigFieldBuilder()
      .createField(TestlumConfigurationUiLabelsBundle.message("global.config.tag.name.default"), defaultText(tagNameNode))
      .requiredField()
      .build();

    TextFieldValidator validator = new TextFieldValidator(Disposer.newDisposable());

    validator.addCustomValidation(s -> ValidationRule.NOT_EMPTY.getValidationFunction().apply(tagField.getText())
                                       && GlobalCofigXmlUtil.isTagNameUnique(tagNameNode, tagField, parsingService),
                                  GlobalConfigConstants.TAG_NAME_VALIDATION_MESSAGE, tagField);

    addTagTextFieldListeners(tagField, tagNameNode);

    panel.add(UiUtil.createFixedSizeWrapper(tagField, GlobalConfigConstants.TEXT_FIELD_SIZE, GlobalConfigConstants.SECTION_PANELS_COLOR));
  }

  private void fillEnvRow(JBPanel<?> panel, Node envNode) {

    Node folderNode = envNode.getAttributes().getNamedItem(
      TestlumConfigurationTagNamesBundle.message("global.config.env.folder")
    );
    if (folderNode == null) return;
    JTextComponent folderField = new ConfigFieldBuilder()
      .createField(TestlumConfigurationUiLabelsBundle.message("global.config.environments.folder"), defaultText(folderNode))
      .requiredField()
      .build();

    TextFieldValidator validator = FieldUiHelper.customOffsetValidator(Disposer.newDisposable(),
                                                                       40, 11);

    validator.addCustomValidation(s -> ValidationRule.FOLDER_NAME.getValidationFunction().apply(folderField.getText())
                                       && isEnvFolderUnique(folderNode, folderField),
                                  GlobalConfigConstants.ENV_FOLDER_VALIDATION_MESSAGE_DETAILED,
                                  folderField);
    addEnvironmentFolderFieldListener(folderField, folderNode, validator);

    Node threadsNode = envNode.getAttributes().getNamedItem(TestlumConfigurationTagNamesBundle.message("global.config.env.threads"));
    if (threadsNode == null) {
      Attr newAttr = parsingService.getDom().createAttribute(TestlumConfigurationTagNamesBundle.message("global.config.env.threads"));
      newAttr.setTextContent(GlobalConfigConstants.THREADS_NUMBER_DEFAULT);
      ((Element)envNode).setAttributeNode(newAttr);
      threadsNode = newAttr;
    }

    ConfigLabeledTextField threadsField = new ConfigLabeledTextField(
      TestlumConfigurationUiLabelsBundle.message("global.config.environments.threads"));
    threadsField.setText(threadsNode.getTextContent());
    threadsField.markLabelAsRequired();
    addEnvironmentThreadsFieldListener(threadsField, threadsNode, envNode);
    addEnvironmentThreadsFieldValidation(threadsField);

    panel.add(UiUtil.createFixedSizeWrapper(folderField, GlobalConfigConstants.TEXT_FIELD_SIZE, GlobalConfigConstants.SECTION_PANELS_COLOR));
    panel.add(Box.createHorizontalStrut(UiConstants.FIELD_SPACING));
    panel.add(UiUtil.createFixedSizeWrapper(threadsField, GlobalConfigConstants.THREADS_TEXT_FIELD_SIZE,
                                            GlobalConfigConstants.SECTION_PANELS_COLOR));
  }

  private void addShowScenariosButton(JBPanel<?> row, Node tagNode, NodeType type) {
    if (type != NodeType.TAG) return;

    Node nameNode = tagNode.getAttributes().getNamedItem(
      TestlumConfigurationTagNamesBundle.message("global.config.name")
    );

    JButton showScenarios = ButtonCreator.createShowScenariosButton(nameNode, editorContext.getProject(), fileHelper);

    row.add(Box.createHorizontalStrut(UiConstants.FIELD_SPACING));
    row.add(showScenarios);
  }

  private String defaultText(Node node) {
    return node.getTextContent() == null ? StringUtils.EMPTY : node.getTextContent();
  }

  private void setupPlusAction(JLabel plus,
                               JBPanel<?> rowPanel,
                               JBPanel<?> parent,
                               int staticCount,
                               Map<JBPanel<?>, JLabel> rows,
                               NodeType type) {
    plus.addMouseListener(new PlusButtonMouseListener(rowPanel, parent, staticCount, rows, type, getRowContext(), this));
  }

  private DynamicRowContext getRowContext() {
    return new DynamicRowContext(fileHelper, parsingService, editorContext);
  }

  private void setupMinusAction(JLabel minus,
                                JBPanel<?> row,
                                JBPanel<?> parent,
                                int staticCount,
                                Map<JBPanel<?>, JLabel> rows,
                                NodeType type) {
    minus.addMouseListener(new MinusButtonMouseListener(row, parent, staticCount, rows, type, getRowContext()));
  }

  private void addTagTextFieldListeners(JTextComponent tagTextField, Node tagNameNode) {
    tagTextField.getDocument().addDocumentListener(new TagFieldDocumentListener(tagTextField, tagNameNode, getRowContext()));
    tagTextField.addMouseListener(new TagFieldMouseListener(tagTextField, getRowContext()));
    tagTextField.addFocusListener(new TagFieldFocusListener(tagTextField, tagNameNode, getRowContext()));
  }

  private void addEnvironmentFolderFieldListener(JTextComponent folderField, Node folderNode, TextFieldValidator validator) {
    folderField.addFocusListener(new EnvFieldFocusListener(folderField, folderNode, validator, getRowContext()));
  }

  private void addEnvironmentThreadsFieldListener(JTextComponent threadsField, Node threadsNode, Node envNode) {
    threadsField.getDocument().addDocumentListener(new EnvThreadsFieldDocumentListener(threadsField, threadsNode, envNode, getRowContext()));
  }

  private void addEnvironmentThreadsFieldValidation(JTextComponent threadsField) {
    ArrayList<ValidationRule> validationRules = new ArrayList<>();
    validationRules.add(ValidationRule.NOT_EMPTY);
    validationRules.add(ValidationRule.NOT_NEGATIVE_NUMBER);
    threadsField.putClientProperty("validationRules", validationRules);

    Disposable validatorDisposable = Disposer.newDisposable();
    TextFieldValidator validator = new TextFieldValidator(validatorDisposable) {
      @Override
      public void createCustomValidator(Supplier<ValidationInfo> validationSupplier, JTextComponent component) {
        new ConfigComponentValidator(validatorDisposable, 40, 11)
          .withValidator(validationSupplier)
          .installOn(component)
          .revalidate();
      }
    };
    validator.addValidation(threadsField);
  }

  private boolean isEnvFolderUnique(Node envFolderNode, JTextComponent envFolderTextField) {
    String oldFolder = envFolderNode.getTextContent();
    return !NodeHelper.getAllEnvs(parsingService.getDom().getDocumentElement())
      .stream()
      .filter(env -> !env.equals(oldFolder))
      .toList()
      .contains(envFolderTextField.getText());
  }

}
