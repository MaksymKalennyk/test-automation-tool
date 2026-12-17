// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.searching;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.CreateFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiToggleCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.FieldContextHolder.ELASTIC_FIELDS_CONTEXT;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.FieldContextHolder.HOST_FIELDS_CONTEXT;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.UI_LABEL_SIGNER;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.SIGNER_TAG;

public class ElasticSearchUiBuildStrategy extends AbstractUiBuildStrategy {

  public ElasticSearchUiBuildStrategy(AbstractIntegrationTagModifier<?> xmlModifier, TextFieldValidator validator) {
    super(xmlModifier, validator);
  }

  @Override
  public JBPanel<?> buildSpecificUi(Node configNode) {
    JBPanel<?> expandedIntegrationPanel = UiPanelUtil.createEmptyRowPanel();
    fillPanel(HOST_FIELDS_CONTEXT, expandedIntegrationPanel, configNode);
    fillPanel(ELASTIC_FIELDS_CONTEXT, expandedIntegrationPanel, configNode);
    createSignerCheckbox(configNode, expandedIntegrationPanel);
    return expandedIntegrationPanel;
  }

  private void createSignerCheckbox(Node configNode, JBPanel<?> expandedIntegrationPanel) {
    boolean signerEnabled = IntegrationsXmlUtil.fetchBooleanOrDefault(configNode, SIGNER_TAG, false, false);
    CreateFieldContext signerContext = new CreateFieldContext(configNode, UI_LABEL_SIGNER, SIGNER_TAG, false);
    UiToggleCreator.createSwitchButtonLabeledRow(signerContext, expandedIntegrationPanel, signerEnabled, xmlModifier.getEditor());
  }
}
