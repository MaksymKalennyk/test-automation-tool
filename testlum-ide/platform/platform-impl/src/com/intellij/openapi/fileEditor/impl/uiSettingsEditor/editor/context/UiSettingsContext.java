// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

public class UiSettingsContext {

  private final Project project;
  private final VirtualFile virtualFile;
  private Document uiDocument;
  private final RestoredPanelStateHolder restoredPanelStateHolder;
  private SavedXmlNodesHolder savedXmlNodesHolder;

  public UiSettingsContext(Project project, VirtualFile file) {
    this.project = project;
    this.virtualFile = file;
    this.uiDocument = FileDocumentManager.getInstance().getDocument(virtualFile);
    this.restoredPanelStateHolder = new RestoredPanelStateHolder();
    setXmlNodesContextHolder(file);
  }

  private void setXmlNodesContextHolder(VirtualFile file) {
    UiSettingsProjectLevelContext uiSettingsProjectContext = ActiveProjectHolder.getActiveProject().getService(UiSettingsProjectLevelContext.class);
    if (uiSettingsProjectContext != null) {
      this.savedXmlNodesHolder = uiSettingsProjectContext.getUiSettingsNodeContext(file.getPath())
        .orElseGet(() -> {
          SavedXmlNodesHolder newHolder = new SavedXmlNodesHolder();
          uiSettingsProjectContext.addUiSettingsNodeContext(file.getPath(), newHolder);
          return newHolder;
        });
      return;
    }
    this.savedXmlNodesHolder = new SavedXmlNodesHolder();
  }

  public Project getProject() {
    return project;
  }

  public VirtualFile getVirtualFile() {
    return virtualFile;
  }

  public Document getUiDocument() {
    return uiDocument;
  }

  public void setUiDocument(Document uiDocument) {
    this.uiDocument = uiDocument;
  }

  public RestoredPanelStateHolder getRestoredPanelStateHolder() {
    return restoredPanelStateHolder;
  }

  public SavedXmlNodesHolder getSavedXmlNodesHolder() {
    return savedXmlNodesHolder;
  }
}
