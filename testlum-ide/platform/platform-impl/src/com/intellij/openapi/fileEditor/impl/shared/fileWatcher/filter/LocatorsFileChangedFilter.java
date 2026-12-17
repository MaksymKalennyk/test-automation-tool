// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.fileWatcher.filter;

import com.intellij.openapi.fileEditor.impl.shared.constants.FolderName;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.vfs.VirtualFile;

public final class LocatorsFileChangedFilter implements FileChangedFilter {

  @Override
  public boolean filter(VirtualFile file) {
    if (file == null) {
      return false;
    }
    if (!file.toNioPath().getFileName().toString().endsWith(FileUtils.XML_FILE_EXTENSION)) {
      return false;
    }
    VirtualFile pageOrComponentDirectory = file.getParent();
    if (!(pageOrComponentDirectory.getName().equals(FolderName.COMPONENT_FOLDER_NAME) ||
          pageOrComponentDirectory.getName().equals(FolderName.PAGES_FOLDER_NAME))) {
      return false;
    }
    VirtualFile locatorsDirectory = pageOrComponentDirectory.getParent();
    return locatorsDirectory.getName().equals(FolderName.LOCATORS_FOLDER_NAME);
  }

}
