// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.vfsListener;

import com.intellij.openapi.vfs.VirtualFile;

public record FolderChangeSubscription(VirtualFile folder, FolderChangeListener listener) {
}
