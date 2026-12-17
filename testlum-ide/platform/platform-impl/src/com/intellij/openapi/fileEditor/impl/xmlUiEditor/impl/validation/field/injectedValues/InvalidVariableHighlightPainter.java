// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.injectedValues;

import javax.swing.text.BadLocationException;
import javax.swing.text.Highlighter;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.geom.Path2D;

public class InvalidVariableHighlightPainter implements Highlighter.HighlightPainter {

  private static final Color BG_COLOR = new Color(200, 60, 70, 50);
  private static final Color UNDERLINE_COLOR = new Color(210, 50, 60);

  @Override
  public void paint(Graphics g, int p0, int p1, Shape bounds, JTextComponent c) {
    try {
      Rectangle start = c.modelToView(p0);
      Rectangle end = c.modelToView(p1);
      if (start == null || end == null) {
        return;
      }

      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

      int x1 = start.x;
      int x2 = end.x + end.width;
      int y = start.y;
      int h = start.height;

      g2.setColor(BG_COLOR);
      g2.fillRoundRect(x1 - 1, y + 1, x2 - x1 + 2, h - 2, 4, 4);

      g2.setColor(UNDERLINE_COLOR);
      g2.setStroke(new BasicStroke(1.3f));

      int baseY = y + h - 2;
      int waveLen = 3;
      int waveHeight = 2;
      Path2D path = new Path2D.Float();
      path.moveTo(x1, baseY);
      boolean up = true;
      for (int x = x1; x <= x2; x += waveLen) {
        path.lineTo(x, up ? baseY - waveHeight : baseY);
        up = !up;
      }
      g2.draw(path);
      g2.dispose();
    } catch (BadLocationException ignored) {

    }
  }
}
