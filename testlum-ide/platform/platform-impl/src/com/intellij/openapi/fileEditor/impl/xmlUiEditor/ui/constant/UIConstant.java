// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.ui.JBColor;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;

import java.awt.*;

public interface UIConstant {
  int LABEL_X = 12;
  int LABEL_Y = -4;
  int LABEL_HEIGHT = 17;
  int FIELD_WIDTH = 200;
  int FIELD_HEIGHT = 28;
  int TEXT_AREA_HEIGHT = 100;
  int CHECKBOX_HEIGHT = 10;
  int XML_NODE_WIDTH = 264;
  int XML_NODE_HEIGHT = 62;
  int XML_NODE_HEIGHT_PADDING = 10;
  int XML_NODE_GAP = 8;
  int XML_NODE_RADIUS = 16;
  int XML_NODE_X = 10;
  double XML_NODE_WIDTH_RATIO = 0.85;
  int MARGIN_OF_NODE_LEVEL_IN_TREE = 20;
  int COMMENT_ROWS = 2;
  int COMMENT_COLUMNS = 24;
  int STARRED_TAG_SIZE = 50;
  int ATTRIBUTE_FIELD_HEIGHT = 36;
  int PRIMARY_STROKE_WIDTH = 3;
  int COMMON_STROKE_WIDTH = 2;
  int PALETTE_DND_LABEL_HEIGHT = 30;
  int PALETTE_DND_LABEL_WIDTH = 115;
  int WIZARD_FIELD_HEIGHT = 50;


  interface Layout {
    LayoutManager VERTICAL_LAYOUT = new VerticalFlowLayout(14, 20);
  }

  interface Colors {
    Color SUCCESS = JBColor.namedColor("XmlPreviewTree.successStep", JBUI.CurrentTheme.IconBadge.SUCCESS);
    Color FAILURE = JBColor.namedColor("XmlPreviewTree.failureStep", JBUI.CurrentTheme.IconBadge.ERROR);
    Color SKIPPED = JBColor.namedColor("XmlPreviewTree.skippedStep", JBUI.CurrentTheme.IconBadge.WARNING);
    Color PRIMARY_COLOR = JBColor.namedColor("XmlPreviewTree.primaryColor", JBUI.CurrentTheme.Tree.BACKGROUND);
    Color INACTIVE_COLOR = JBColor.namedColor("Testlum.inactiveColor", UIUtil.getLabelForeground());
    Color BORDER_COLOR = JBColor.namedColor("Testlum.border", JBUI.CurrentTheme.TabbedPane.HOVER_COLOR);
    Color SECONDARY_BACKGROUND_COLOR = JBColor.namedColor("Testlum.secondaryBackgroundColor", BORDER_COLOR);
    Color BACKGROUND_COLOR = UIUtil.SIDE_PANEL_BACKGROUND;
    Color AVAILABLE_PLACE_TO_DROP_COLOR = new JBColor(new Color(46, 255, 31), new Color(46, 255, 31));
  }
}
