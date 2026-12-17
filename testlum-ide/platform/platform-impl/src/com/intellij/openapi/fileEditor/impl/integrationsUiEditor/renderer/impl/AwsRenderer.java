// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.RendererContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.aws.AwsUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.AwsTag;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import java.util.Map;

public class AwsRenderer extends AbstractIntegrationRenderer<AwsTag> {

  private final Map<AwsTag, AbstractUiBuildStrategy> UI_BUILD_STRATEGIES = Map.of(
    AwsTag.LAMBDA, new AwsUiBuildStrategy(tagModifier, validator),
    AwsTag.S3, new AwsUiBuildStrategy(tagModifier, validator)
  );

  public AwsRenderer(final RendererContext<AwsTag> rendererContext) {
    super(rendererContext);
  }

  @Override
  protected JBPanel<?> buildExpandedIntegrationPanel(Node configNode) {
    JBPanel<?> expandedPanel = super.buildExpandedIntegrationPanel(configNode);
    addS3Components(configNode, expandedPanel);
    return expandedPanel;
  }

  private void addS3Components(Node configNode, JBPanel<?> expandedPanel) {
    if (integrationTagType == AwsTag.S3) {
      UiPanelUtil.addTruncateToggle(expandedPanel, configNode, fileEditor);
    }
  }

  @Override
  protected Map<AwsTag, AbstractUiBuildStrategy> getUiBuildStrategies() {
    return UI_BUILD_STRATEGIES;
  }
}
