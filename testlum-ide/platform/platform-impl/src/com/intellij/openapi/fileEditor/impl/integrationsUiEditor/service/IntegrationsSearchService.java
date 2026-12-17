// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service;

import com.intellij.openapi.fileEditor.impl.shared.control.PanelControl;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.service.search.AbstractSearchService;
import com.intellij.openapi.fileEditor.impl.shared.service.dto.FoundSearchResult;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import java.util.*;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.ALIAS_FIELD_TYPE_VALUE;


public class IntegrationsSearchService extends AbstractSearchService {

  private static final String INTEGRATION_DEFAULT_LABEL = "Integration";
  private final JBPanel<?> entityPanel;

  public IntegrationsSearchService(JBPanel<?> entityPanel) {
    this.entityPanel = entityPanel;
  }

  @Override
  public void highlightAndScrollToPanel(JBPanel<?> panelToHighlight) {
    removeHighlight();
    savedOriginalBorder = panelToHighlight.getBorder();
    JBScrollPane scrollPane = (JBScrollPane)SwingUtilities.getAncestorOfClass(JBScrollPane.class, panelToHighlight);
    if (scrollPane != null) {
      UiPanelUtil.flashBorder(HIGHLIGHTED_BORDER, panelToHighlight, scrollPane, false);
      currentlyHighlightedPanel = panelToHighlight;
      highlightPanel(panelToHighlight);
    }
    openFoundPanel(panelToHighlight);
    registerOutsideClickListener();
  }

  @Override
  protected String getResourceSearchMessage() {
    return MULTIPLE_ALIASES_FOUND_LABEL;
  }

  @Override
  protected String getPlaceholderMessage() {
    return ALIAS_SEARCH_FIELD_LABEL;
  }

  private void openFoundPanel(JBPanel<?> panelToHighlight) {
    Optional.ofNullable(UIUtils.findParentWithClientProperty(panelToHighlight, INTEGRATION_PANEL_TYPE_KEY))
      .map(parent -> UIUtils.findComponentPropertyRecursively(parent, CONTROL_CLIENT_KEY))
      .map(component -> component.getClientProperty(CONTROL_CLIENT_KEY))
      .filter(PanelControl.class::isInstance)
      .map(PanelControl.class::cast)
      .ifPresent(control -> control.togglePanel(true));
  }

  @Override
  protected JBPanel<?> getMainPanel() {
    return entityPanel;
  }

  @Override
  protected void findFieldMatches(JBPanel<?> configurationsContainerPanel, String searchText) {
    String searchTextLower = searchText.toLowerCase();
    for (JBPanel<?> foundPanel : findPanelsWithProperty(configurationsContainerPanel, GENERAL_INTEGRATION_PANEL_TYPE_KEY)) {
      if (foundPanel.getClientProperty(GENERAL_INTEGRATION_PANEL_TYPE_KEY).equals(INTEGRATION_PANEL_VALUE)) {
        findPanelWithAliasValue(foundPanel, searchTextLower);
      }
    }
  }

  private void findPanelWithAliasValue(JBPanel<?> foundPanel, String searchTextLower) {
    String xmlTagName = getXmlConfigLabel(foundPanel);
    UIUtils.findComponentsWithProperty(foundPanel, INTEGRATION_FIELD_TYPE_KEY, ALIAS_FIELD_TYPE_VALUE)
      .stream()
      .map(ConfigLabeledTextField.class::cast)
      .map(ConfigLabeledTextField::getText)
      .filter(text -> text.toLowerCase().contains(searchTextLower))
      .forEach(aliasText -> currentMatches.put(new FoundSearchResult(aliasText, xmlTagName), foundPanel));
  }

  private String getXmlConfigLabel(JBPanel<?> foundPanel) {
    return Optional.ofNullable(UIUtils.findParentWithClientProperty(foundPanel, INTEGRATION_PANEL_TYPE_KEY))
      .map(parent -> parent.getClientProperty(INTEGRATION_PANEL_TYPE_KEY))
      .map(UiTagSelectable.class::cast)
      .map(UiTagSelectable::getUiLabel)
      .orElse(INTEGRATION_DEFAULT_LABEL);
  }
}
