// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.vfsListener;

import com.intellij.openapi.vfs.VirtualFile;

/**
 * Listener interface for receiving notifications about changes in folder structures and their contents.
 */
public interface FolderChangeListener {

  /**
   * Notifies all registered listeners about changes in the project folder structure
   * if the event represents a file copy, creation, deletion, or property change.
   */
  default void onFolderStructureChanged() {}

  default void onCreated(VirtualFile file) {}

  default void onDeleted(String path, boolean isDirectory) {}

  default void onRenamed(VirtualFile file, String oldName, String newName) {}

  default void onMoved(VirtualFile file, VirtualFile oldParent, VirtualFile newParent) {}

}
