// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.alias;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.rename.AliasRenameFocusListener;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.rename.AliasRenameService;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.rename.dto.AliasRenameRequest;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsUiUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.ValidationUtil;
import com.intellij.openapi.fileEditor.impl.shared.popups.info.InfoPopupUtil;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.project.Project;

import javax.swing.text.JTextComponent;
import java.util.function.Predicate;

public final class AliasFieldBinder {

  private final Project project;

  private final AliasRenameService renameService;

  public AliasFieldBinder(Project project) {
    this.project = project;
    this.renameService = AliasRenameService.getInstance();
  }

  public void bind(JTextComponent aliasField, AliasFieldContext fieldContext) {
    UiTagSelectable tag = fieldContext.dependencies().tag();
    TextFieldValidator validator = fieldContext.dependencies().validator();

    ConfigRoundedPanel generalIntegrationsPanel = fieldContext.dependencies()
      .aliasDialogRenderer()
      .getIntegrationRenderer()
      .getGeneralIntegrationsPanel();

    ValidationUtil.attachCustomValidationForAlias(
      fieldContext.configNode(),
      aliasField,
      generalIntegrationsPanel,
      validator, tag);

    Predicate<String> validationPredicate = text -> validator.isFieldValid(aliasField);
    InfoPopupUtil.setOnFieldChangeInfoPopupListener(
      aliasField, () -> IntegrationsUiUtil.getMessageForChangeBalloon(fieldContext, aliasField, tag), validationPredicate);
    aliasField.putClientProperty("aliasNode", fieldContext.configNode());
    aliasField.putClientProperty("aliasTagSelectable", tag);

    AliasRenameRequest renameRequest = new AliasRenameRequest(aliasField, fieldContext.configNode(), tag, fieldContext.dependencies().fileEditor().getFile(), validator);
    aliasField.addFocusListener(new AliasRenameFocusListener(validationPredicate, renameRequest, renameService, fieldContext.dependencies().fileEditor()));
  }

}
