// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util;

import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.fields.TextFieldNodeChangeDocumentListener;
import com.intellij.openapi.util.text.Strings;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.CONFIG_PANELS_COLOR;

public class UiSettingsFieldUtil {

  public static JComponent configFieldSized(Node node, String label, int width, TextFieldValidator VALIDATOR, ValidationRule... validationRules) {
    return configFieldSized(node, label, StringUtils.EMPTY, width, 50, CONFIG_PANELS_COLOR, VALIDATOR, validationRules);
  }

  public static JComponent configFieldSized(Node node, String label, TextFieldValidator VALIDATOR, ValidationRule... validationRules) {
    return configFieldSized(node, label, StringUtils.EMPTY, 250, 50, CONFIG_PANELS_COLOR, VALIDATOR, validationRules);
  }

  public static JComponent configFieldSized(Node node, String label, Color color, TextFieldValidator VALIDATOR, ValidationRule... validationRules) {
    return configFieldSized(node, label, StringUtils.EMPTY, 250, 50, color, VALIDATOR, validationRules);
  }

  public static JComponent configFieldAttributeSized(Node node, String xmlName, boolean isRequired, String label, TextFieldValidator VALIDATOR, ValidationRule... validationRules) {
    return configFieldSized(node, true, isRequired, xmlName, label, VALIDATOR, validationRules);
  }

  public static JComponent configFieldSized(Node node, String label, String defaultValue, int width, int  height, Color color, TextFieldValidator VALIDATOR, ValidationRule... validationRules) {
    ConfigFieldBuilder builder = new ConfigFieldBuilder();

    if (node != null) {
      builder = builder
        .createField(label, node.getTextContent())
        .withDocumentListener(node);
    } else {
      builder = builder.createField(label, defaultValue);
    }

    JTextComponent field = builder
      .withValidation(VALIDATOR, validationRules)
      .build();
    JComponent wrapper = UiUtil.createFixedSizeWrapper(field, width, height);
    if (color != null) {
      wrapper.setBackground(color);
    }
    return wrapper;
  }

  private static JComponent configFieldSized(Node node, boolean isAttribute, boolean isRequired,
                                             String xmlName, String label, TextFieldValidator VALIDATOR,
                                             ValidationRule... validationRules) {
    String fieldValue = StringUtils.EMPTY;
    if (isAttribute) {
      Node attr = node.getAttributes().getNamedItem(xmlName);
      if (attr != null) {
        fieldValue = attr.getNodeValue();
      }
    } else {
      fieldValue = UiSettingsNodeHelper.findNodeOrCreate(xmlName, node, fieldValue).getTextContent();
    }
    JTextComponent field = new ConfigFieldBuilder()
      .createField(label, fieldValue)
      .withValidation(VALIDATOR, validationRules)
      .build();

    field.getDocument().addDocumentListener(
      new TextFieldNodeChangeDocumentListener(field, node, text -> {
        boolean isEmpty = !Strings.isNotEmpty(text);
        String safeText = isEmpty ? StringUtils.EMPTY : text;
        if (isAttribute) {
          processAttributeChanging(node, isRequired, xmlName, isEmpty, safeText);
        } else {
          processNodeChanging(node, isRequired, xmlName, isEmpty, safeText);
        }
      }));
    JComponent wrapper = UiUtil.createFixedSizeWrapper(field, 250, 50);
    wrapper.setBackground(CONFIG_PANELS_COLOR);
    return wrapper;
  }

  private static void processAttributeChanging(Node node, boolean isRequired, String xmlName, boolean isEmpty, String safeText) {
    Element element = (Element)node;
    if (isEmpty && !isRequired) {
      element.removeAttribute(xmlName);
    } else {
      element.setAttribute(xmlName, safeText);
    }
  }

  private static void processNodeChanging(Node node, boolean isRequired, String xmlName, boolean isEmpty, String safeText) {
    if (isEmpty && !isRequired) {
      Node targetNode = XMLUtil.findNodeByName(xmlName, node, false);
      if (targetNode != null) {
        node.removeChild(targetNode);
      }
    } else {
      UiSettingsNodeHelper.findNodeOrCreate(xmlName, node, safeText);
    }
  }

  public static JTextField findTextFieldInWrapper(JComponent wrapper) {
    for(Component component : wrapper.getComponents()) {
      if (component instanceof JTextField) {
        return (JTextField) component;
      }
    }
    return null;
  }
}
