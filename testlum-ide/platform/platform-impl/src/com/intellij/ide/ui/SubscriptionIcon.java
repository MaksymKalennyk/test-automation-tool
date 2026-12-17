// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.ui;

import javax.swing.*;
import java.awt.*;

public final class SubscriptionIcon implements Icon {

    private final Icon target;
    private final int width;

    public SubscriptionIcon(Icon target, int width) {
      this.target = target;
      this.width = width;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
      int xOffset = (width - target.getIconWidth()) / 2;
      if (xOffset > 0) {
        target.paintIcon(c, g, x + xOffset, y);
      } else {
        target.paintIcon(c, g, x, y);
      }
    }

    @Override
    public int getIconWidth() {
      return width;
    }

    @Override
    public int getIconHeight() {
      return target.getIconHeight();
    }
}
