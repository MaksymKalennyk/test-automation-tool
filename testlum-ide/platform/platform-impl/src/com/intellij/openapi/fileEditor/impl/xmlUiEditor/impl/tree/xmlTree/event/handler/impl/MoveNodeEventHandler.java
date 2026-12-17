// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.FileManagerHelper;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.NodeMovedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.XmlPreviewTreeEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.AbstractXmlTreeEventHandler;
import org.w3c.dom.Node;

public class MoveNodeEventHandler extends AbstractXmlTreeEventHandler {
  @Override
  public void processEvent(XmlPreviewTreeEvent event, XmlPreviewFileEditor fileEditor) {
    NodeMovedEvent moveEvent = (NodeMovedEvent) event;
    Node oldXmlNode = moveEvent.getOldNode();
    Node newXmlNode = moveEvent.getNewNode();
    FileManagerHelper.processNodeMoving(oldXmlNode, newXmlNode, fileEditor.getFile());
    fileEditor.getFileEditorState().markUiAsDirty();
  }

  @Override
  public String getCommandName() {
    return "Move Node";
  }
}
