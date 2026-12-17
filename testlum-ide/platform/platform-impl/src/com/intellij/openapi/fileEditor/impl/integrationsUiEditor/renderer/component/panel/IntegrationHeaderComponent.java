// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.panel;

import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Node;

import java.awt.BorderLayout;

public final class IntegrationHeaderComponent {

  private final JBPanel<?> headerRow;
  private final JBPanel<?> expandedPanel;
  private final IntegrationHeaderDependencies dependencies;

  public IntegrationHeaderComponent(Node configNode, IntegrationHeaderDependencies dependencies, JBPanel<?> expandedPanel) {
    this.dependencies = dependencies;
    this.expandedPanel = expandedPanel;
    this.headerRow = buildHeaderRow(configNode);
  }

  public JBPanel<?> getHeaderRow() {
    return headerRow;
  }

  public JBPanel<?> getExpandedPanel() {
    return expandedPanel;
  }

  private JBPanel<?> buildHeaderRow(Node configNode) {
    JBPanel<?> westPanel = new IntegrationHeaderWestSection(configNode, dependencies);
    JBPanel<?> eastPanel = new IntegrationHeaderEastSection(this, configNode, dependencies);

    JBPanel<?> headerIntegrationRow = new JBPanel<>(new BorderLayout(5, 0));
    headerIntegrationRow.setOpaque(false);
    headerIntegrationRow.setBorder(JBUI.Borders.emptyBottom(10));
    headerIntegrationRow.add(westPanel, BorderLayout.CENTER);
    headerIntegrationRow.add(eastPanel, BorderLayout.EAST);
    return headerIntegrationRow;
  }

}
