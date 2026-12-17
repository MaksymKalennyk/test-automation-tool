// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.RendererContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.searching.ElasticSearchUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.SearchingTag;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import java.util.Map;

public class SearchingRenderer extends AbstractIntegrationRenderer<SearchingTag> {

  private final Map<SearchingTag, AbstractUiBuildStrategy> UI_BUILD_STRATEGIES = Map.of(
    SearchingTag.ELASTIC, new ElasticSearchUiBuildStrategy(tagModifier, validator)
  );

  public SearchingRenderer(final RendererContext<SearchingTag> rendererContext) {
    super(rendererContext);
  }

  @Override
  protected void addAdditionalHeaderRows(JBPanel<?> integrationPanel, Node configNode) {
    UiPanelUtil.createPanelWithTruncateToggle(integrationPanel, configNode, fileEditor);
  }

  @Override
  protected Map<SearchingTag, AbstractUiBuildStrategy> getUiBuildStrategies() {
    return UI_BUILD_STRATEGIES;
  }
}
