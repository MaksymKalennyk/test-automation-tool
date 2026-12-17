// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.XmlPreviewTreeEvent;

public interface XmlTreeEventHandler {
  void processXmlTreeEvent(XmlPreviewTreeEvent event, XmlPreviewFileEditor fileEditor);

  String getCommandName();

  default void commitToDocument(XmlPreviewFileEditor fileEditor) {
    fileEditor.writeDOMDocument();
    fileEditor.forceNextReparse();
  }
}
