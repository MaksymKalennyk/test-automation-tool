// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.RendererContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.ai.AiUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.AiTag;

import java.util.Map;

public class AiRenderer extends AbstractIntegrationRenderer<AiTag> {

  private final Map<AiTag, AbstractUiBuildStrategy> UI_BUILD_STRATEGIES = Map.of(
    AiTag.AI, new AiUiBuildStrategy(tagModifier, validator)
  );

  public AiRenderer(final RendererContext<AiTag> rendererContext) {
    super(rendererContext);
  }

  @Override
  protected Map<AiTag, AbstractUiBuildStrategy> getUiBuildStrategies() {
    return UI_BUILD_STRATEGIES;
  }
}
