// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.messaging;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.FieldContextHolder.AWS_FIELDS_CONTEXT;

public class SesUiBuildStrategy extends AbstractUiBuildStrategy {

  public SesUiBuildStrategy(AbstractIntegrationTagModifier<?> xmlModifier, TextFieldValidator validator) {
    super(xmlModifier, validator);
  }

  @Override
  public JBPanel<?> buildSpecificUi(Node configNode) {
    JBPanel<?> expandedIntegrationPanel = UiPanelUtil.createEmptyRowPanel();
    fillPanel(AWS_FIELDS_CONTEXT, expandedIntegrationPanel, configNode);
    return expandedIntegrationPanel;
  }
}
