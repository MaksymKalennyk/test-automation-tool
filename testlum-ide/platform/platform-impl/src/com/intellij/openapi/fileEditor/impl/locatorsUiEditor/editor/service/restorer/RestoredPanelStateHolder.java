// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.restorer;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;

import javax.swing.*;
import java.awt.Point;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.LOCATORS_PANEL_KEY;
import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.LOCATORS_PANEL_VALUE;

public class RestoredPanelStateHolder {

  private final Map<Integer, Boolean> expandedConfigPanels = new HashMap<>();
  private Point scrollPoint;

  public void toggleConfigPanelExpandedState(JPanel panel, boolean isExpanded) {
    expandedConfigPanels.put(getPanelOrder(panel), isExpanded);
  }

  private int getPanelOrder(JPanel panel) {
    return Optional.ofNullable(UIUtils.findParentWithClientProperty(panel, LOCATORS_PANEL_KEY, LOCATORS_PANEL_VALUE))
      .map(locatorsListPanel -> locatorsListPanel.getComponentZOrder(panel)).orElse(-1);
  }

  public boolean isExpanded(JPanel panel) {
    int panelOrder = getPanelOrder(panel);
    if (expandedConfigPanels.containsKey(panelOrder)) {
      return expandedConfigPanels.get(panelOrder);
    }
    return false;
  }

  public void setScrollPoint(Point scrollPoint) {
    this.scrollPoint = scrollPoint;
  }

  public Point getScrollPoint() {
    return scrollPoint;
  }

}
