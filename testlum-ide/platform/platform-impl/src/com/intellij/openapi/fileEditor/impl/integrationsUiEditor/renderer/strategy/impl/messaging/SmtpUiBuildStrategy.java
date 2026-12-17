// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.messaging;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.CreateFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiToggleCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.FieldContextHolder.HOST_FIELDS_CONTEXT;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.FieldContextHolder.USERNAME_FIELDS_CONTEXT;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;

public class SmtpUiBuildStrategy extends AbstractUiBuildStrategy {

  public SmtpUiBuildStrategy(AbstractIntegrationTagModifier<?> xmlModifier, TextFieldValidator validator) {
    super(xmlModifier, validator);
  }

  @Override
  public JBPanel<?> buildSpecificUi(Node configNode) {
    JBPanel<?> expandedIntegrationPanel = UiPanelUtil.createEmptyRowPanel();
    fillPanel(HOST_FIELDS_CONTEXT, expandedIntegrationPanel, configNode);
    fillPanel(USERNAME_FIELDS_CONTEXT, expandedIntegrationPanel, configNode);
    createSmtpAuthToggle(configNode, expandedIntegrationPanel);
    createStartTlsToggle(configNode, expandedIntegrationPanel);
    return expandedIntegrationPanel;
  }

  private void createSmtpAuthToggle(Node configNode, JBPanel<?> expandedIntegrationPanel) {
    boolean smtpAuthEnable = IntegrationsXmlUtil.fetchBooleanOrDefault(configNode, SMTP_AUTH_TAG, false, false);
    CreateFieldContext smtpAuthEnabledContext = new CreateFieldContext(configNode, UI_LABEL_SMTP_AUTH, SMTP_AUTH_TAG, false);
    UiToggleCreator.createSwitchButtonLabeledRow(smtpAuthEnabledContext, expandedIntegrationPanel, smtpAuthEnable, xmlModifier.getEditor());
  }

  private void createStartTlsToggle(Node configNode, JBPanel<?> expandedIntegrationPanel) {
    boolean smtpStarttlsEnable = IntegrationsXmlUtil.fetchBooleanOrDefault(configNode, SMTP_STARTTLS_TAG, false, false);
    CreateFieldContext smtpStarttlsEnableContext = new CreateFieldContext(configNode, UI_LABEL_STARTTLS, SMTP_STARTTLS_TAG, false);
    UiToggleCreator.createSwitchButtonLabeledRow(smtpStarttlsEnableContext, expandedIntegrationPanel, smtpStarttlsEnable, xmlModifier.getEditor());
  }
}
