// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.options.FontSize;

import javax.swing.*;
import java.awt.*;

public class DropdownSection extends JPanel {

  private final Component myComponent;

  private final DropdownToggleButton expandableHeader;

  public DropdownSection(String title, Component component) {
    this(title, component, FontSize.LARGE);
  }

  public DropdownSection(String title, Component component, boolean initialState) {
    this(title, component, FontSize.LARGE);
    updateContent(initialState);
  }

  public DropdownSection(String title, Component component, FontSize fontSize) {
    myComponent = component;
    setLayout(new BorderLayout());
    setOpaque(false);

    expandableHeader = new DropdownToggleButton(title, fontSize);

    add(expandableHeader, BorderLayout.NORTH);
    add(myComponent, BorderLayout.CENTER);
    updateContent(expandableHeader.isSelected());

    expandableHeader.addActionListener(e -> {
      updateContent(expandableHeader.isSelected());
      revalidate();
      getParent().validate();
    });
  }

  public void updateContent(boolean showContent) {
    expandableHeader.setSelected(showContent);
    myComponent.setVisible(showContent);
  }

  public DropdownToggleButton getExpandableHeader() {
    return expandableHeader;
  }
}