// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.AuthType;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.CreateFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.impl.ApiIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigComboBox;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.Map;
import java.util.function.BiConsumer;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiToggleCreator.addListenerOnToggleButton;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.UI_LABEL_AUTH_CLASS;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.UI_LABEL_AUTH_LOGOUT;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil.setFieldTextFromAttribute;

public class AuthPanelCreator {

  private final IntegrationsPreviewFileEditor fileEditor;

  private final Map<AuthType, BiConsumer<JBPanel<?>, Node>> AUTH_TYPE_SUBPANEL_COMPOSERS = Map.of(
    AuthType.BASIC, this::composeBasicAuthPanel,
    AuthType.JWT, this::composeJwtAuthPanel,
    AuthType.CUSTOM_AUTH, this::composeCustomAuthPanel
  );

  public AuthPanelCreator(IntegrationsPreviewFileEditor editor) {
    this.fileEditor = editor;
  }

  public void createPanelForAuthType(Object selectedItem, JBPanel<?> authTypePanel, Node configNode) {
    Node authNode = XMLUtil.findNodeByName(AUTH_TAG, configNode, false);
    AuthType authTypeItem = AuthType.getByUiLabel((String)selectedItem);
    authTypePanel.removeAll();
    buildAuthTypePanel(authTypePanel, authTypeItem, authNode);
    SwingUtilities.invokeLater(() -> UiUtil.updatePanel(authTypePanel.getParent()));
  }

  public void createAuthenticationPanel(Node configNode, JBPanel<?> expandedIntegrationPanel, ConfigComboBox authTypeComboBox, JBPanel<?> authTypePanel) {
    createPanelForAuthType(authTypeComboBox.getSelectedItem(), authTypePanel, configNode);
    expandedIntegrationPanel.add(Box.createVerticalStrut(15));
  }

  private void buildAuthTypePanel(JBPanel<?> authTypePanel, AuthType authTypeItem, Node authNode) {
    BiConsumer<JBPanel<?>, Node> panelConsumer = AUTH_TYPE_SUBPANEL_COMPOSERS.get(authTypeItem);
    if (panelConsumer != null && authNode != null) {
      panelConsumer.accept(authTypePanel, authNode);
    } else {
      emptyAuthPanel(authTypePanel);
    }
  }

  private void emptyAuthPanel(JBPanel<?> expandedIntegrationPanel) {
    JBLabel placeholderLabel = new JBLabel(NO_AUTHENTICATION);
    expandedIntegrationPanel.add(UiPanelUtil.createRow(placeholderLabel));
    expandedIntegrationPanel.add(Box.createVerticalStrut(15));
  }

  private void composeBasicAuthPanel(JBPanel<?> expandedIntegrationPanel, Node authConfigNode) {
    composeAuthPanel(expandedIntegrationPanel, authConfigNode, null);
  }

  private void composeJwtAuthPanel(JBPanel<?> expandedIntegrationPanel, Node authConfigNode) {
    TextFieldValidator validator = new TextFieldValidator(Disposer.newDisposable());
    JTextComponent tokenNameField = new ConfigFieldBuilder()
      .createField(UI_LABEL_AUTH_TOKEN, "token")
      .withValidation(validator, ValidationRule.NOT_EMPTY)
      .requiredField()
      .build();
    setFieldTextFromAttribute(authConfigNode, AUTH_TOKEN_NAME_TAG, tokenNameField, fileEditor);
    composeAuthPanel(expandedIntegrationPanel, authConfigNode, tokenNameField);
  }

  private void composeCustomAuthPanel(JBPanel<?> expandedIntegrationPanel, Node authConfigNode) {
    TextFieldValidator validator = new TextFieldValidator(Disposer.newDisposable());
    JTextComponent authClassName  = new ConfigFieldBuilder()
      .createField(UI_LABEL_AUTH_CLASS, "")
      .withValidation(validator, ValidationRule.NOT_EMPTY)
      .requiredField()
      .build();
    setFieldTextFromAttribute(authConfigNode, AUTH_CLASS_NAME_TAG, authClassName, fileEditor);
    composeAuthPanel(expandedIntegrationPanel, authConfigNode, authClassName);
  }

  private void composeAuthPanel(JBPanel<?> expandedIntegrationPanel, Node authConfigNode, JTextComponent component) {
    ToggleSwitchButton authLogoutCheckbox = UiFieldCreator.addAutoLogoutCheckbox(authConfigNode);
    CreateFieldContext context = new CreateFieldContext(authConfigNode, null, AUTH_LOGOUT_TAG, true);
    addListenerOnToggleButton(context, authLogoutCheckbox, fileEditor);
    JBLabel authLogoutCheckboxLabel = new JBLabel(UI_LABEL_AUTH_LOGOUT);
    Component authSpecificComponent = component != null ? UiFieldCreator.buildConfigField(component) : null;
    expandedIntegrationPanel.add(UiPanelUtil.createRow(authSpecificComponent, authLogoutCheckbox, authLogoutCheckboxLabel));
    expandedIntegrationPanel.add(Box.createVerticalStrut(15));
  }

  public void processAuthenticationToggle(ToggleSwitchButton authenticateCheckbox,
                                                  Node configNode,
                                                  JBPanel<?> authTypePanel,
                                                  ConfigComboBox authTypeComboBox,
                                                  Runnable createDefaultAuthPanel) {
    boolean newCheckboxState = !authenticateCheckbox.isSelected();
    ApiIntegrationTagModifier.processAuthCheckboxChangingForNode(newCheckboxState, configNode);
    setAuthSelectedState(newCheckboxState, authenticateCheckbox, authTypePanel, authTypeComboBox);
    createDefaultAuthPanel.run();
  }

  public void setAuthSelectedState(boolean isSelected, ToggleSwitchButton authenticateCheckbox,
                                           JBPanel<?> authTypePanel, ConfigComboBox authTypeComboBox) {
    authenticateCheckbox.setSelected(isSelected);
    UiUtil.setContainerEnabled(authTypePanel, isSelected, true);
    authTypeComboBox.setEnabled(isSelected);
    authTypeComboBox.setForeground(isSelected ? null : Color.GRAY);
  }

  public void attachAuthTypeComboBoxListener(Node configNode, JBPanel<?> authTypePanel, ConfigComboBox authTypeComboBox) {
    authTypeComboBox.addItemListener(e -> {
      Node liveConfigNode = XmlNodePathBuilder.resolveLiveNode(fileEditor.getDomDocument(), configNode);
      if (liveConfigNode == null) {
        return;
      }
      Node foundAuthNode = XMLUtil.findNodeByName(AUTH_TAG, liveConfigNode, false);
      if (foundAuthNode != null) {
        XMLUtil.removeAllAttributes(foundAuthNode);
        setAuthStrategyForNode(e, foundAuthNode);
        createPanelForAuthType(e.getItem(), authTypePanel, liveConfigNode);
      } else {
        authTypePanel.removeAll();
      }
    });
  }

  private void setAuthStrategyForNode(ItemEvent e, Node authNode) {
    AuthType authType = AuthType.getByUiLabel((String)e.getItem());
    XMLUtil.setAttribute(authNode, AUTH_STRATEGY_TAG, authType.getTagName());
  }

}
