// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Node;

public class NativeVarRenderer extends VarRenderer {

  @Override
  public Tag<?> getTag() {
    return TagHolder.getTags().get("nativeVar");
  }

  @Override
  protected void renderSubTag(Node newNode, XmlPreviewFileEditor fileEditor) {
    inputPanel.removeAll();
    if (TestlumNodeNamesBundle.message("node.element").equals(newNode.getNodeName())) {
      renderElement(newNode, fileEditor);
    } else {
      super.renderSubTag(newNode, fileEditor);
    }
  }
}