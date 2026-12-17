// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.queue;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.CreateFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiToggleCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.FieldContextHolder.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.UI_LABEL_METRICS;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.ENABLED_METRICS_TAG;

public class RabbitUiBuildStrategy extends AbstractUiBuildStrategy {

  public RabbitUiBuildStrategy(AbstractIntegrationTagModifier<?> xmlModifier, TextFieldValidator validator) {
    super(xmlModifier, validator);
  }

  @Override
  public JBPanel<?> buildSpecificUi(Node configNode) {
    JBPanel<?> expandedIntegrationPanel = UiPanelUtil.createEmptyRowPanel();
    fillPanel(HOST_FIELDS_CONTEXT, expandedIntegrationPanel, configNode);
    fillPanel(USERNAME_FIELDS_CONTEXT, expandedIntegrationPanel, configNode);
    fillPanel(RABBIT_FIELDS_CONTEXT, expandedIntegrationPanel, configNode);
    createEnableMetricsToggle(configNode, expandedIntegrationPanel);
    return expandedIntegrationPanel;
  }

  private void createEnableMetricsToggle(Node configNode, JBPanel<?> expandedIntegrationPanel) {
    boolean enableMetrics = IntegrationsXmlUtil.fetchBooleanOrDefault(configNode, ENABLED_METRICS_TAG, false, false);
    CreateFieldContext enableMetricsContext = new CreateFieldContext(configNode, UI_LABEL_METRICS, ENABLED_METRICS_TAG, false);
    UiToggleCreator.createSwitchButtonLabeledRow(enableMetricsContext, expandedIntegrationPanel, enableMetrics, xmlModifier.getEditor());
  }
}
