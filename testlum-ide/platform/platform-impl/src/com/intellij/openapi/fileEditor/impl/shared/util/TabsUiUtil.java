// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.util;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.fileEditor.impl.shared.ui.TabButton;
import com.intellij.ui.components.JBPanel;

import javax.swing.*;
import java.util.Enumeration;

public class TabsUiUtil {

  public static void selectButtonInGroup(ButtonGroup group, String actionCommand) {
    Enumeration<AbstractButton> buttons = group.getElements();
    while (buttons.hasMoreElements()) {
      AbstractButton button = buttons.nextElement();
      if (actionCommand.equals(button.getActionCommand())) {
        button.setSelected(true);
        return;
      }
    }
  }

  public static TabButton addTabButton(ButtonGroup group,
                                       String buttonName,
                                       JBPanel<?> tabPanel,
                                       String key,
                                       Runnable action) {
    TabButton button = new TabButton(buttonName);
    button.addActionListener(e -> {
      action.run();
      PropertiesComponent.getInstance().setValue(key, buttonName);
    });
    button.setActionCommand(buttonName);
    group.add(button);
    tabPanel.add(button);
    return button;
  }

}
