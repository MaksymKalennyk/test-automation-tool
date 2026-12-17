// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.options.FontSize;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;

public class Comment extends JTextArea {
  public Comment(String text, int rows, int columns) {
    super(text, rows, columns);
    setEditable(false);
    setFont(UIUtil.getLabelFont().deriveFont(Font.PLAIN, FontSize.X_SMALL.getSize()));
    setForeground(UIConstant.Colors.INACTIVE_COLOR);
    setLineWrap(true);
    setWrapStyleWord(true);
    setOpaque(false);
  }
}
