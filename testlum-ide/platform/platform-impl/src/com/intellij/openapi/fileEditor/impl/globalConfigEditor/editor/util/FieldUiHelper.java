// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui.SuffixTextField;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.ConfigComponentValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.ArrayList;
import java.util.function.Supplier;

public class FieldUiHelper {

  public static JComponent createReportConfigField(String label, Node node, TextFieldValidator validator, boolean enabled, ValidationRule... validationRules) {
    JComponent field = UiUtil.createFixedSizeWrapper(textField(label, node.getTextContent(), node, validator, validationRules),
                                                     GlobalConfigConstants.TEXT_FIELD_SIZE, GlobalConfigConstants.SECTION_PANELS_COLOR);
    field.setVisible(enabled);
    return field;
  }

  public static JTextComponent createConfigField(String label, String text, String nodeName, Node parentNode, TextFieldValidator  validator) {
    Node fieldNode = XMLUtil.findNodeByName(nodeName, parentNode, false);
    JTextComponent field = textField(label, text, fieldNode, validator);

    if (fieldNode != null) {
      field.setText(fieldNode.getTextContent());
    }
    return field;
  }

  public static JTextComponent createConfigField(String label, String text, String nodeName, Node parentNode, TextFieldValidator  validator, ValidationRule... validationRules) {
    Node fieldNode = XMLUtil.findNodeByName(nodeName, parentNode, false);
    JTextComponent field = textField(label, text, fieldNode, validator, validationRules);

    if (fieldNode != null) {
      field.setText(fieldNode.getTextContent());
    }
    return field;
  }

  public static void addProjectNameField(JBPanel<?> parentPanel, Node projectNameNode, TextFieldValidator validator, GridBagConstraints gbc) {
    JTextComponent projectNameField = textField(TestlumConfigurationUiLabelsBundle.message("global.config.reports.project.name"),
                                                projectNameNode.getTextContent(),
                                                projectNameNode,
                                                validator);

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.fill = GridBagConstraints.NONE;
    parentPanel.add(UiUtil.createFixedSizeWrapper(projectNameField, GlobalConfigConstants.TEXT_FIELD_SIZE,
                                                    GlobalConfigConstants.SECTION_PANELS_COLOR), gbc);
  }

  private static JTextComponent textField(String label, String text, Node fieldNode, TextFieldValidator validator) {
    return new ConfigFieldBuilder()
      .createField(label, text)
      .withDocumentListener(fieldNode)
      .withValidation(validator, ValidationRule.NOT_EMPTY)
      .build();
  }

  private static JTextComponent textField(String label, String text, Node fieldNode, TextFieldValidator validator, ValidationRule... validationRules) {
    return new ConfigFieldBuilder()
      .createField(label, text)
      .withDocumentListener(fieldNode)
      .withValidation(validator, validationRules)
      .build();
  }

  public static SuffixTextField suffixTextField(Node timeNode) {
    SuffixTextField textField = new SuffixTextField(timeNode.getTextContent(), GlobalConfigConstants.DELAY_BETWEEN_SCENARIO_RUNS_SUFFIX);
    UiUtil.addDocumentListener(textField, timeNode);

    ArrayList<ValidationRule> validationRuleList = new ArrayList<>();
    validationRuleList.add(ValidationRule.NOT_EMPTY);
    validationRuleList.add(ValidationRule.NOT_NEGATIVE_NUMBER);

    textField.putClientProperty("validationRules", validationRuleList);
    Disposable disposable = Disposer.newDisposable();
    TextFieldValidator validator = new TextFieldValidator(disposable) {
      @Override
      public void createCustomValidator(Supplier<ValidationInfo> validationSupplier, JTextComponent component) {
        new ConfigComponentValidator(disposable, 40, 2)
          .withValidator(validationSupplier)
          .installOn(component)
          .revalidate();
      }
    };


    validator.addValidation(textField);
    return textField;
  }

  public static void restoreVaultNodeValue(String nodeName, Node vaultNode, JBPanel<?> vaultPanel) {
    Node vaultConfigNode = XMLUtil.findNodeByName(nodeName, vaultNode, false);
    JTextComponent vaultTextField = (JTextComponent) vaultPanel.getClientProperty(nodeName);
    vaultConfigNode.setTextContent(vaultTextField.getText());
  }

  public static TextFieldValidator customOffsetValidator(Disposable validatorDisposable, int xOffset, int yOffset) {
    return new TextFieldValidator(validatorDisposable)
    {
      @Override
      public void createCustomValidator(Supplier<ValidationInfo> validationSupplier, JTextComponent component) {
        new ConfigComponentValidator(validatorDisposable, xOffset, yOffset)
          .withValidator(validationSupplier)
          .installOn(component)
          .revalidate();
      }
    };
  }
}
