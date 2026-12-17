// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.rename;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.rename.dto.AliasRenameRequest;

import javax.swing.text.JTextComponent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.function.Predicate;

public class AliasRenameFocusListener extends FocusAdapter {

  private final Predicate<String> validationPredicate;
  private final AliasRenameRequest renameRequest;
  private final AliasRenameService renameService;
  private final IntegrationsPreviewFileEditor editor;

  public AliasRenameFocusListener(Predicate<String> predicate, AliasRenameRequest renameRequest,
                                  AliasRenameService renameService, IntegrationsPreviewFileEditor editor) {
    this.validationPredicate = predicate;
    this.renameRequest = renameRequest;
    this.renameService = renameService;
    this.editor = editor;
  }

  @Override
  public void focusLost(FocusEvent e) {
     if (isFieldValid(renameRequest.aliasField())) {
        renameService.renameAlias(renameRequest, editor, () -> editor.flushDomToTextSilently());
     }
  }

  private boolean isFieldValid(JTextComponent field) {
    return validationPredicate.test(field.getText());
  }
}

