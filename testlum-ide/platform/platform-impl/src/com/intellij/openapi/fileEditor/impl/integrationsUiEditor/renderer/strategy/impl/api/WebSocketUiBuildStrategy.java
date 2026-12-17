// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.api;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiPanelCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.FieldContextHolder.WEBSOCKET_URL_FIELD_CONTEXT;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiFieldCreator.createFieldWithListener;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.UI_LABEL_WEBSOCKET_PROTOCOL;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;

public class WebSocketUiBuildStrategy extends AbstractUiBuildStrategy {

  public WebSocketUiBuildStrategy(AbstractIntegrationTagModifier<?> xmlModifier, TextFieldValidator validator) {
    super(xmlModifier, validator);
  }

  @Override
  public JBPanel<?> buildSpecificUi(Node configNode) {
    ToggleSwitchButton protocolCheckbox = createProtocolToggleButton(configNode);
    JBLabel protocolLabel = createProtocolLabel();
    JComponent urlField = createUrlField(configNode);
    return UiPanelCreator.createConfigRowWithStrut(protocolCheckbox, protocolLabel, urlField);
  }

  private ToggleSwitchButton createProtocolToggleButton(Node configNode) {
    boolean stompEnabled = isStompEnabled(configNode);
    ToggleSwitchButton protocolCheckbox = new ToggleSwitchButton(stompEnabled);
    setProtocolAttributeValue(configNode, protocolCheckbox);
    setProtocolToggleListener(configNode, protocolCheckbox);
    return protocolCheckbox;
  }

  private JComponent createUrlField(Node configNode) {
    return createFieldWithListener(getFieldContextWithNode(WEBSOCKET_URL_FIELD_CONTEXT, 0, configNode), xmlModifier, validator, false);
  }

  private JBLabel createProtocolLabel() {
    return new JBLabel(UI_LABEL_WEBSOCKET_PROTOCOL);
  }

  private boolean isStompEnabled(Node configNode) {
    boolean stompEnabled = false;
    Node protocolNode = XMLUtil.getNodeAttribute(configNode, PROTOCOL_TAG);
    if (protocolNode != null) {
      String protocol = protocolNode.getTextContent();
      stompEnabled = protocol.equalsIgnoreCase(PROTOCOL_STOMP_TAG);
    }
    return stompEnabled;
  }

  private static void setProtocolAttributeValue(Node configNode, ToggleSwitchButton protocolCheckbox) {
    XMLUtil.setAttribute(configNode, PROTOCOL_TAG, protocolCheckbox.isSelected() ? PROTOCOL_STOMP_TAG : PROTOCOL_STANDARD_TAG);
  }

  private void setProtocolToggleListener(Node configNode, ToggleSwitchButton protocolCheckbox) {
    protocolCheckbox.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        protocolCheckbox.setSelected(!protocolCheckbox.isSelected());
        Node liveConfigNode = XmlNodePathBuilder.resolveLiveNode(xmlModifier.getEditor().getDomDocument(), configNode);
        if (liveConfigNode == null) {
          return;
        }
        setProtocolAttributeValue(liveConfigNode, protocolCheckbox);
      }
    });
  }
}
