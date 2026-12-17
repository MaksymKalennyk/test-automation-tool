// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.options.FontSize;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class DropdownToggleButton extends StyledToggleButton {

  public DropdownToggleButton(String title, FontSize fontSize) {
    super(title);

    setOpaque(false);
    setSelected(false);
    setBorderPainted(false);
    setContentAreaFilled(false);
    setHorizontalAlignment(LEFT);
    setFont(getFont().deriveFont(Font.PLAIN, fontSize.getSize() - 1));

    setIcon(AllIcons.General.ArrowDown);
    setSelectedIcon(AllIcons.General.ArrowUp);

    setHorizontalTextPosition(SwingConstants.LEFT);
    setIconTextGap(8);

    initActions();
  }

  private void initActions() {
    InputMap inputMap = getInputMap(WHEN_FOCUSED);
    inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0, false), "moveFocusDown");
    inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0, false), "moveFocusUp");
    inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, false), "collapse");
    inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, false), "expand");

    ActionMap actionMap = getActionMap();
    actionMap.put("collapse", new ExpandAction(false));
    actionMap.put("expand", new ExpandAction(true));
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
    }
  }
}
