// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.context;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.restorer.RestoredPanelStateHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

public class LocatorsEditorContext {

  private final Project project;
  private final VirtualFile virtualFile;
  private Document uiDocument;
  private final RestoredPanelStateHolder restoredPanelStateHolder;

  public LocatorsEditorContext(Project project, VirtualFile virtualFile) {
    this.project = project;
    this.virtualFile = virtualFile;
    this.restoredPanelStateHolder = new RestoredPanelStateHolder();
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

  public RestoredPanelStateHolder getRestoredPanelStateHolder() {
    return restoredPanelStateHolder;
  }

  public void setUiDocument(Document uiDocument) {
    this.uiDocument = uiDocument;
  }
}
