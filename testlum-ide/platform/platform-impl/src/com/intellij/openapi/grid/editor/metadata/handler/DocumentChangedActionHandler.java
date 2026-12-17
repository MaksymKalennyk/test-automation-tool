// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor.metadata.handler;

public interface DocumentChangedActionHandler {

  void handle(String[] oldCols, String[] newCols, String filePath);

}
