// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.FileManagerHelper;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.BeforeNodeRemovedEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.XmlPreviewTreeEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler.XmlTreeEventHandler;
import org.w3c.dom.Node;

public class BeforeNodeRemovedEventHandler implements XmlTreeEventHandler {
  @Override
  public void processXmlTreeEvent(XmlPreviewTreeEvent event, XmlPreviewFileEditor fileEditor) {
    commitToDocument(fileEditor);
    Node node = ((BeforeNodeRemovedEvent)event).getXmlNode();
    FileManagerHelper.processNodeRemoving(node, fileEditor.getFile());
  }

  @Override
  public String getCommandName() {
    return "Before Node Removed";
  }
}
