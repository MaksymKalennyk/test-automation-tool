// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import org.apache.commons.lang3.StringUtils;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

public class RestoredPanelStateHolder {

  private Map<UiTagSelectable, PanelStateContext> panelStateMap = new HashMap<>();
  private final Set<String> expandedBrowserAliases = new HashSet<>();
  private Point scrollPoint;

  public void toggleGeneralPanelExpandedState(UiTagSelectable tag, boolean isExpanded) {
    setStateForTagPanel(tag, isExpanded).setExpanded(isExpanded);
  }

  public void toggleConfigPanelExpandedState(UiTagSelectable tag, JPanel panel, boolean isExpanded) {
    setStateForTagPanel(tag, false);
    Set<Integer> configPanels = panelStateMap.get(tag).getExpandedConfigPanels();
    if (isExpanded) {
      configPanels.add(UiPanelUtil.findConfigPanelId(panel));
    } else {
      configPanels.remove(UiPanelUtil.findConfigPanelId(panel));
    }
  }

  private PanelStateContext setStateForTagPanel(UiTagSelectable tag, boolean isExpanded) {
    return panelStateMap.computeIfAbsent(tag, panelTag -> new PanelStateContext(isExpanded));
  }

  public boolean isExpanded(UiTagSelectable tag) {
    return isPanelExpanded(tag, state -> state.isExpanded());
  }

  public boolean isConfigPanelExpanded(UiTagSelectable tag, JPanel panel) {
    return isPanelExpanded(tag, state -> state.getExpandedConfigPanels().contains(UiPanelUtil.findConfigPanelId(panel)));
  }

  private boolean isPanelExpanded(UiTagSelectable tag, Predicate<PanelStateContext> isExpanded) {
    if (panelStateMap.isEmpty() || !panelStateMap.containsKey(tag)) {
      return false;
    }
    return isExpanded.test(panelStateMap.get(tag));
  }

  public void setBrowserExpanded(String alias, boolean isExpanded) {
    if (StringUtils.isEmpty(alias)) {
      return;
    }

    if (isExpanded) {
      expandedBrowserAliases.add(alias);
    } else {
      expandedBrowserAliases.remove(alias);
    }
  }

  public boolean isBrowserExpanded(String alias) {
    if (StringUtils.isEmpty(alias)) {
      return false;
    }
    return expandedBrowserAliases.contains(alias);
  }

  public void setScrollPoint(Point scrollPoint) {
    this.scrollPoint = scrollPoint;
  }

  public Point getScrollPoint() {
    return scrollPoint;
  }

  public void removePanelState(UiTagSelectable tag) {
    panelStateMap.remove(tag);
  }

}
