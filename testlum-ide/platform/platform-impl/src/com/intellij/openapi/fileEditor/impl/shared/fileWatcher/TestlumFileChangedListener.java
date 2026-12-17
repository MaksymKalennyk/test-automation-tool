// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.fileWatcher;

import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.messages.Topic;

public interface TestlumFileChangedListener {

  @Topic.ProjectLevel
  Topic<TestlumFileChangedListener> TOPIC =
    Topic.create("Testlum project file changed", TestlumFileChangedListener.class);

  void onFileChanged(FolderType folderType, VirtualFile file);

}
