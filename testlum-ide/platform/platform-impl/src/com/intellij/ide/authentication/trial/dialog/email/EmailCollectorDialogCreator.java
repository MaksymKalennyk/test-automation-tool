// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.trial.dialog.email;

import com.intellij.ide.authentication.trial.dialog.DialogUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBTextField;
import com.intellij.ui.components.TextComponentEmptyText;
import com.intellij.util.BooleanFunction;
import com.intellij.util.ui.JBFont;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.List;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_INPUT_TOP_PADDING;

public final class EmailCollectorDialogCreator {

  public static final String EMAIL_FIELD_KEY = "EmailField";
  public static final String EMAIL_FIELD_PLACEHOLDER = "Email address";

  public static JBPanel<?> createEmailCollectDialog(final TextFieldValidator validator) {
      JBPanel<?> contentPanel = new JBPanel<>();
      contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
      contentPanel.setBorder(JBUI.Borders.emptyBottom(10));
      contentPanel.add(DialogUtil.createTitle("Thank you for choosing Testlum!"));
      contentPanel.add(Box.createVerticalStrut(JBUI.scale(20)));
      contentPanel.add(DialogUtil.createSubtitle("Be first to hear about new Testlum features"));
      contentPanel.add(Box.createVerticalStrut(JBUI.scale(15)));
      JBTextField emailField = createEmailField(validator);
      contentPanel.add(emailField);

      return DialogUtil.createInfoDialogRootPanel(contentPanel);
    }

  private static JBTextField createEmailField(final TextFieldValidator validator) {
    JBTextField emailField = new JBTextField();
    emailField.setOpaque(false);
    CompoundBorder border = createFieldCompoundBorder();
    emailField.setBorder(border);
    setEmailFieldSize(emailField);
    emailField.getEmptyText().setText(EMAIL_FIELD_PLACEHOLDER);
    emailField.setAlignmentX(Component.CENTER_ALIGNMENT);
    emailField.setFont(JBFont.regular().biggerOn(3f));
    setClientPropertiesOnEmailField(emailField);
    validator.addValidation(emailField);
    return emailField;
  }

  private static void setClientPropertiesOnEmailField(final JBTextField emailField) {
    emailField.putClientProperty(EMAIL_FIELD_KEY, emailField);
    emailField.putClientProperty(
      TextComponentEmptyText.STATUS_VISIBLE_FUNCTION,
      (BooleanFunction<JTextComponent>)field -> field.getText().isEmpty()
    );
    emailField.putClientProperty("validationRules", List.of(ValidationRule.OPTIONAL_EMAIL));
  }

  private static CompoundBorder createFieldCompoundBorder() {
    Border coloredBorder = new RoundedLineBorder(JBColor.GRAY, 1, 10);
    Border outerPadding = new EmptyBorder(CONFIG_INPUT_TOP_PADDING, 0, 0, 0);
    return new CompoundBorder(outerPadding, coloredBorder);
  }

  private static void setEmailFieldSize(final JBTextField emailField) {
    Dimension fieldSize = new Dimension(370, 50);
    emailField.setPreferredSize(fieldSize);
    emailField.setMaximumSize(fieldSize);
  }
}
