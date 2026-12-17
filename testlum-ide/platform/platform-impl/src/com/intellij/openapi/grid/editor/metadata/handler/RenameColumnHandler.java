// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor.metadata.handler;

import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.grid.editor.event.CsvColumnRenamedListener;
import com.intellij.openapi.grid.util.CsvMetadataUtil;
import com.intellij.openapi.vfs.VirtualFile;

import java.util.Objects;

public class RenameColumnHandler implements DocumentChangedActionHandler {

  @Override
  public void handle(String[] oldCols, String[] newCols, String filePath) {
    for (int i = 0; i < newCols.length; i++) {
      if (!Objects.equals(oldCols[i], newCols[i])) {
        int index = i;
        CsvMetadataUtil.executeCsvMetadataWriterAction(
          (writer, path) -> writer
            .processColumnNameChanging(filePath, index, newCols[index]), filePath);
        publishColumnRenamedEvent();
        return;
      }
    }
  }

  private void publishColumnRenamedEvent() {
    FileEditor editor = FileEditorManager.getInstance(ActiveProjectHolder.getActiveProject()).getSelectedEditor();
    if (editor == null) {
      return;
    }
    VirtualFile file = editor.getFile();
    ActiveProjectHolder.getActiveProject().getMessageBus()
      .syncPublisher(CsvColumnRenamedListener.TOPIC).columnRenamed(file);
  }
}
