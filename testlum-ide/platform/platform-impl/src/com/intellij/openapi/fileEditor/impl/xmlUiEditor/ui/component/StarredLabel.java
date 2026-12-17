// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.TagCatalogueWindow;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd.TagDataFlavor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.starred.StarredItemsManagerImpl;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.Set;

public class StarredLabel extends JLabel implements Transferable {
  private final Tag<?> tag;
  private TagCatalogueWindow myWindow;

  public StarredLabel(Tag<?> tag, TagCatalogueWindow window) {
    super(TagHolder.getTagIcons().getOrDefault(tag.getClazz().getSimpleName(), AllIcons.Actions.Star));
    this.tag = tag;
    this.myWindow = window;
    int size = UIConstant.STARRED_TAG_SIZE;
    setLayout(null);
    setBackground(UIConstant.Colors.BACKGROUND_COLOR);
    setOpaque(true);
    setPreferredSize(new Dimension(size, size));
    setBorder(JBUI.Borders.customLine(UIConstant.Colors.BORDER_COLOR));
    setToolTipText(UIFieldUtil.formatTagName(tag.getXmlTagName()));

    setTransferHandler(new TransferHandler("tag") {
      @Nullable
      @Override
      protected Transferable createTransferable(JComponent c) {
        return ((StarredLabel)c).getTag();
      }
    });

    addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON3) {
          tag.setStarred(false);
          Set<Tag<?>> starredTags = StarredItemsManagerImpl.getInstance().readStarredItemsFromFile();
          starredTags.remove(tag);
          StarredItemsManagerImpl.getInstance().writeStarredItems(starredTags);
          myWindow.refreshStarredTags();
        } else {
          JComponent component = (JComponent)e.getSource();
          TransferHandler handler = component.getTransferHandler();
          handler.setDragImage(UIUtils.createDragImage(component));
          handler.setDragImageOffset(new Point(-50, -50));
          UIUtils.installBlankDragCursor();
          handler.exportAsDrag(component, e, TransferHandler.COPY);
        }
      }
    });
  }

  public Tag<?> getTag() {
    return tag;
  }

  @Override
  public DataFlavor[] getTransferDataFlavors() {
    return new DataFlavor[] {TagDataFlavor.getInstance()};
  }

  @Override
  public boolean isDataFlavorSupported(DataFlavor flavor) {
    return flavor instanceof TagDataFlavor;
  }

  @NotNull
  @Override
  public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException, IOException {
    return this.getTag();
  }
}
