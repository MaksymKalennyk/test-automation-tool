// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.palette;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.TagLabel;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;

public class TagPaletteFactory {

  private static final int STAR_LABEL_WIDTH = 30;
  private static final int STAR_LABEL_HEIGHT = 35;
  private static final int PANEL_WIDTH = 200;
  private static final int PANEL_HEIGHT = 40;
  private static final int STAR_PANEL_RIGHT_PADDING = 20;

  private TagPaletteFactory() {
  }

  public static Component create(final DefaultMutableTreeNode uiTreeNode) {
    Tag<?> tag = (Tag<?>) uiTreeNode.getUserObject();
    JPanel panel = new JPanel(new BorderLayout());
    panel.setMaximumSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
    panel.setPreferredSize(null);

    JLabel tagLabel = createTagLabel(tag);
    JLabel starLabel = createStarLabel(uiTreeNode, tag);

    panel.add(tagLabel, BorderLayout.CENTER);
    panel.add(createStarPanel(starLabel), BorderLayout.EAST);

    return panel;
  }

  private static JLabel createTagLabel(final Tag<?> tag) {
    String tagName = UIFieldUtil.formatTagName(tag.getXmlTagName());
    Icon icon = TagHolder.getTagIcons()
      .getOrDefault(tag.getClazz().getSimpleName(), AllIcons.Actions.Star);

    return new TagLabel(tagName, icon, SwingConstants.LEFT);
  }

  private static JLabel createStarLabel(final DefaultMutableTreeNode node, final Tag<?> tag) {
    boolean isStarred = TagStarChecker.isTagStarred(node, tag);
    JLabel star = new JLabel(isStarred ? AllIcons.Actions.StarWhite2 : AllIcons.Actions.StarWhiteEmpty2);
    star.setPreferredSize(new Dimension(STAR_LABEL_WIDTH, STAR_LABEL_HEIGHT));
    return star;
  }

  private static JPanel createStarPanel(final JLabel starLabel) {
    JPanel starPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    starPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, STAR_PANEL_RIGHT_PADDING));
    starPanel.setOpaque(false);
    starPanel.add(starLabel);
    return starPanel;
  }

}
