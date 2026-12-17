// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.context;

import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.LocatorsDetailsPanel;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.LocatorsEntityPanel;
import com.intellij.ui.components.JBPanel;

public class LocatorsUiServiceContext {

  private JBPanel<?> mainJPanel;

  private LocatorsDetailsPanel detailsPanel;

  private LocatorsEntityPanel entityPanel;

  public JBPanel<?> getMainJPanel() {
    return mainJPanel;
  }

  public void setMainJPanel(JBPanel<?> mainJPanel) {
    this.mainJPanel = mainJPanel;
  }

  public LocatorsDetailsPanel getDetailsPanel() {
    return detailsPanel;
  }

  public void setDetailsPanel(LocatorsDetailsPanel detailsPanel) {
    this.detailsPanel = detailsPanel;
  }

  public LocatorsEntityPanel getEntityPanel() {
    return entityPanel;
  }

  public void setEntityPanel(LocatorsEntityPanel entityPanel) {
    this.entityPanel = entityPanel;
  }
}
