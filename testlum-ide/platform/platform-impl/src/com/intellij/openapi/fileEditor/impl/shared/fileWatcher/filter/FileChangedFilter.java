// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.fileWatcher.filter;

import com.intellij.openapi.vfs.VirtualFile;

/**
 * Represents a filter that determines whether a given file satisfies specific conditions.
 * Implementations of this interface define the filtering logic based on custom criteria.
 */
public interface FileChangedFilter {

  boolean filter(VirtualFile file);

}
