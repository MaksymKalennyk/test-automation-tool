// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.FileManagerHelper;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeAddedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.XmlPreviewTreeEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.AbstractXmlTreeEventHandler;
import org.w3c.dom.Node;


public class AddNodeEventHandler extends AbstractXmlTreeEventHandler {
  @Override
  public void processEvent(XmlPreviewTreeEvent event, XmlPreviewFileEditor fileEditor) {
    Node node = ((NodeAddedEvent)event).getAddedNode();
    FileManagerHelper.processNodeAdding(node, fileEditor.getFile());
    fileEditor.getXmlTree().recollectExpandedStates();
    fileEditor.getFileEditorState().markUiAsDirty();
  }

  @Override
  public String getCommandName() {
    return "Add Node";
  }
}
