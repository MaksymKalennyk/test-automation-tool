// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.fileWatcher.filter;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsFileUtil;
import com.intellij.openapi.fileEditor.impl.shared.constants.FolderName;
import com.intellij.openapi.vfs.VirtualFile;

public final class IntegrationsFileChangedFilter implements FileChangedFilter {

  @Override
  public boolean filter(VirtualFile file) {
    if (file == null) {
      return false;
    }
    if (!file.getName().equals(IntegrationsFileUtil.INTEGRATION_FILE_NAME)) {
      return false;
    }
    VirtualFile envFolder = file.getParent();
    if (envFolder == null) {
      return false;
    }
    VirtualFile configDirectory = envFolder.getParent();
    return configDirectory.getName().equals(FolderName.CONFIG_FOLDER_NAME);
  }

}
