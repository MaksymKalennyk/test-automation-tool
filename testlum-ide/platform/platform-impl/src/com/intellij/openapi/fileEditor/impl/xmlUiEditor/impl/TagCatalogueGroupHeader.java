// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueGroup;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.tagTree.PaletteTree;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.NamedColorUtil;
import com.intellij.util.ui.UIUtil;
import org.jetbrains.annotations.NonNls;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;

public class TagCatalogueGroupHeader extends JCheckBox {

  private PaletteTree myPaletteTree;
  private final TagCatalogueGroup tagCatalogueGroup;

  public TagCatalogueGroupHeader(final TagCatalogueGroup group) {
    tagCatalogueGroup = group;
    setText(tagCatalogueGroup.getTabName());
    setSelected(true);
    addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (myPaletteTree != null) {
          myPaletteTree.setVisible(isSelected());
        }
      }
    });

    setIcon(UIUtil.getTreeCollapsedIcon());
    setSelectedIcon(UIUtil.getTreeExpandedIcon());
    setFont(getFont().deriveFont(Font.BOLD));
    setFocusPainted(false);
    setMargin(JBUI.insets(0, 3));
    setOpaque(true);
    if (getBorder() instanceof CompoundBorder) { // from BasicLookAndFeel
      Dimension pref = getPreferredSize();
      pref.height -= 3;
      setPreferredSize(pref);
    }

    initActions();
  }

  private void initActions() {
    @NonNls InputMap inputMap = getInputMap(WHEN_FOCUSED);
    inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0, false), "moveFocusDown");
    inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0, false), "moveFocusUp");
    inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, false), "collapse");
    inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, false), "expand");

    @NonNls ActionMap actionMap = getActionMap();
    actionMap.put("collapse", new ExpandAction(false));
    actionMap.put("expand", new ExpandAction(true));
  }

  @Override public Color getBackground() {
    if (isFocusOwner()) {
      return UIUtil.getListSelectionBackground(true);
    }
    return super.getBackground();
  }

  @Override public Color getForeground() {
    if (isFocusOwner()) {
      return NamedColorUtil.getListSelectionForeground(true);
    }
    return super.getForeground();
  }

  public void setComponentList(final PaletteTree paletteTree) {
    this.myPaletteTree = paletteTree;
  }

  public PaletteTree getComponentTree() {
    return this.myPaletteTree;
  }

  public TagCatalogueGroup getGroup() {
    return tagCatalogueGroup;
  }

  private class ExpandAction extends AbstractAction {
    private final boolean expand;

    ExpandAction(boolean expand) {
      this.expand = expand;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
      if (expand == isSelected()) return;
      setSelected(expand);
      if (myPaletteTree != null) {
        myPaletteTree.setVisible(isSelected());
      }
    }
  }
}

