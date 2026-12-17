// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import java.awt.*;

public class ResizableCardLayout extends CardLayout {

  @Override
  public Dimension preferredLayoutSize(Container parent) {
    Component tab = getVisibleTab(parent);
    if (tab != null) {
      Insets insets = parent.getInsets();
      Dimension pref = tab.getPreferredSize();
      return new Dimension(
        insets.left + pref.width + insets.right,
        insets.top + pref.height + insets.bottom);
    }
    return super.preferredLayoutSize(parent);
  }

  private Component getVisibleTab(Container parent) {
    for (Component comp : parent.getComponents()) {
      if (comp.isVisible()) {
        return comp;
      }
    }
    return null;
  }
}
