// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.panel;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.label.ShowAllIcon;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.ActionLinkUtil;
import com.intellij.ui.components.ActionLink;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.Box;
import java.awt.GridBagLayout;

public final class IntegrationHeaderEastSection extends JBPanel<IntegrationHeaderEastSection>{

  public IntegrationHeaderEastSection(IntegrationHeaderComponent headerComponent, Node configNode, IntegrationHeaderDependencies dependencies) {
    setLayout(new GridBagLayout());
    setOpaque(false);
    JBLabel openDetails = ActionLinkUtil.createConfigExpandLink(
      headerComponent.getExpandedPanel(), "Open", "Hide", dependencies.tag(), dependencies.stateHolder());
    ActionLink removeIntegrationLink = ActionLinkUtil.createRemovePanelActionLink(
      AllIcons.Testlum.Icons.Trash, getRemoveIntegrationAction(headerComponent.getExpandedPanel(), configNode, dependencies));
    JBLabel showAllIcon = new ShowAllIcon(configNode, headerComponent, dependencies.tag(), dependencies.fileEditor().getFile());
    composePanel(showAllIcon, openDetails, removeIntegrationLink);
  }

  private Runnable getRemoveIntegrationAction(final JBPanel<?> expandedIntegrationPanel, final Node configNode,
                                              final IntegrationHeaderDependencies dependencies) {
    return () -> dependencies.aliasDialogRenderer().showRemoveAliasConfigDialog(
      (JBPanel<?>)expandedIntegrationPanel.getParent(),
      configNode, dependencies.tag(), dependencies.stateHolder(),
      dependencies.fileEditor());
  }

  private void composePanel(JBLabel showAllIcon, JBLabel openDetails, ActionLink removeIntegrationLink) {
    add(showAllIcon);
    add(Box.createHorizontalStrut(15));
    add(openDetails);
    add(Box.createHorizontalStrut(15));
    add(removeIntegrationLink);
  }

}
