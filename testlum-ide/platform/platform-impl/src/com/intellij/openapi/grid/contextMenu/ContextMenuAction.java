// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.contextMenu;

import com.intellij.icons.AllIcons;

import javax.swing.*;

public enum ContextMenuAction {

  ADD_COLUMN("Add column", AllIcons.General.Add),
  REMOVE_COLUMN("Remove column", AllIcons.General.Remove),
  ADD_ROW("Add row", AllIcons.General.Add),
  REMOVE_ROW("Remove row", AllIcons.General.Remove);

  private final String label;
  private final Icon icon;

  ContextMenuAction(String label, Icon icon) {
    this.label = label;
    this.icon = icon;
  }

  public String getLabel() {
    return label;
  }

  public Icon getIcon() {
    return icon;
  }
}
