// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor.metadata.handler;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.grid.editor.listener.VariationColumnNameTracker;
import com.intellij.openapi.grid.util.CsvMetadataUtil;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFileManager;

import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

public class RemoveColumnHandler implements DocumentChangedActionHandler {

  @Override
  public void handle(String[] oldCols, String[] newCols, String filePath) {
    for (int i = 0; i < newCols.length; i++) {
      if (!Objects.equals(oldCols[i], newCols[i])) {
        executeColumnNodeRemoving(filePath, i);
        return;
      }
    }
    executeColumnNodeRemoving(filePath, newCols.length);
  }

  private void executeColumnNodeRemoving(String filePath, int columnIdx) {
    CsvMetadataUtil.executeCsvMetadataWriterAction(
      (writer, path) -> writer
        .processColumnRemoving(filePath, columnIdx), filePath);
    Project project = ActiveProjectHolder.getActiveProject();
    Optional.ofNullable(VirtualFileManager.getInstance().findFileByNioPath(Path.of(filePath)))
      .ifPresent(csvFile -> VariationColumnNameTracker.getInstance(project)
        .onColumnDeleted(csvFile, columnIdx));
  }
}
