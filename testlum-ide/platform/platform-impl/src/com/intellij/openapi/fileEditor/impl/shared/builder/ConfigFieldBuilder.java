// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.builder;

import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigAutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextArea;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextComponent;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Node;

import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

// TODO: implemented proper Builder pattern after merge all UI panels
public class ConfigFieldBuilder {

  private JTextComponent textComponent;
  private List<ValidationRule> validationRules;
  private TextFieldValidator validator;

  public ConfigFieldBuilder() {
    this.textComponent = null;
  }

  public ConfigFieldBuilder createField(String label, String text) {
    this.textComponent = new ConfigLabeledTextField(label);
    textComponent.setText(text != null ? text : "");
    return this;
  }

  public ConfigFieldBuilder createField(String label, String text, Color bgColor) {
    this.textComponent = new ConfigLabeledTextField(label, bgColor);
    textComponent.setText(text != null ? text : "");
    return this;
  }

  public ConfigFieldBuilder createTextArea(String label, String text) {
    this.textComponent = new ConfigLabeledTextArea(label);
    textComponent.setText(text != null ? text : "");
    return this;
  }

  public ConfigFieldBuilder createAutocompleteField(String label, String text, SuggestionProvider suggestionProvider) {
    this.textComponent = new ConfigAutocompleteLabeledTextField(label, suggestionProvider);
    textComponent.setText(text != null ? text : "");
    return this;
  }

  public ConfigFieldBuilder requiredField() {
    if (textComponent instanceof ConfigLabeledTextField configField) {
      configField.markLabelAsRequired();
    }
    return this;
  }

  public ConfigFieldBuilder withDocumentListener(Node node) {
    checkForFieldCreation();
    if (node != null) {
      UiUtil.addDocumentListener(textComponent, node);
    }
    return this;
  }

  public ConfigFieldBuilder withAction(Consumer<String> setDataAction, List<Runnable> runnables) {
    checkForFieldCreation();
    if (runnables != null) {
      runnables.add(() -> setDataAction.accept(textComponent.getText()));
    }
    return this;
  }

  public ConfigFieldBuilder withValidation(TextFieldValidator validator, ValidationRule... rules) {
    checkForFieldCreation();
    validationRules = List.of(rules);
    this.validator = validator;
    if (ContainerUtil.exists(rules, rule -> rule == ValidationRule.NOT_EMPTY) &&
        textComponent instanceof ConfigLabeledTextComponent labeledComponent) {
        labeledComponent.markLabelAsRequired();
    }
    return this;
  }

  public ConfigFieldBuilder withClientProperty(Object key, Object value) {
    checkForFieldCreation();
    textComponent.putClientProperty(key, value);
    return this;
  }

  public JTextComponent build() {
    checkForFieldCreation();
    if (validator != null) {
      textComponent.putClientProperty("validationRules", validationRules);
      validator.addValidation(textComponent);
    }
    return textComponent;
  }

  private void checkForFieldCreation() {
    if (textComponent == null) {
      throw new IllegalStateException("Field hasn't been created");
    }
  }
}
