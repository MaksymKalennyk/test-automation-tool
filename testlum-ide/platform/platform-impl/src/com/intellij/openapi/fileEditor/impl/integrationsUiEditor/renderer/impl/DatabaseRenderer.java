// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.RendererContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.EmptyUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.database.*;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.DatabaseTag;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.HikariPanelCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiFieldCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.TagUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import java.util.Map;

public class DatabaseRenderer extends AbstractIntegrationRenderer<DatabaseTag> {

  private final Map<DatabaseTag, AbstractUiBuildStrategy> UI_BUILD_STRATEGIES = Map.of(
    DatabaseTag.POSTGRES, new GeneralSqlUiBuildStrategy(tagModifier, validator),
    DatabaseTag.MYSQL, new GeneralSqlUiBuildStrategy(tagModifier, validator),
    DatabaseTag.ORACLE, new GeneralSqlUiBuildStrategy(tagModifier, validator),
    DatabaseTag.DYNAMO_DB, new DynamoUiBuildStrategy(tagModifier, validator),
    DatabaseTag.MONGO, new MongoUiBuildStrategy(tagModifier, validator),
    DatabaseTag.REDIS, new RedisUiBuildStrategy(tagModifier, validator),
    DatabaseTag.CLICKHOUSE, new GeneralSqlUiBuildStrategy(tagModifier, validator),
    DatabaseTag.SQL_DB, new GeneralSqlUiBuildStrategy(tagModifier, validator)
  );

  private final HikariPanelCreator hikariPanelCreator;
  
  public DatabaseRenderer(final RendererContext<DatabaseTag> rendererContext) {
    super(rendererContext);
    this.hikariPanelCreator = new HikariPanelCreator(fileEditor);
  }

  @Override
  protected void addAdditionalHeaderRows(JBPanel<?> integrationPanel, Node configNode) {
    UiPanelUtil.createPanelWithTruncateToggle(integrationPanel, configNode, fileEditor);
  }

  @Override
  protected JBPanel<?> buildExpandedIntegrationPanel(Node configNode) {
    AbstractUiBuildStrategy strategy =
      UI_BUILD_STRATEGIES.getOrDefault(integrationTagType, new EmptyUiBuildStrategy(tagModifier, validator));
    JBPanel<?> expandedPanel = strategy.buildSpecificUi(configNode);
    renderPanelWithHikari(configNode, expandedPanel);
    expandedPanel.setVisible(false);
    return expandedPanel;
  }

  private void renderPanelWithHikari(Node configNode, JBPanel<?> expandedPanel) {
    if (TagUtil.isTagWithSchemaAndHikariConfig(integrationTagType)) {
      UiFieldCreator.addSchemaField(configNode, expandedPanel, tagModifier, validator);
      String integrationFolderName = getFileEditor().getFile().getParent().getName();
      hikariPanelCreator.buildHikariPanel(configNode, expandedPanel, validator, integrationFolderName);
    }
  }

  @Override
  protected Map<DatabaseTag, AbstractUiBuildStrategy> getUiBuildStrategies() {
    return UI_BUILD_STRATEGIES;
  }
}
