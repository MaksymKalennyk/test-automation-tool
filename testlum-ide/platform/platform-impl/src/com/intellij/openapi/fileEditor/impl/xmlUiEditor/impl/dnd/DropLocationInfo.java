// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd;

import javax.swing.tree.TreePath;

public class DropLocationInfo {

  private TreePath path;
  private int childIndex;

  public DropLocationInfo(TreePath path, int childIndex){
    this.path = path;
    this.childIndex = childIndex;
  }

  public TreePath getPath() {
    return path;
  }

  public void setPath(TreePath path) {
    this.path = path;
  }

  public int getChildIndex() {
    return childIndex;
  }

  public void setChildIndex(int childIndex) {
    this.childIndex = childIndex;
  }
}
