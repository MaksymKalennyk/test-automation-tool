// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.RendererContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.api.GraphQlUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.api.HttpUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.api.WebSocketUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.ApiTag;

import java.util.Map;

public class ApiRenderer extends AbstractIntegrationRenderer<ApiTag> {

  private final Map<ApiTag, AbstractUiBuildStrategy> UI_BUILD_STRATEGIES = Map.of(
    ApiTag.HTTP, new HttpUiBuildStrategy(tagModifier, validator),
    ApiTag.GRAPHQL, new GraphQlUiBuildStrategy(tagModifier, validator),
    ApiTag.WEB_SOCKET, new WebSocketUiBuildStrategy(tagModifier, validator)
  );

  public ApiRenderer(final RendererContext<ApiTag> rendererContext) {
    super(rendererContext);
  }

  @Override
  protected Map<ApiTag, AbstractUiBuildStrategy> getUiBuildStrategies() {
    return UI_BUILD_STRATEGIES;
  }
}
