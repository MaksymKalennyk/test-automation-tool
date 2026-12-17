// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.options.FontSize;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;

public class Label extends JLabel {
  public Label(String text, FontSize fontSize, Icon icon) {
    super(text);
    setFont(UIUtil.getLabelFont().deriveFont(Font.PLAIN, fontSize.getSize()));
    setForeground(UIUtil.getLabelForeground());
    setIcon(icon);
  }
}
