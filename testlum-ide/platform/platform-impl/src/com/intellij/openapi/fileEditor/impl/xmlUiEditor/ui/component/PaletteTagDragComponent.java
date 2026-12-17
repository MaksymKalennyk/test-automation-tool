// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd.TagDataFlavor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.tagTree.PaletteTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.TagConstant;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.options.FontSize;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;

/**
 * PaletteTagDragComponent is responsible for creating UI model while performing drag-n-drop.
 * Used instead of {@link Tag} that was used before in {@link PaletteTree}
 * Solved the problem, that {@link Tag} is a base class and UI logic has to be separated.
 */
public class PaletteTagDragComponent extends JLabel implements Transferable {

  private Tag<?> tag;

  public PaletteTagDragComponent(Tag<?> tag, Icon icon) {
    super(icon, LEFT);
    this.tag = tag;
    setSize(new Dimension(UIConstant.PALETTE_DND_LABEL_WIDTH, UIConstant.PALETTE_DND_LABEL_HEIGHT));
    setBackground(UIConstant.Colors.BACKGROUND_COLOR);
    setBorder(JBUI.Borders.customLine(UIConstant.Colors.BORDER_COLOR));
    setOpaque(true);
  }

  @Override
  protected void paintComponent(Graphics g) {
    g.setFont(new Font(g.getFont().getName(), Font.PLAIN, FontSize.XX_SMALL.getSize()));
    setText(getFormattedTagName());
    super.paintComponent(g);
  }

  private String getFormattedTagName(){
    String formattedTagName = String.join(" ", tag.getXmlTagName().split(TagConstant.TAG_NAME_SPLIT_REGEX));
    return StringUtil.capitalize(formattedTagName);
  }

  public Tag<?> getTag(){
    return this.tag;
  }

  @Override
  public DataFlavor[] getTransferDataFlavors() {
    return new DataFlavor[] {TagDataFlavor.getInstance()};
  }

  @Override
  public boolean isDataFlavorSupported(DataFlavor flavor) {
    return flavor instanceof TagDataFlavor;
  }

  @Override
  public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException, IOException {
    return getTag();
  }
}
