// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor;

/**
 * This class serves as a state holder with a dirty flag for {@link XmlPreviewFileEditor}
 */
public final class XmlPreviewFileEditorState {

  private boolean isUiDirty;

  public XmlPreviewFileEditorState(boolean isUiDirty) {
    this.isUiDirty = isUiDirty;
  }

  public void markUiAsDirty() {
    isUiDirty = true;
  }

  public void clearDirtyState() {
    isUiDirty = false;
  }
  public boolean isUiDirty() {
    return isUiDirty;
  }
}
