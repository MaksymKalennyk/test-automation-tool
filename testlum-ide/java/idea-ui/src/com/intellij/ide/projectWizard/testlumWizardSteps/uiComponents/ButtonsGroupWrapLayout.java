// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.uiComponents;

import java.awt.*;

public class ButtonsGroupWrapLayout extends FlowLayout {

  public ButtonsGroupWrapLayout() {
    super();
  }

  public ButtonsGroupWrapLayout(int align) {
    super(align);
  }

  public ButtonsGroupWrapLayout(int align, int hgap, int vgap) {
    super(align, hgap, vgap);
  }

  @Override
  public Dimension preferredLayoutSize(Container target) {
    return layoutSize(target, true);
  }

  @Override
  public Dimension minimumLayoutSize(Container target) {
    Dimension minimum = layoutSize(target, false);
    minimum.width -= (getHgap() + 1);
    return minimum;
  }

  private Dimension layoutSize(Container target, boolean preferred) {
    synchronized (target.getTreeLock()) {
      int targetWidth = target.getWidth();

      if (targetWidth == 0) {
        targetWidth = Integer.MAX_VALUE;
      }

      Insets insets = target.getInsets();
      int maxWidth = targetWidth - (insets.left + insets.right + getHgap() * 2);
      int x = 0, y = getVgap();
      int rowHeight = 0;

      for (Component comp : target.getComponents()) {
        if (!comp.isVisible()) continue;

        Dimension d = preferred ? comp.getPreferredSize() : comp.getMinimumSize();

        if (x + d.width > maxWidth) {
          x = 0;
          y += rowHeight + getVgap();
          rowHeight = 0;
        }

        x += d.width + getHgap();
        rowHeight = Math.max(rowHeight, d.height);
      }

      y += rowHeight + getVgap();

      return new Dimension(targetWidth, y + insets.bottom);
    }
  }
}