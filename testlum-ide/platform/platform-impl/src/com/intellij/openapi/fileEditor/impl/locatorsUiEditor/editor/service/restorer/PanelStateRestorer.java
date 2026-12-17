// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.restorer;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.ui.components.ActionLink;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Optional;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.*;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.SPECIFIC_LOCATOR_PANEL_VALUE;

public class PanelStateRestorer {

  public static void restorePanelFocus(JBScrollPane scrollPane, RestoredPanelStateHolder stateHolder) {
    if (stateHolder.getScrollPoint() != null) {
      if (SwingUtilities.isEventDispatchThread()) {
        restoreFocus(scrollPane, stateHolder);
      } else {
        SwingUtilities.invokeLater(() -> restoreFocus(scrollPane, stateHolder));
      }
    }
  }

  private static void restoreFocus(JBScrollPane scrollPane, RestoredPanelStateHolder stateHolder) {
    scrollPane.getViewport().setViewPosition(stateHolder.getScrollPoint());
  }

  public static void savePanelFocusState(JScrollPane scrollPane, RestoredPanelStateHolder stateHolder) {
    Point scrollPosition = scrollPane.getViewport().getViewPosition();
    stateHolder.setScrollPoint(scrollPosition);
  }

  public static void expandConfigPanels(JBPanel<?> locatorsListPanel, RestoredPanelStateHolder holder) {
    UIUtils.findComponentsWithProperty(locatorsListPanel, LOCATORS_PANEL_KEY, SPECIFIC_LOCATOR_PANEL_VALUE)
        .forEach(locatorPanel -> {
          if (locatorPanel instanceof JBPanel<?> locatorJPanel) {
            boolean expanded = holder.isExpanded(locatorJPanel);
            if (expanded) {
              expandPanel(locatorJPanel);
            }
          }
        });
  }

  private static void expandPanel(JPanel panel) {
    Optional.ofNullable(UIUtils.findComponentWithClientProperty(panel, ACTION_LINK_TYPE, TOGGLE_ACTION_LINK_VALUE))
      .ifPresent(link -> {
        if (link instanceof ActionLink actionLink) {
          Action action = actionLink.getAction();
          action.actionPerformed(new ActionEvent(link, ActionEvent.ACTION_PERFORMED, null));
        }
      });
  }

  public static Consumer<Boolean> getConfigPanelStateAction(JBPanel<?> expandedPanel, RestoredPanelStateHolder stateHolder) {
    return newExpandedState -> stateHolder.toggleConfigPanelExpandedState(expandedPanel, newExpandedState);
  }
}
