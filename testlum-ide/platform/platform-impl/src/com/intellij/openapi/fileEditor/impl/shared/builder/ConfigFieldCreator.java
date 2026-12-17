// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.builder;

import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.DEFAULT_FIELD_WIDTH;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.FIELD_HEIGHT;
import static com.intellij.openapi.fileEditor.impl.shared.util.UiUtil.createFixedSizeComponent;

public class ConfigFieldCreator {

  public static void addConfigField(JComponent generalInfoPanel,
                                    Node detailsNode,
                                    String fieldName,
                                    String nodeName,
                                    final TextFieldValidator validator,
                                    ValidationRule... validationRules) {
    addConfigField(generalInfoPanel, detailsNode, fieldName, nodeName, DEFAULT_FIELD_WIDTH, FIELD_HEIGHT, validator, validationRules);
  }

  public static void addConfigField(JComponent generalInfoPanel,
                              Node detailsNode,
                              String fieldName,
                              String nodeName,
                              int fieldWidth,
                              int fieldHeight,
                              final TextFieldValidator validator,
                              ValidationRule ... validationRules) {
    Node node = XMLUtil.findNodeByName(nodeName, detailsNode, false);
    if (node != null) {
      createConfigField(generalInfoPanel, fieldName, node, fieldWidth, fieldHeight, validator, validationRules);
    }
  }

  public static void addConfigTextArea(JComponent generalInfoPanel,
                                 Node detailsNode,
                                 String fieldName,
                                 String nodeName,
                                 int fieldWidth,
                                 int fieldHeight,
                                 final TextFieldValidator validator,
                                 ValidationRule ... validationRules) {
    Node node = XMLUtil.findNodeByName(nodeName, detailsNode, false);
    if (node != null) {
      createConfigTextArea(generalInfoPanel, fieldName, node, fieldWidth, fieldHeight, validator, validationRules);
    }
  }

  public static void createConfigField(JComponent panel,
                                 String fieldName,
                                 Node node,
                                 int fieldWidth,
                                 int fieldHeight,
                                 final TextFieldValidator validator,
                                 ValidationRule ... validationRules) {
    JTextComponent field = new ConfigFieldBuilder()
      .createField(fieldName, node.getTextContent())
      .withDocumentListener(node)
      .withValidation(validator, validationRules)
      .build();
    createFixedSizeComponent(field, panel, fieldWidth, fieldHeight);
  }

  public static void createConfigTextArea(JComponent panel,
                                    String fieldName,
                                    Node node,
                                    int fieldWidth,
                                    int fieldHeight,
                                    final TextFieldValidator validator,
                                    ValidationRule ... validationRules) {
    JTextComponent field = new ConfigFieldBuilder()
      .createTextArea(fieldName, node.getTextContent())
      .withDocumentListener(node)
      .withValidation(validator, validationRules)
      .build();
    createFixedSizeComponent(field, panel, fieldWidth, fieldHeight);
  }

}
