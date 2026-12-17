// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ui.imageMask.ui;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.JBColor;
import com.intellij.util.IconUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.List;

import static com.intellij.ui.imageMask.util.ImageMaskConstants.NEW_RECTANGLE_COLOR;
import static com.intellij.ui.imageMask.util.ImageMaskConstants.RECTANGLE_COLOR;

public class ZoomableMaskPanel extends JPanel {

  private static final int DELETE_BTN_SIZE = 32;
  private static final int DELETE_BTN_OFFSET = DELETE_BTN_SIZE / 2;
  private static final int UNDO_STACK_MAX_CAPACITY = 20;
  private static final Color DELETE_BTN_BG_COLOR = new JBColor(Color.BLACK, Color.BLACK);
  private final Icon DELETE_BTN_ICON = IconUtil.colorize(AllIcons.Testlum.Icons.Trash, Color.WHITE);
  private final BufferedImage image;
  private final DialogWrapper dialog;
  private final List<Rectangle> masks = new ArrayList<>();

  private Rectangle currentDragRect = null;
  private Point startPointImg = null;
  private double scale = 1.0;

  private Deque<Rectangle> undoStack = new ArrayDeque<>(UNDO_STACK_MAX_CAPACITY);
  private Deque<Rectangle> redoStack = new ArrayDeque<>(UNDO_STACK_MAX_CAPACITY);

  public ZoomableMaskPanel(BufferedImage image, DialogWrapper dialog) {
    this.image = image;
    this.dialog = dialog;
    updateSize();
    setMouseListeners();
  }

  private void setMouseListeners() {
    addZoomListener();
    MouseAdapter mouseHandler = new DrawMaskRectangleMouseListener();
    addMouseListener(mouseHandler);
    addMouseMotionListener(mouseHandler);
  }

  private void addZoomListener() {
    addMouseWheelListener(e -> {
      if (e.isControlDown()) {
        updateScale(e);
      } else {
        getParent().dispatchEvent(e);
      }
    });
  }

  private void updateScale(MouseWheelEvent e) {
    double delta = 0.1 * -e.getPreciseWheelRotation();
    scale = Math.max(0.1, Math.min(5.0, scale + delta));
    updateSize();
    revalidate();
    repaint();
  }

  private void updateSize() {
    int w = (int) (image.getWidth() * scale);
    int h = (int) (image.getHeight() * scale);
    setPreferredSize(new Dimension(w + DELETE_BTN_SIZE, h + DELETE_BTN_SIZE));
  }

  private int imageToScreen(int imageCoord) {
    return (int) (imageCoord * scale);
  }

  public List<Rectangle> getMasks() {
    return masks;
  }

  public void setMasks(List<Rectangle> loadedMasks) {
    this.masks.clear();
    this.masks.addAll(loadedMasks);
    repaint();
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;
    drawImage(g2d);
    drawMaskRectangles(g2d);
  }

  private void drawMaskRectangles(Graphics2D g2d) {
    for (Rectangle r : masks) {
      drawScaledRect(g2d, r, JBColor.RED, RECTANGLE_COLOR, true);
    }
    if (currentDragRect != null) {
      drawScaledRect(g2d, currentDragRect, JBColor.GREEN, NEW_RECTANGLE_COLOR, false);
    }
  }

  private void drawImage(Graphics2D g2d) {
    if (image != null) {
      int w = (int) (image.getWidth() * scale);
      int h = (int) (image.getHeight() * scale);
      g2d.drawImage(image, DELETE_BTN_OFFSET, DELETE_BTN_OFFSET, w, h, null);
    }
    g2d.setStroke(new BasicStroke(2));
  }

  private void drawScaledRect(Graphics2D g2, Rectangle r, Color border, Color fill, boolean showDeleteButton) {
    int x = imageToScreen(r.x) + DELETE_BTN_OFFSET;
    int y = imageToScreen(r.y) + DELETE_BTN_OFFSET;
    int w = imageToScreen(r.width);
    int h = imageToScreen(r.height);

    g2.setColor(fill);
    g2.fillRect(x, y, w, h);
    g2.setColor(border);
    g2.drawRect(x, y, w, h);

    if (showDeleteButton) {
      showDeleteButton(g2, x, w, y);
    }
  }

  private void showDeleteButton(Graphics2D g2, int x, int w, int y) {
    int btnX = (x + w) - DELETE_BTN_OFFSET;
    int btnY = y - DELETE_BTN_OFFSET;

    g2.setColor(DELETE_BTN_BG_COLOR);
    g2.fillRoundRect(btnX, btnY, DELETE_BTN_SIZE, DELETE_BTN_SIZE, 8, 8);

    int iconX = btnX + (DELETE_BTN_SIZE - DELETE_BTN_ICON.getIconWidth()) / 2;
    int iconY = btnY + (DELETE_BTN_SIZE - DELETE_BTN_ICON.getIconHeight()) / 2;
    DELETE_BTN_ICON.paintIcon(this, g2, iconX, iconY);
  }

