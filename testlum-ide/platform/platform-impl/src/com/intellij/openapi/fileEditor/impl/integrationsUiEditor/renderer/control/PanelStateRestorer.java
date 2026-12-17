// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigurationsListPanel;
import com.intellij.openapi.fileEditor.impl.shared.ui.TabButton;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.INTEGRATION_PANEL_TYPE_KEY;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil.findGeneralIntegrationPanelByProperty;

public class PanelStateRestorer {

  public static void restorePanelFocus(JBScrollPane scrollPane, RestoredPanelStateHolder stateHolder) {
    if (stateHolder.getScrollPoint() != null) {
      SwingUtilities.invokeLater(() -> {
        scrollPane.getViewport().setViewPosition(stateHolder.getScrollPoint());
      });
    }
  }

  public static void savePanelFocusState(JScrollPane scrollPane, RestoredPanelStateHolder stateHolder) {
    Point scrollPosition = scrollPane.getViewport().getViewPosition();
    stateHolder.setScrollPoint(scrollPosition);
  }

  public static void restoreExpandedPanelState(JPanel listPanel, RestoredPanelStateHolder stateHolder) {
    Arrays.stream(listPanel.getComponents())
      .filter(JBPanel.class::isInstance)
      .map(JBPanel.class::cast)
      .forEach(jbPanel -> restoreStateForIntegrationPanel(stateHolder, jbPanel));
  }

  public static void restoreUiConfigPanels(JPanel listPanel, RestoredPanelStateHolder stateHolder) {
    Arrays.stream(listPanel.getComponents())
      .filter(TabButton.class::isInstance)
      .map(TabButton.class::cast)
      .forEach(tabButton -> restoreStateForUiConfigPanel(stateHolder, tabButton));
  }

  private static void restoreStateForIntegrationPanel(RestoredPanelStateHolder stateHolder, JBPanel<?> jbPanel) {
    Optional.ofNullable(fetchTagFromPanelProperty(jbPanel)).ifPresent(type -> {
      restoreStateForPanel(stateHolder.isExpanded(type), jbPanel);
      expandConfigPanels(type, jbPanel, stateHolder);
    });
  }

  private static void restoreStateForUiConfigPanel(RestoredPanelStateHolder stateHolder, TabButton tabButton) {
    Optional.ofNullable(fetchUiTagFromTabButton(tabButton)).ifPresent(type -> {
      tabButton.setSelected(stateHolder.isExpanded(type));
      restoreStateForPanel(stateHolder.isExpanded(type), tabButton);
      expandConfigPanels(type, tabButton, stateHolder);
    });
  }

  private static UiTagSelectable fetchTagFromPanelProperty(JComponent component) {
    Object typeProperty = component.getClientProperty(INTEGRATION_PANEL_TYPE_KEY);
    if (typeProperty instanceof UiTagSelectable type) {
      return type;
    }
    return null;
  }

  private static UiTagSelectable fetchUiTagFromTabButton(TabButton tabButton) {
    Object typeProperty = tabButton.getClientProperty("UiSettings.Tab");
    if (typeProperty instanceof UiTagSelectable type) {
      return type;
    }
    return null;
  }

  private static void expandConfigPanels(UiTagSelectable tag, JComponent component, RestoredPanelStateHolder holder) {
    findGeneralIntegrationPanelByProperty(component).stream()
      .filter(JBPanel.class::isInstance)
      .map(JBPanel.class::cast)
      .forEach(panel -> restoreStateForPanel(holder.isConfigPanelExpanded(tag, panel), panel));
  }

  private static void restoreStateForPanel(boolean isExpanded, JComponent panel) {
      UiPanelUtil.toggleGeneralPanel(panel, isExpanded);
  }

  public static Consumer<Boolean> getGeneralPanelStateAction(UiTagSelectable tag, RestoredPanelStateHolder stateHolder) {
    return newExpandedState -> stateHolder.toggleGeneralPanelExpandedState(tag, newExpandedState);
  }

  public static Consumer<Boolean> getConfigPanelStateAction(JBPanel<?> expandedPanel, UiTagSelectable tag, RestoredPanelStateHolder stateHolder) {
    return newExpandedState -> stateHolder.toggleConfigPanelExpandedState(tag, (JPanel)expandedPanel.getParent(), newExpandedState);
  }
}
