// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.panel;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.dialog.ChangeAliasDialogRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;

public record IntegrationHeaderDependencies(
  UiTagSelectable tag,
  AbstractUiBuildStrategy uiBuildStrategy,
  TextFieldValidator validator,
  RestoredPanelStateHolder stateHolder,
  ChangeAliasDialogRenderer aliasDialogRenderer,
  IntegrationsPreviewFileEditor fileEditor) {
}
