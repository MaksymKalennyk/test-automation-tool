// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import org.w3c.dom.Node;


public interface ContextAwareSuggestionProvider {

  void init(XmlPreviewFileEditor fileEditor, Node xmlNode);

}
