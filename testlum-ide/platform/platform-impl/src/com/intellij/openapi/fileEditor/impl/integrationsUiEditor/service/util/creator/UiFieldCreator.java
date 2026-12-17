// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.AuthType;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.CreateFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigComboBox;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;

import java.awt.*;
import java.util.Arrays;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiPanelCreator.CONFIG_SUBPANEL_COLOR;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.AUTH_LOGOUT_TAG;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil.createRow;

public class UiFieldCreator {

  public static ConfigLabeledTextField createFieldFromContext(CreateFieldContext createContext, TextFieldValidator validator) {
    String value = IntegrationsXmlUtil.fetchValueFromTag(createContext.getNode(), createContext.getTagName(), true);
    return (ConfigLabeledTextField)new ConfigFieldBuilder()
      .createField(createContext.getUiLabel(), value)
      .withValidation(validator, createContext.getValidationRules())
      .build();
  }

  public static JComponent buildConfigField(JTextComponent field) {
    return UiUtil.createFixedSizeWrapper(field, STANDARD_FIELD_WIDTH, STANDARD_FIELD_HEIGHT, CONFIG_SUBPANEL_COLOR);
  }

  public static void addSchemaField(Node configNode,
                                    JBPanel<?> expandedPanel,
                                    AbstractIntegrationTagModifier<?> modifier,
                                    TextFieldValidator validator) {
    CreateFieldContext context = new CreateFieldContext(configNode, "Schema", "schema", false);
    JComponent schemaField = createFieldWithListener(context, modifier, validator, true);
    expandedPanel.add(createRow(schemaField));
    expandedPanel.add(Box.createVerticalStrut(15));
  }

  public static ConfigComboBox createAuthTypeComboBox(JBPanel<?> expandedIntegrationPanel, JBPanel<?> authTypePanel) {
    String[] authTypes = Arrays.stream(AuthType.values()).map(AuthType::getUiLabel).toArray(String[]::new);
    ConfigComboBox authTypeComboBox = new ConfigComboBox(authTypes);
    expandedIntegrationPanel.add(createRow(UiUtil.createFixedSizeWrapper(authTypeComboBox, 200, 40), authTypePanel));
    expandedIntegrationPanel.add(Box.createVerticalStrut(15));
    return authTypeComboBox;
  }

  public static ToggleSwitchButton addAutoLogoutCheckbox(Node authConfigNode) {
    boolean authLogoutEnabled = IntegrationsXmlUtil.fetchBooleanOrDefault(authConfigNode, AUTH_LOGOUT_TAG, true, true);
    return new ToggleSwitchButton(authLogoutEnabled);
  }

  public static JComponent createFieldWithListener(CreateFieldContext context, AbstractIntegrationTagModifier<?> modifier,
                                                   TextFieldValidator validator, boolean deleteIfEmpty) {
    String value = IntegrationsXmlUtil.getValueFromNode(context.getNode(), context.getTagName(), context.isAttribute());
    ConfigLabeledTextField field = (ConfigLabeledTextField)createFieldWithValidation(context, value, validator);
    setFieldChangeListener(context, field, modifier, deleteIfEmpty);
    return buildConfigField(field);
  }

  private static JTextComponent createFieldWithValidation(CreateFieldContext context, String value, TextFieldValidator validator) {
    return new ConfigFieldBuilder()
      .createField(context.getUiLabel(), value)
      .withValidation(validator, context.getValidationRules())
      .build();
  }

  private static void setFieldChangeListener(CreateFieldContext context, ConfigLabeledTextField field,
                                             AbstractIntegrationTagModifier<?> modifier, boolean deleteIfEmpty) {
    if (context.isAttribute()) {
      IntegrationsXmlUtil.setFieldListenerForAttribute(context.getNode(), context.getTagName(), field, modifier.getEditor());
    }
    else {
      modifier.insertNodeInOrder(context.getNode(), context.getTagName(), field, deleteIfEmpty);
    }
  }
}
