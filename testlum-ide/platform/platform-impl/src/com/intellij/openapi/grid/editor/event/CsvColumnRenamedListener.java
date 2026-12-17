// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor.event;

import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.messages.Topic;

public interface CsvColumnRenamedListener {

  Topic<CsvColumnRenamedListener> TOPIC = Topic.create("CsvColumnRenamedListener", CsvColumnRenamedListener.class);

  void columnRenamed(VirtualFile virtualFile);

}
