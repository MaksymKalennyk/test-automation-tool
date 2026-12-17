// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor.listener;

import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.vfs.*;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class CsvFileChangeListener {

  public static final String VARIATIONS_DIR_NAME = "variations";

  private CsvFileChangeListener() {}

  public static void register(VirtualFile file, FileEditor fileEditor,
                              Runnable fileDeletionCallback,
                              Consumer<String> fileRenamingCallback) {
    VirtualFileManager.getInstance().addVirtualFileListener(new VirtualFileAdapter() {
      @Override
      public void beforeFileDeletion(@NotNull VirtualFileEvent event) {
        if (file != null && event.getFile().equals(file)) {
          fileDeletionCallback.run();
        }
      }

      @Override
      public void beforePropertyChange(@NotNull VirtualFilePropertyEvent event) {
        executeFileNameChangingAction(event, file, fileRenamingCallback);
      }
    }, fileEditor);
  }

  private static void executeFileNameChangingAction(VirtualFilePropertyEvent event,
                                                    VirtualFile file,
                                                    Consumer<String> fileRenamingCallback) {
    if (!isNamePropertyChangedAndFilesEqual(event, file)) {
      return;
    }
    String newRelativePath = FileUtils
      .getRelativePathStartingFromDir(file, (String) event.getNewValue(), VARIATIONS_DIR_NAME);
    if (newRelativePath != null) {
      fileRenamingCallback.accept(newRelativePath);
    }
  }

  private static boolean isNamePropertyChangedAndFilesEqual(VirtualFilePropertyEvent event,
                                                            VirtualFile originalFile) {
    return VirtualFile.PROP_NAME.equals(event.getPropertyName()) &&
           originalFile != null &&
           event.getFile().equals(originalFile);
  }
}
