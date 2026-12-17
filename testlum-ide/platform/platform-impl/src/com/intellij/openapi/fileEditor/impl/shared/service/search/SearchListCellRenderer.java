// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.service.search;

import com.intellij.openapi.fileEditor.impl.shared.service.dto.FoundSearchResult;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;

public class SearchListCellRenderer implements ListCellRenderer<FoundSearchResult> {
  @Override
  public Component getListCellRendererComponent(JList<? extends FoundSearchResult> list,
                                                FoundSearchResult value,
                                                int index,
                                                boolean isSelected,
                                                boolean cellHasFocus) {
    JBLabel searchResultLabel = createSearchResultLabel(value);
    JBLabel resourceTypeLabel = createResourceTypeLabel(value);
    JPanel menuItem = composeSearchMenuItem(searchResultLabel, resourceTypeLabel);
    if (isSelected) {
      applySelectedStyle(list, menuItem, searchResultLabel, resourceTypeLabel);
    } else {
      applyDefaultStyle(list, menuItem, searchResultLabel, resourceTypeLabel);
    }
    return menuItem;
  }

  private JBLabel createSearchResultLabel(FoundSearchResult value) {
    return new JBLabel(value.searchResult());
  }

  private JBLabel createResourceTypeLabel(FoundSearchResult searchResult) {
    JBLabel resourceTypeLabel = new JBLabel(searchResult.resultLabel());
    resourceTypeLabel.setForeground(UIUtil.getContextHelpForeground());
    resourceTypeLabel.setFont(UIUtil.getLabelFont(UIUtil.FontSize.SMALL));
    return resourceTypeLabel;
  }

  private JPanel composeSearchMenuItem(JBLabel searchResultLabel, JBLabel resourceTypeLabel) {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBorder(JBUI.Borders.empty(2, 5));
    panel.setOpaque(true);
    panel.add(searchResultLabel, BorderLayout.WEST);
    panel.add(resourceTypeLabel, BorderLayout.EAST);
    return panel;
  }

  private void applySelectedStyle(JList<? extends FoundSearchResult> list, JPanel panel, JBLabel searchResultLabel, JBLabel resourceTypeLabel) {
    panel.setBackground(list.getSelectionBackground());
    searchResultLabel.setForeground(list.getSelectionForeground());
    resourceTypeLabel.setForeground(list.getSelectionForeground());
  }

  private void applyDefaultStyle(JList<? extends FoundSearchResult> list, JPanel panel, JBLabel searchResultLabel, JBLabel resourceTypeLabel) {
    panel.setBackground(list.getBackground());
    searchResultLabel.setForeground(list.getForeground());
    resourceTypeLabel.setForeground(UIUtil.getContextHelpForeground());
  }
}
