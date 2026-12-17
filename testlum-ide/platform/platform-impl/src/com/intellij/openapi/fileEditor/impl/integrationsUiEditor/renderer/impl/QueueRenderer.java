// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.RendererContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.aws.AwsUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.queue.KafkaUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.queue.RabbitUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.QueueTag;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import java.util.Map;

public class QueueRenderer extends AbstractIntegrationRenderer<QueueTag> {

  private final Map<QueueTag, AbstractUiBuildStrategy> UI_BUILD_STRATEGIES = Map.of(
    QueueTag.KAFKA, new KafkaUiBuildStrategy(tagModifier, validator),
    QueueTag.RABBIT_MQ, new RabbitUiBuildStrategy(tagModifier, validator),
    QueueTag.SQS, new AwsUiBuildStrategy(tagModifier, validator)
  );

  public QueueRenderer(final RendererContext<QueueTag> rendererContext) {
    super(rendererContext);
  }

  @Override
  protected void addAdditionalHeaderRows(JBPanel<?> integrationPanel, Node configNode) {
    UiPanelUtil.createPanelWithTruncateToggle(integrationPanel, configNode, fileEditor);
  }

  @Override
  protected Map<QueueTag, AbstractUiBuildStrategy> getUiBuildStrategies() {
    return UI_BUILD_STRATEGIES;
  }
}
