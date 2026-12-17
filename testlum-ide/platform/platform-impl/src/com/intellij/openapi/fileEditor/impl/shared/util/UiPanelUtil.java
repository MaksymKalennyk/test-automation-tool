// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.util;

import com.intellij.openapi.fileEditor.impl.shared.builder.PanelBuilder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.ui.SearchTextField;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.Centerizer;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static com.intellij.util.ui.Centerizer.TYPE.HORIZONTAL;
import static com.intellij.util.ui.Centerizer.TYPE.VERTICAL;

public class UiPanelUtil {

  public static JBScrollPane createOpaqueScrollPane(JComponent component) {
    JBScrollPane scrollPane = new JBScrollPane(component);
    scrollPane.setBorder(null);
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    return scrollPane;
  }

  public static JBPanel<?> createYAxisOpaquePanel() {
    JBPanel<?> panel = new JBPanel<>();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setOpaque(false);
    return panel;
  }

  public static JBPanel<?> createRowPanel() {
    return new PanelBuilder()
      .createXAxisPanel()
      .withOpaque(false)
      .withLeftAlignment()
      .buildPanel();
  }

  public static JBPanel<?> createRowPanel(int horizontalPadding) {
    JBPanel<?> rowPanel = createRowPanel();
    rowPanel.setBorder(JBUI.Borders.empty(horizontalPadding, 0));
    return rowPanel;
  }

  public static JBPanel<?> createContentWrapper() {
    JBPanel<?> contentWrapper = new JBPanel<>(new BorderLayout());
    contentWrapper.setOpaque(false);
    return contentWrapper;
  }

  public static JBPanel<?> createContentWrapper(int horizontalPadding, int verticalPadding) {
    JBPanel<?> panel = new JBPanel<>(new BorderLayout(horizontalPadding, verticalPadding));
    panel.setOpaque(false);
    return panel;
  }

  public static JBPanel<?> createContentWrapper(int gap, Centerizer.TYPE direction) {
    int wgap = direction == VERTICAL ? gap : 0;
    int hgap = direction == HORIZONTAL ? gap : 0;
    return createContentWrapper(hgap, wgap);
  }

  public static void enablePanel(Container container, boolean enabled) {
    container.setEnabled(enabled);
    Component[] components = container.getComponents();
    for (Component component : components) {
      if (component instanceof Container childContainer) {
        enablePanel(childContainer, enabled);
      } else {
        component.setEnabled(enabled);
      }
    }
  }

  public static SearchTextField createSearchTextField(String placeholderMessage) {
    SearchTextField searchTextField = new SearchTextField(false);
    searchTextField.getTextEditor().getEmptyText().setText(placeholderMessage);
    searchTextField.setAlignmentX(Component.LEFT_ALIGNMENT);
    int desiredHeight = 45;
    Dimension prefSize = searchTextField.getPreferredSize();
    searchTextField.setPreferredSize(new Dimension(prefSize.width, desiredHeight));
    searchTextField.setMaximumSize(new Dimension(Integer.MAX_VALUE, desiredHeight));
    searchTextField.getTextEditor().setBorder(new RoundedLineBorder(Color.GRAY, 1, 15));
    return searchTextField;
  }

  public static int findConfigPanelId(Component panel) {
    if (panel == null || panel.getParent() == null) {
      return -1;
    }
    return panel.getParent().getComponentZOrder(panel);
  }

  public static void findPanelsRecursive(Container current, String key, List<JBPanel<?>> foundPanels) {
    for (Component child : current.getComponents()) {
      if (child instanceof JBPanel<?> panel) {
        Object propertyValue = panel.getClientProperty(key);
        if (propertyValue != null) {
          foundPanels.add(panel);
        }
      }
      if (child instanceof Container childContainer) {
        findPanelsRecursive(childContainer, key, foundPanels);
      }
    }
  }
}
