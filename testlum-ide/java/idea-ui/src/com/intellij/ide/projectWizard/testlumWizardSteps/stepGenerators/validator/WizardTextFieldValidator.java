// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.CustomComponentValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.ui.DocumentAdapter;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.PANEL_TYPE_FIELD_KEY;

public class WizardTextFieldValidator {

  private final Disposable disposable;
  private final Set<LabeledTextField> invalidFields = new HashSet<>();
  private final Map<LabeledTextField, AtomicBoolean> validatorEnableMap = new HashMap<>();

  public WizardTextFieldValidator(Disposable disposable) {
    this.disposable = disposable;
  }

  public void addValidation(LabeledTextField textField) {
    Object validationRulesProperty = textField.getClientProperty("validationRules");
    if (validationRulesProperty instanceof List<?> validationRules) {
      List<ValidationRule> validators = ContainerUtil.map(validationRules, ValidationRule.class::cast);
      addValidator(validators, textField);
      setChangeListener(textField);
    }
  }

  private void addValidator(List<ValidationRule> rules, LabeledTextField component) {
    Supplier<ValidationInfo> validationSupplier = () -> validateTextField(rules, component);
    Object componentType = component.getClientProperty("WizardPanel_fieldType");
    if (componentType instanceof String type && type.equals("base_url")) {
      AtomicBoolean enabled = new AtomicBoolean(true);
      validatorEnableMap.put(component, enabled);
      validationSupplier = () -> enabled.get() ? validateTextField(rules, component) : null;
    }
    new CustomComponentValidator(disposable)
      .withValidator(validationSupplier)
      .installOn(component)
      .revalidate();
  }

  private ValidationInfo validateTextField(List<ValidationRule> validators,
                                           LabeledTextField textField) {
    for (ValidationRule rule : validators) {
      boolean isValid = rule.getValidationFunction().apply(textField.getText());
      if (!isValid) {
        if (!isFieldAlreadyAddedToInvalidList(textField)) {
          invalidFields.add(textField);
        }
        return new ValidationInfo(rule.getErrorMessage(), textField);
      } else {
        invalidFields.remove(textField);
        removeFieldWithSameKey(textField);
      }
    }
    return null;
  }

  private void removeFieldWithSameKey(LabeledTextField textField) {
    if (StringUtil.isNotEmpty(textField.getLabelText())) {
      String fieldPropertyKey = PANEL_TYPE_FIELD_KEY.concat(textField.getLabelText());
      Object fieldPropertyValue = textField.getClientProperty(fieldPropertyKey);
      if (fieldPropertyValue instanceof String strProperty && StringUtil.isNotEmpty(strProperty)) {
        invalidFields.removeIf(field -> strProperty.equals(
          field.getClientProperty(fieldPropertyKey)));
      }
    }
  }

  private boolean isFieldAlreadyAddedToInvalidList(LabeledTextField field) {
    if (invalidFields.contains(field)) {
      return true;
    }

    return ContainerUtil.exists(invalidFields, f -> areFieldsEqual(f, field));
  }

  public void validatePanel(JPanel panel) {
    for (Component component : panel.getComponents()) {
      if (component instanceof JPanel innerPanel) {
        validatePanel(innerPanel);
      }
      if (component instanceof LabeledTextField textField) {
        addValidation(textField);
      }
    }
  }

  private static void setChangeListener(JTextField textField) {
    textField.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(DocumentEvent e) {
        ComponentValidator.getInstance(textField).ifPresent(v -> v.revalidate());
      }
    });
  }

  public boolean isStepInvalid() {
    return !invalidFields.isEmpty();
  }

  public void enableValidation(JTextField textField, boolean enable) {
    invalidFields.remove(textField);
    ComponentValidator.getInstance(textField).ifPresent(validator -> {
      validatorEnableMap.get(textField).set(enable);
      if (!enable) {
        invalidFields.remove(textField);
      }
      validator.revalidate();
    });
  }

  public void removeValidatorsFromPanelsFields(JPanel panel) {
    for (Component component : panel.getComponents()) {
      if (component instanceof JPanel innerPanel) {
        removeValidatorsFromPanelsFields(innerPanel);
      }

      if (component instanceof LabeledTextField textField) {
        invalidFields.stream()
          .filter(f -> areFieldsEqual(textField, f))
          .toList().forEach(invalidFields::remove);
      }
    }
  }

  public void removeFieldValidatorsByProperty(String key, String value) {
    invalidFields.stream()
      .filter(f -> checkForClientProperty(f, key, value))
      .toList().forEach(invalidFields::remove);
  }

  public void validateAll(JComponent container) {
    if (container instanceof LabeledTextField textField) {
      ComponentValidator.getInstance(textField).ifPresent(ComponentValidator::revalidate);
    }

    for (Component component : container.getComponents()) {
      if (component instanceof JComponent jComponent) {
        validateAll(jComponent);
      }
    }
  }

  private boolean checkForClientProperty(Component component, String key, String value) {
    if (component instanceof JComponent jComponent) {
      Object clientProperty = jComponent.getClientProperty(key);
      return clientProperty != null && clientProperty.equals(value);
    }
    return false;
  }

  private boolean areFieldsEqual(LabeledTextField textField1, LabeledTextField textField2) {
    String pathToComponent1 = UIFieldUtil.getPathToComponent(textField1, textField1.getParent()).toString();
    String pathToComponent2 = UIFieldUtil.getPathToComponent(textField2, textField2.getParent()).toString();
    return pathToComponent1.equals(pathToComponent2) && textField1.getLabelText().equals(textField2.getLabelText());
  }

  public Set<LabeledTextField> getInvalidFields() {
    return invalidFields;
  }
}
