// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.search;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.control.PanelControl;
import com.intellij.openapi.fileEditor.impl.shared.service.search.AbstractSearchService;
import com.intellij.openapi.fileEditor.impl.shared.service.dto.FoundSearchResult;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.CONTROL_CLIENT_KEY;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.LOCATORS_PANEL_KEY;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.SEARCH_LOCATOR_LABEL;

public class LocatorSearchService extends AbstractSearchService {

  private static final String LOCATOR_ID_LABEL = "Locator ID";
  private final JBPanel<?> entityPanel;

  public LocatorSearchService(JBPanel<?> entityPanel) {
    this.entityPanel = entityPanel;
  }

  @Override
  public void highlightAndScrollToPanel(JBPanel<?> panelToHighlight) {
    removeHighlight();
    savedOriginalBorder = panelToHighlight.getBorder();
    JBScrollPane scrollPane = UiUtil.getTopmostScrollPane(panelToHighlight);
    openFoundPanel(panelToHighlight);
    if (scrollPane != null) {
      currentlyHighlightedPanel = panelToHighlight;
      SwingUtilities.invokeLater(() -> {
        highlightLocatorPanel(panelToHighlight, scrollPane);
      });
    }
    registerOutsideClickListener();
  }

  private void openFoundPanel(JBPanel<?> panelToHighlight) {
    Optional.ofNullable(UIUtils.findParentWithClientProperty(panelToHighlight, LOCATORS_PANEL_KEY))
      .map(parent -> UIUtils.findComponentPropertyRecursively(parent, CONTROL_CLIENT_KEY))
      .map(component -> component.getClientProperty(CONTROL_CLIENT_KEY))
      .filter(PanelControl.class::isInstance)
      .map(PanelControl.class::cast)
      .ifPresent(control -> control.togglePanel(true));
  }

  @Override
  protected void findFieldMatches(JBPanel<?> locatorsContainerPanel, String searchText) {
    String searchTextLower = searchText.toLowerCase();
    for (JBPanel<?> foundPanel : findPanelsWithProperty(locatorsContainerPanel, "locatorIdField")) {
      ConfigLabeledTextField field = (ConfigLabeledTextField) foundPanel.getClientProperty("locatorIdField");
      if (field == null) {
        continue;
      }
      String idText = field.getText();
      if (idText.toLowerCase().contains(searchTextLower)) {
        currentMatches.put(new FoundSearchResult(idText, LOCATOR_ID_LABEL), foundPanel);
      }
    }
  }

  @Override
  protected JBPanel<?> getMainPanel() {
    return entityPanel;
  }

  @Override
  protected String getResourceSearchMessage() {
    return SEARCH_LOCATOR_LABEL;
  }

  @Override
  protected String getPlaceholderMessage() {
    return "Search by Locator ID...";
  }

  public JPanel getHighlightedPanel() {
    return currentlyHighlightedPanel;
  }

  public void resetPanelHighlight() {
    currentlyHighlightedPanel = null;
  }

  private void highlightLocatorPanel(final JBPanel<?> panelToHighlight, final JBScrollPane scrollPane) {
    scrollPane.validate();
    Rectangle panelRect = new Rectangle(0, 0, panelToHighlight.getWidth(), panelToHighlight.getHeight());
    Rectangle mainViewportRect = SwingUtilities.convertRectangle(panelToHighlight, panelRect, scrollPane.getViewport());
    setScrollValue(scrollPane, mainViewportRect);
    UiPanelUtil.flashBorder(HIGHLIGHTED_BORDER, panelToHighlight, scrollPane, false);
    panelToHighlight.repaint();
  }

  private static void setScrollValue(JBScrollPane scrollPane, Rectangle mainViewportRect) {
    JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
    int scrollValue = mainViewportRect.y - 20;
    int maxScrollValue = verticalScrollBar.getMaximum() - verticalScrollBar.getVisibleAmount();
    scrollValue = Math.max(0, Math.min(scrollValue, maxScrollValue));
    verticalScrollBar.setValue(scrollValue);
  }
}
