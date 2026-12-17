// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.dnd;

import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigurationsListPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

public class ReorderListener extends MouseAdapter {

  private final JComponent draggedComponent;
  private final ConfigurationsListPanel listPanel;
  private Point clickOffset;
  private Consumer<Component> swithPanelsConsumer;

  private final GhostGrassPane ghostComponent = new GhostGrassPane();
  private boolean isDragging = false;
  private static final int DRAG_THRESHOLD = 5;

  public ReorderListener(JComponent draggedComponent, ConfigurationsListPanel listPanel, Consumer<Component> switchAction) {
    this.draggedComponent = draggedComponent;
    this.listPanel = listPanel;
    this.swithPanelsConsumer = switchAction;
  }

  @Override
  public void mousePressed(MouseEvent e) {
    clickOffset = e.getPoint();
    isDragging = false;
  }

  private JLayeredPane addGhostOnPane(MouseEvent e, JRootPane rootPane) {
    JLayeredPane layeredPane = rootPane.getLayeredPane();
    Point p = SwingUtilities.convertPoint(draggedComponent, e.getPoint(), layeredPane);
    ghostComponent.setLocation(p.x - clickOffset.x, p.y - clickOffset.y);
    return layeredPane;
  }

  private void createGhostComponent() {
    BufferedImage snapshot = createSnapshot(draggedComponent);
    if (snapshot != null) {
      ghostComponent.setImage(snapshot);
      ghostComponent.setSize(new Dimension(snapshot.getWidth(), snapshot.getHeight()));
    }
  }

  @Override
  public void mouseDragged(MouseEvent e) {
    if (clickOffset == null) return;

    if (!isDragging) {
      int dx = Math.abs(e.getX() - clickOffset.x);
      int dy = Math.abs(e.getY() - clickOffset.y);
      if (dx > DRAG_THRESHOLD || dy > DRAG_THRESHOLD) {
        startDrag(e);
      } else {
        return;
      }
    }

    updateGhostPosition(e);
    calculateDropPosition(e);
  }

  private void startDrag(MouseEvent e) {
    isDragging = true;
    JRootPane rootPane = SwingUtilities.getRootPane(draggedComponent);
    if (rootPane == null) {
      return;
    }
    createGhostComponent();
    JLayeredPane layeredPane = addGhostOnPane(e, rootPane);
    layeredPane.add(ghostComponent, JLayeredPane.DRAG_LAYER);
    ghostComponent.setVisible(true);
    layeredPane.repaint();
  }

  @Override
  public void mouseReleased(MouseEvent e) {
    if (isDragging) {
      JRootPane rootPane = SwingUtilities.getRootPane(draggedComponent);
      if (rootPane != null) {
        JLayeredPane layeredPane = rootPane.getLayeredPane();
        layeredPane.remove(ghostComponent);
        layeredPane.repaint();
      }
      int targetIndex = listPanel.getDropIndex();
      listPanel.setDropIndex(-1);
      if (targetIndex != -1) {
        moveComponent(targetIndex);
      }
    }
    isDragging = false;
    clickOffset = null;
  }

  private void updateGhostPosition(MouseEvent e) {
    JRootPane rootPane = SwingUtilities.getRootPane(draggedComponent);
    if (rootPane == null) {
      return;
    }
    addGhostOnPane(e, rootPane);
    ghostComponent.repaint();
  }

  private void calculateDropPosition(MouseEvent e) {
    int bestIndex = findDropIndex(e);
    int currentIndex = getComponentIndex(listPanel, draggedComponent);
    if (bestIndex == currentIndex || bestIndex == currentIndex + 1) {
      listPanel.setDropIndex(-1);
    } else {
      listPanel.setDropIndex(bestIndex);
    }
  }

  private int findDropIndex(MouseEvent e) {
    Point p = SwingUtilities.convertPoint(draggedComponent, e.getPoint(), listPanel);
    int mouseY = p.y;
    int bestIndex = findBoundaryDropIndex(mouseY);
    if (bestIndex == -1) {
      bestIndex = findNearestInsertionIndex(mouseY);
    }
    return bestIndex;
  }

  private int findNearestInsertionIndex(int mouseY) {
    int bestIndex = -1;
    int minDistance = Integer.MAX_VALUE;
    int count = listPanel.getComponentCount();

    for (int i = 0; i < count; i++) {
      Component c = listPanel.getComponent(i);
      int centerY = c.getY() + (c.getHeight() / 2);

      int distToTop = Math.abs(mouseY - c.getY());
      if (distToTop < minDistance) {
        minDistance = distToTop;
        bestIndex = i;
      }

      if (i == count - 1) {
        int distToBottom = Math.abs(mouseY - (c.getY() + c.getHeight()));
        if (distToBottom < minDistance) {
          minDistance = distToBottom;
          bestIndex = count;
        }
      }
    }
    return bestIndex;
  }

  private int findBoundaryDropIndex(int mouseY) {
    int bestIndex = -1;
    int count = listPanel.getComponentCount();
    if (count > 0) {
      Component first = listPanel.getComponent(0);
      if (mouseY < first.getY()) {
        bestIndex = 0;
      }
      Component last = listPanel.getComponent(count - 1);
      if (mouseY > last.getY() + last.getHeight()) {
        bestIndex = count;
      }
    }
    return bestIndex;
  }

  private void moveComponent(int targetIndex) {
    int currentIndex = getComponentIndex(listPanel, draggedComponent);
    if (currentIndex == -1) {
      return;
    }
    if (targetIndex > currentIndex) {
      targetIndex--;
    }
    movePanel(targetIndex);
  }

  private void movePanel(int targetIndex) {
    swithPanelsConsumer.accept(listPanel.getComponent(targetIndex));
    listPanel.remove(draggedComponent);
    listPanel.add(draggedComponent, targetIndex);
    listPanel.revalidate();
    listPanel.repaint();
  }

  public BufferedImage createSnapshot(JComponent component) {
    int w = component.getWidth();
    int h = component.getHeight();
    if (w <= 0 || h <= 0) {
      return null;
    }
    return createBufferedImage(component, w, h);
  }

  private BufferedImage createBufferedImage(JComponent component, int w, int h) {
    BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = img.createGraphics();
    component.paint(g2);
    g2.dispose();
    return img;
  }

  private int getComponentIndex(Container parent, Component c) {
    for (int i = 0; i < parent.getComponentCount(); i++) {
      if (parent.getComponent(i) == c) {
        return i;
      }
    }
    return -1;
  }
}