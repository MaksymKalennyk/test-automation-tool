// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.trial.dialog.email;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.ui.Messages;
import com.intellij.ui.DocumentAdapter;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import java.util.Optional;
import java.util.function.Consumer;

import static com.intellij.ide.authentication.trial.dialog.email.EmailCollectorDialogCreator.EMAIL_FIELD_KEY;

public final class EmailCollectorDialog extends CustomEditorDialog {

  private final Consumer<String> okAction;
  private final TextFieldValidator validator;

  public EmailCollectorDialog(final String submitButtonText, final String title,
                              final JPanel dialogContentPanel, final Consumer<String> okAction,
                              final TextFieldValidator validator) {
    super(true, true, submitButtonText, null, title, dialogContentPanel);
    this.okAction = okAction;
    this.validator = validator;
    setupValidationListener();
  }

  @Override
  protected void doOKAction() {
    if (!validator.isStepInvalid()) {
      processEmailSettingRequest();
    } else {
      Messages.showErrorDialog("Please, provide valid email", "Invalid Email");
    }
  }

  private void processEmailSettingRequest() {
    if (okAction != null) {
      this.close(OK_EXIT_CODE);
      findEmailTextField().ifPresent(field -> okAction.accept(field.getText()));
    }
    super.doOKAction();
  }

  @Override
  public void doCancelAction() {
    super.doCancelAction();
  }

  private void setupValidationListener() {
    setOKActionEnabled(false);
    findEmailTextField().ifPresent(field -> {
        field.getDocument().addDocumentListener(new DocumentAdapter() {
          @Override
          protected void textChanged(DocumentEvent e) {
            ApplicationManager.getApplication().invokeLater(() -> {
              setOKActionEnabled(!validator.isStepInvalid() && e.getDocument().getLength() > 0);
            });
          }
        });
      });
  }

  private Optional<JTextField> findEmailTextField() {
    return Optional.ofNullable(UIUtils.findComponentPropertyRecursively(getDialogContentPanel(), EMAIL_FIELD_KEY))
      .map(panel -> panel.getClientProperty(EMAIL_FIELD_KEY))
      .map(JTextField.class::cast);
  }

}
