// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event;

public interface XmlPreviewTreeListener<T extends XmlPreviewTreeEvent> {
  void processEvent(T event);
}
