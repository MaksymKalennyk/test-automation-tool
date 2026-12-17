// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.ScenarioRunEventHandler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.XmlPreviewStartBuildListener;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupManager;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.*;

public final class ListenerRegister {

  private final TestlumLogger LOG = TestlumLogger.of(ListenerRegister.class);

  public void setup(Project project, VirtualFile file, Runnable writeDomCallback, Runnable updateUiCallback, Disposable fileEditor) {
    updateUiAfterIndexingCompleted(project, updateUiCallback, fileEditor);
    IDEFocusListener.register(project, writeDomCallback, fileEditor);
    IDEThemeSwitchListener.register(project, updateUiCallback, fileEditor);
    XmlPreviewFileEditorListener.register(project, file, writeDomCallback, fileEditor);
    XmlPreviewStartBuildListener.register(project, writeDomCallback, fileEditor);
    TerminalCommandExecutionListener.register(project, writeDomCallback, fileEditor);
    TestExecutionProcessOutputListener.register(project, fileEditor);
    ScenarioRunEventHandler.register(project, writeDomCallback, fileEditor);
  }

  private void updateUiAfterIndexingCompleted(Project project, Runnable updateUiCallback, Disposable fileEditor) {
    StartupManager.getInstance(project).runWhenProjectIsInitialized(() -> {
      if (!Disposer.isDisposed(fileEditor)) {
        LOG.debug().log("Update UI after indexing run");
        new ProjectPostIndexingListener(project, updateUiCallback, fileEditor);
      }
    });
  }
}
