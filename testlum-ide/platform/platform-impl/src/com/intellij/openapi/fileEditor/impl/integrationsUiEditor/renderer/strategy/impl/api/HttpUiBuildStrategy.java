// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.api;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.AuthType;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.AuthPanelCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiToggleCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigComboBox;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.FieldContextHolder.URL_FIELD_CONTEXT;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiFieldCreator.createAuthTypeComboBox;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil.getExistingAuthNode;

public class HttpUiBuildStrategy extends AbstractUiBuildStrategy {

  private final AuthPanelCreator authPanelCreator;

  public HttpUiBuildStrategy(AbstractIntegrationTagModifier<?> xmlModifier, TextFieldValidator validator) {
    super(xmlModifier, validator);
    this.authPanelCreator = new AuthPanelCreator(xmlModifier.getEditor());
  }

  @Override
  public JBPanel<?> buildSpecificUi(Node configNode) {
    JBPanel<?> expandedIntegrationPanel = UiPanelUtil.createEmptyRowPanel();
    fillPanel(URL_FIELD_CONTEXT, expandedIntegrationPanel, configNode);
    addAuthenticationPanel(configNode, expandedIntegrationPanel);
    return expandedIntegrationPanel;
  }

  private void addAuthenticationPanel(Node configNode, JBPanel<?> expandedIntegrationPanel) {
    boolean authEnabled = XMLUtil.findNodeByName("auth", configNode, false) != null;
    ToggleSwitchButton authenticateCheckbox = UiToggleCreator.createSwitchButtonLabeledRow(expandedIntegrationPanel, authEnabled, "Authentication");
    JBPanel<?> authTypePanel = new JBPanel<>();
    authTypePanel.setOpaque(false);
    ConfigComboBox authTypeComboBox = createAuthComboBox(configNode, expandedIntegrationPanel, authEnabled, authTypePanel);
    authPanelCreator.createAuthenticationPanel(configNode, expandedIntegrationPanel, authTypeComboBox, authTypePanel);
    attachAuthenticationEnabledListener(configNode, authenticateCheckbox, authTypePanel, authTypeComboBox);
    authPanelCreator.setAuthSelectedState(authEnabled, authenticateCheckbox, authTypePanel, authTypeComboBox);
  }

  public void attachAuthenticationEnabledListener(Node configNode,
                         ToggleSwitchButton authenticateCheckbox,
                         JBPanel<?> authTypePanel,
                         ConfigComboBox authTypeComboBox) {
    authenticateCheckbox.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        Node liveConfigNode = XmlNodePathBuilder.resolveLiveNode(xmlModifier.getEditor().getDomDocument(), configNode);
        if (liveConfigNode == null) {
          return;
        }
        authPanelCreator.processAuthenticationToggle(authenticateCheckbox, liveConfigNode, authTypePanel, authTypeComboBox,
            () -> initDefaultAuthPanel(authTypeComboBox, authTypePanel, liveConfigNode));
      }
    });
  }

  private void initDefaultAuthPanel(ConfigComboBox authTypeComboBox, JBPanel<?> authTypePanel, Node configNode) {
    authTypeComboBox.setSelectedItem(AuthType.BASIC.getUiLabel());
    authPanelCreator.createPanelForAuthType(AuthType.BASIC.getUiLabel(), authTypePanel, configNode);
    UiUtil.updatePanel(authTypePanel);
  }

  private ConfigComboBox createAuthComboBox(Node configNode, JBPanel<?> expandedIntegrationPanel, boolean authEnabled, JBPanel<?> authTypePanel) {
    ConfigComboBox authTypeComboBox = createAuthTypeComboBox(expandedIntegrationPanel, authTypePanel);
    if (authEnabled) {
      setAuthStrategyForCheckbox(configNode, authTypeComboBox);
    }
    authPanelCreator.attachAuthTypeComboBoxListener(configNode, authTypePanel, authTypeComboBox);
    return authTypeComboBox;
  }

  private void setAuthStrategyForCheckbox(Node configNode, ConfigComboBox authTypeComboBox) {
    Node authStrategyAttr = XMLUtil.getNodeAttribute(getExistingAuthNode(configNode), AUTH_STRATEGY_TAG);
    if (authStrategyAttr != null) {
      AuthType authType = AuthType.getByTagLabel(authStrategyAttr.getTextContent());
      authTypeComboBox.setSelectedItem(authType.getUiLabel());
    }
  }

}
