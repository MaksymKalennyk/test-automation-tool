// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.fileWatcher;

import com.intellij.openapi.fileEditor.impl.shared.fileWatcher.filter.FileChangedFilter;
import com.intellij.openapi.fileEditor.impl.shared.fileWatcher.filter.IntegrationsFileChangedFilter;
import com.intellij.openapi.fileEditor.impl.shared.fileWatcher.filter.LocatorsFileChangedFilter;
import com.intellij.openapi.fileEditor.impl.shared.fileWatcher.filter.VariationsFileChangedFilter;
import com.intellij.openapi.vfs.VirtualFile;

public enum FolderType {

  VARIATIONS(new VariationsFileChangedFilter()),
  LOCATORS(new LocatorsFileChangedFilter()),
  INTEGRATIONS(new IntegrationsFileChangedFilter());

  private final FileChangedFilter filter;

  FolderType(FileChangedFilter filter) {
    this.filter = filter;
  }

  public boolean isApplicable(VirtualFile file) {
    return filter.filter(file);
  }
}