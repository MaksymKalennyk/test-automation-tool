// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.tagTree.PaletteTree;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;

public class TagCatalogueContentWindow extends JPanel implements Scrollable {
  public TagCatalogueContentWindow() {
    setLayout(new TagCatalogueLayoutManager());
  }

  @Override
  public Dimension getPreferredScrollableViewportSize() {
    return getPreferredSize();
  }

  @Override
  public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
    return 20;
  }

  @Override
  public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
    return 100;
  }

  @Override
  public boolean getScrollableTracksViewportWidth() {
    return true;
  }

  @Override
  public boolean getScrollableTracksViewportHeight() {
    return false;
  }

  private static class TagCatalogueLayoutManager implements LayoutManager {

    @Override
    public void addLayoutComponent(String name, Component comp) {
    }

    @Override
    public void layoutContainer(Container parent) {
      int width = parent.getWidth();

      int height = 0;
      for(Component c: parent.getComponents()) {
        if (c instanceof TagCatalogueGroupHeader groupHeader) {
          groupHeader.setLocation(0, height);
          if (groupHeader.isVisible()) {
            groupHeader.setSize(width, groupHeader.getPreferredSize().height);
            height += groupHeader.getPreferredSize().height;
          }
          else {
            groupHeader.setSize(0, 0);
          }
          if (groupHeader.isSelected() || !groupHeader.isVisible()) {
            PaletteTree componentList = groupHeader.getComponentTree();
            componentList.setSize(width, componentList.getPreferredSize().height);
            componentList.setLocation(0, height);
            height += componentList.getHeight();
          }
        }
      }
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
      return JBUI.emptySize();
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
      int height = 0;
      for(Component c: parent.getComponents()) {
        if (c instanceof TagCatalogueGroupHeader groupHeader) {
          height += groupHeader.getHeight();
          if (groupHeader.isSelected()) {
            height += groupHeader.getComponentTree().getPreferredHeight();
          }
        }
      }
      return new Dimension(10 /* not used - tracks viewports width*/, height);
    }

    @Override
    public void removeLayoutComponent(Component comp) {
    }
  }
}

