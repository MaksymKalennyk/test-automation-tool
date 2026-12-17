// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout;

import javax.swing.JPanel;
import javax.swing.JViewport;
import java.awt.*;

/**
 * LayoutManager to repeat behavior of {@link FlowLayout} vertically
 */
public class VerticalFlowLayout implements LayoutManager {
  private final int hgap;
  private final int vgap;

  public VerticalFlowLayout() {
    this(5, 5);
  }

  public VerticalFlowLayout(int gap) {
    this(gap, gap);
  }

  public VerticalFlowLayout(int hgap, int vgap) {
    this.hgap = hgap;
    this.vgap = vgap;
  }

  @Override
  public void addLayoutComponent(String name, Component comp) {
  }

  @Override
  public void removeLayoutComponent(Component comp) {
  }

  /**
   * Returns the total height needed to display all visible components.
   *
   * Each visible component occupies: preferredHeight + 2 * vgap
   *
   *   [  vgap  ]   ← spacing above the component (basisY start)
   *   [ 200px  ]   ← component preferred height
   *   [  vgap  ]   ← spacing below the component (included in setBounds height)
   *
   * The vgap appears twice per component because layoutContainer adds vgap
   * both inside the component height (setBounds) and before the next component (basisY).
   *
   * NOTE: we compute this from preferredSize of each component, not from their
   * actual getY()/getHeight(). Swing calls preferredLayoutSize BEFORE layoutContainer,
   * so getY()/getHeight() would still hold values from the previous layout pass —
   * causing the scroll pane to receive a stale height and cut off content after
   * expand/collapse.
   */
  @Override
  public Dimension preferredLayoutSize(Container parent) {
    int height = 0;
    for (Component c : parent.getComponents()) {
      if (c.isVisible()) {
        height += c.getPreferredSize().height + 2 * vgap;
      }
    }
    return new Dimension(150, height);
  }

  @Override
  public Dimension minimumLayoutSize(Container parent) {
    return new Dimension(50, 100);
  }

  @Override
  public void layoutContainer(Container parent) {
    Component[] components = parent.getComponents();
    int width = parent.getWidth();
    for (int i = 0; i < components.length; i++) {
      Component curComponent = components[i];
      int basisY = vgap;
      if (i > 0) {
        Component prevComp = components[i - 1];
        basisY += prevComp.isVisible() ? prevComp.getY() + prevComp.getHeight() : prevComp.getY() - vgap;
        basisY -= removeSparePaddingForPanel(parent, curComponent);
      }
      curComponent.setBounds(hgap, basisY, curComponent.isVisible() ? width - 2 * hgap : 0, curComponent.isVisible() ? (int) curComponent.getPreferredSize().getHeight() + vgap : 0);
    }
  }

  private int removeSparePaddingForPanel(Container parentPanel, Component component) {
    if (parentPanel.getParent() instanceof JViewport && component instanceof JPanel p) {
      if (p.getComponentCount() == 1) {
        return vgap;
      }
    }
    return 0;
  }
}
