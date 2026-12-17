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

public class AddColumnHandler implements DocumentChangedActionHandler {

  @Override
  public void handle(String[] oldCols, String[] newCols, String filePath) {
    for (int i = 0; i < oldCols.length; i++) {
      if (!Objects.equals(oldCols[i], newCols[i])) {
        String nextColumnName = i + 1 == newCols.length ? null : newCols[i + 1];
        int index = i;
        CsvMetadataUtil.executeCsvMetadataWriterAction(
          (writer, path) -> writer
            .processColumnAdding(filePath, index, nextColumnName, true), filePath);
        Project project = ActiveProjectHolder.getActiveProject();
        Optional.ofNullable(VirtualFileManager.getInstance().findFileByNioPath(Path.of(filePath)))
            .ifPresent(csvFile -> VariationColumnNameTracker.getInstance(project)
              .onColumnInserted(csvFile, index));
        return;
      }
    }
  }

}
