// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.FileEditorManagerEvent;
import com.intellij.openapi.fileEditor.FileEditorManagerListener;
import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.messages.MessageBusConnection;

/**
 * Handler which processes {@code FileEditorManagerEvent} events,
 * namely when another file (scenario.xml or any other opened text file)
 * selected among file editor opened tabs
 * or tabs between Text Editor and UI Editor are switched
 */
public class XmlPreviewFileEditorListener implements FileEditorManagerListener {

  private final TestlumLogger LOG = TestlumLogger.of(XmlPreviewFileEditorListener.class);
  private final VirtualFile virtualFile;
  private final Runnable callback;

  private XmlPreviewFileEditorListener(VirtualFile virtualFile, Runnable callback) {
    this.virtualFile = virtualFile;
    this.callback = callback;
  }

  @Override
  public void selectionChanged(FileEditorManagerEvent event) {
    // ignore event if tabs were switched in scope of one virtual file, Text Editor -> UI Editor or vice versa
    // file update is handled in scope of XmlPreviewFileEditor#selectNotify/deselectNotify
    LOG.debug()
      .with("filePath", virtualFile.getPath())
      .log("XmlPreviewFileEditorListener run: selectionChanged");
    if (event.getOldFile() != null && event.getOldFile().equals(event.getNewFile())) {
      LOG.debug().log("XmlPreviewFileEditorListener run: selectionChanged, but oldFile and newFile are equal");
      return;
    }

    // run callback only in case when event is fired for virtual file to avoid
    // invocation duplication when event is fired for other virtual files
    if (event.getOldFile() != null && event.getOldFile().equals(virtualFile)) {
      callback.run();
    } else {
      LOG.debug().log("XmlPreviewFileEditorListener run: selectionChanged, but oldFile is not equal to virtualFile");
    }
  }

  public static void register(Project project, VirtualFile targetFile, Runnable callback, Disposable parentDisposable) {
    MessageBusConnection connection = project.getMessageBus().connect(parentDisposable);
    connection.subscribe(FILE_EDITOR_MANAGER, new XmlPreviewFileEditorListener(targetFile, callback));
  }
}
