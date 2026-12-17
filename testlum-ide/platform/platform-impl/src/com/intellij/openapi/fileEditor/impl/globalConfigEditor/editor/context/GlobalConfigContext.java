// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.GlobalConfigEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

public class GlobalConfigContext {

  private final GlobalConfigEditor editor;
  private final Project project;
  private final VirtualFile virtualFile;
  private Document uiDocument;
  private final RestoredPanelStateHolder restoredPanelStateHolder;

  public GlobalConfigContext(GlobalConfigEditor editor, Project project, VirtualFile virtualFile) {
    this.editor = editor;
    this.project = project;
    this.virtualFile = virtualFile;
    this.uiDocument = FileDocumentManager.getInstance().getDocument(virtualFile);
    this.restoredPanelStateHolder = new RestoredPanelStateHolder();
  }

  public GlobalConfigEditor getEditor() {
    return editor;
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
}