  public void undoAction() {
    buttonAction(MaskActionType.UNDO, undoStack);
  }

  public void redoAction() {
    buttonAction(MaskActionType.REDO, redoStack);
  }

  private void buttonAction(MaskActionType type, Deque<Rectangle> stack) {
    if (stack.isEmpty()) {
      return;
    }
    Rectangle lastAction = stack.pop();
    if (masks.contains(lastAction)) {
      masks.remove(lastAction);
    } else {
      masks.add(lastAction);
    }
    typePostAction(type, lastAction);
    repaint();
  }

  private void typePostAction(MaskActionType type, Rectangle lastAction) {
    if (type == MaskActionType.UNDO) {
      addMaskToRedoQueue(lastAction);
    } else {
      addMaskToUndoQueue(lastAction);
    }
  }

  private void addMaskToUndoQueue(Rectangle mask) {
    if (undoStack.size() >= UNDO_STACK_MAX_CAPACITY) {
      undoStack.removeLast();
    }
    undoStack.push(mask);
    dialog.repaint();
  }

  private void addMaskToRedoQueue(Rectangle mask) {
    if (redoStack.size() >= UNDO_STACK_MAX_CAPACITY) {
      redoStack.removeLast();
    }
    redoStack.push(mask);
    dialog.repaint();
  }

  public boolean isUndoAllowed() {
    return !undoStack.isEmpty();
  }

  public boolean isRedoAllowed() {
    return !redoStack.isEmpty();
  }

  private void clearRedoHistory() {
    redoStack.clear();
  }

  private enum MaskActionType {
    UNDO, REDO
  }

  private class DrawMaskRectangleMouseListener extends MouseAdapter {

    @Override
    public void mousePressed(MouseEvent e) {
      if (checkDeleteButtonClick(e)) {
        return;
      }
      int imgX = screenToImage(e.getX());
      int imgY = screenToImage(e.getY());
      initNewMaskRectangle(imgX, imgY);
    }

    private boolean checkDeleteButtonClick(MouseEvent e) {
      for (int i = masks.size() - 1; i >= 0; i--) {
        Rectangle mask = masks.get(i);
        Rectangle deleteButtonArea = getDeleteButtonArea(mask);
        if (deleteButtonArea.contains(e.getPoint())) {
          Rectangle deletedMask = masks.remove(i);
          addMaskToUndoQueue(deletedMask);
          clearRedoHistory();
          repaint();
          return true;
        }
      }
      return false;
    }

    private Rectangle getDeleteButtonArea(Rectangle r) {
      int rectX = imageToScreen(r.x) + DELETE_BTN_OFFSET;
      int rectY = imageToScreen(r.y) + DELETE_BTN_OFFSET;
      int rectW = imageToScreen(r.width);

      int btnX = (rectX + rectW) - DELETE_BTN_OFFSET;
      int btnY = rectY - DELETE_BTN_OFFSET;

      return new Rectangle(btnX, btnY, DELETE_BTN_SIZE, DELETE_BTN_SIZE);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
      if (startPointImg != null) {
        drawRectangle(e);
        repaint();
      }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
      if (currentDragRect != null && currentDragRect.width > 2 && currentDragRect.height > 2) {
        Rectangle newMaskArea = new Rectangle(currentDragRect);
        masks.add(newMaskArea);
        addMaskToUndoQueue(newMaskArea);
        clearRedoHistory();
      }
      currentDragRect = null;
      startPointImg = null;
      repaint();
    }

    private void initNewMaskRectangle(int imgX, int imgY) {
      if (imgX >= -DELETE_BTN_OFFSET && imgY >= -DELETE_BTN_OFFSET) {
        startPointImg = new Point(imgX, imgY);
        currentDragRect = new Rectangle(imgX, imgY, 0, 0);
        repaint();
      }
    }

    private void drawRectangle(MouseEvent e) {
      int currImgX = screenToImage(e.getX());
      int currImgY = screenToImage(e.getY());
      int x = Math.min(startPointImg.x, currImgX);
      int y = Math.min(startPointImg.y, currImgY);
      int w = Math.abs(currImgX - startPointImg.x);
      int h = Math.abs(currImgY - startPointImg.y);
      currentDragRect.setBounds(x, y, w, h);
    }

    private int screenToImage(int screenCoord) {
      return (int) ((screenCoord - DELETE_BTN_OFFSET) / scale);
    }
  }
}