// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.ui.components.JBPanel;

import java.awt.*;

public class ConfigurationsListPanel extends JBPanel<ConfigurationsListPanel> {

  private int dropIndex = -1;

  public ConfigurationsListPanel() {
    super();
  }

  public ConfigurationsListPanel(LayoutManager layout) {
    super(layout);
  }

  @Override
  protected void paintChildren(Graphics g) {
    super.paintChildren(g);
    int targetIndexToDrop = getDropIndex();
    if (targetIndexToDrop >= 0) {
      Graphics2D g2 = (Graphics2D)g.create();
      g2.setColor(UIConstant.Colors.AVAILABLE_PLACE_TO_DROP_COLOR);
      g2.setStroke(new BasicStroke(
        2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0.5f,
        new float[]{6f, 6f}, 0f
      ));
      int y = calculatePointToDrop(targetIndexToDrop);
      g2.drawLine(0, y, getWidth(), y);
      g2.dispose();
    }
  }

  private int calculatePointToDrop(int targetIndexToDrop) {
    int y = 0;
    int componentCount = getComponentCount();
    if (targetIndexToDrop >= componentCount) {
      y = calculateIndexForLastComponent(componentCount);
    } else {
      y = calculateIndexBetweenElements(targetIndexToDrop);
    }
    return y;
  }

  private int calculateIndexForLastComponent(int componentCount) {
    Component last = getComponent(componentCount - 1);
    return last.getBounds().y + last.getBounds().height;
  }

  private int calculateIndexBetweenElements(int dropIndex) {
    Component c = getComponent(dropIndex);
    int y = c.getBounds().y - 7;
    return Math.max(y, 0);
  }

  public void setDropIndex(int dropIndex) {
    this.dropIndex = dropIndex;
    repaint();
  }

  public int getDropIndex() {
    return dropIndex;
  }
}
