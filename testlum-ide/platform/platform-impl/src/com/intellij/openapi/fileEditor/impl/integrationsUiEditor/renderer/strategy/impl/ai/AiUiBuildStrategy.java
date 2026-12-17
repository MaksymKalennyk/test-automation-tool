// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.ai;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.FieldContextHolder.AI_FIELDS_CONTEXT;

public class AiUiBuildStrategy extends AbstractUiBuildStrategy {

  public AiUiBuildStrategy(final AbstractIntegrationTagModifier<?> xmlModifier,
                           final TextFieldValidator validator) {
    super(xmlModifier, validator);
  }

  @Override
  public JBPanel<?> buildSpecificUi(final Node configNode) {
    JBPanel<?> expandedIntegrationPanel = UiPanelUtil.createEmptyRowPanel();
    fillPanel(AI_FIELDS_CONTEXT, expandedIntegrationPanel, configNode);
    return expandedIntegrationPanel;
  }
}
