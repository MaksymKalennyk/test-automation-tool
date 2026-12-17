// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.fileWatcher.filter;

import com.intellij.openapi.fileEditor.impl.shared.constants.FolderName;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variation.DataFilesCollector;
import com.intellij.openapi.vfs.VirtualFile;

public final class VariationsFileChangedFilter implements FileChangedFilter {

  @Override
  public boolean filter(VirtualFile file) {
    if (file == null) {
      return false;
    }
    if (!DataFilesCollector.isCSVFile(file.toNioPath())) {
      return false;
    }
    VirtualFile variationsDirectory = file.getParent();
    if (!variationsDirectory.getName().equals(FolderName.VARIATIONS_FOLDER_NAME)) {
      return false;
    }
    VirtualFile dataDirectory = variationsDirectory.getParent();
    return dataDirectory.getName().equals(FolderName.DATA_FOLDER_NAME);
  }

}
