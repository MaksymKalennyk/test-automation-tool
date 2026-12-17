// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.validation;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextComponent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.CustomComponentValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.JBColor;
import com.intellij.util.containers.ContainerUtil;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class TextFieldValidator {

  public static final String ALIAS_UNIQUE_VALIDATION_PREDICATE_KEY = "AliasUniqueValidationPredicate";

  private final Disposable disposable;
  private final Set<JTextComponent> invalidFields = new HashSet<>();
  private final Map<JTextComponent, AtomicBoolean> validatorEnableMap = new HashMap<>();
  private final List<Supplier<ValidationInfo>> validationSuppliers = new ArrayList<>();

  public TextFieldValidator(Disposable disposable) {
    this.disposable = disposable;
  }

  public void addValidation(JTextComponent textField) {
    Object validationRulesProperty = textField.getClientProperty("validationRules");
    if (validationRulesProperty instanceof List<?> validationRules) {
      List<ValidationRule> validators = ContainerUtil.map(validationRules, ValidationRule.class::cast);
      createCustomValidator(() -> validateTextField(validators, textField), textField);
      setChangeListener(textField);
    }
  }

  public void addCustomValidation(Predicate<String> fieldValidatorPredicate, String errorMessage, JTextComponent component) {
    Supplier<ValidationInfo> validationSupplier = () -> validateTextField(fieldValidatorPredicate, component, errorMessage);
    validationSuppliers.add(validationSupplier);
    createCustomValidator(validationSupplier, component);
    setChangeListener(component);
  }

  public void createCustomValidator(Supplier<ValidationInfo> validationSupplier, JTextComponent component) {
    new ConfigComponentValidator(disposable)
      .withValidator(validationSupplier)
      .installOn(component)
      .revalidate();
  }

  public void addCheckboxWithOptionsValidation(JCheckBox checkBox,
                                          JTextComponent textField,
                                          String errorMessage,
                                          List<String> options) {

    if (validatorEnableMap.get(textField) == null) {
      validatorEnableMap.put(textField, new AtomicBoolean(true));
    }

    Supplier<ValidationInfo> supplier = () -> {
      Border originalBorder = fetchOriginalFieldBorder(textField);

      AtomicBoolean enabled = validatorEnableMap.get(textField);
      if (enabled != null && !enabled.get()) {
        resetValidationError(textField, originalBorder);
        return null;
      }

      boolean valid =
        !checkBox.isSelected() ||
        (!textField.getText().isBlank() && options.contains(textField.getText()));

      if (!valid) {
        return getValidationInfo(textField, errorMessage, originalBorder);
      }

      resetValidationError(textField, originalBorder);
      return null;
    };

    validationSuppliers.add(supplier);
    CustomComponentValidator customValidator = new CustomComponentValidator(disposable) {
      @Override
      protected int customPopupTopOffset() {
        return 12;
      }

      @Override
      protected int customPopupXOffset() {
        return 40;
      }
    };
    customValidator
      .withValidator(supplier)
      .installOn(textField)
      .revalidate();

    textField.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(DocumentEvent e) {
        ComponentValidator.getInstance(textField).ifPresent(ComponentValidator::revalidate);
      }
    });

    checkBox.addItemListener(e -> {
      ComponentValidator.getInstance(textField).ifPresent(ComponentValidator::revalidate);
    });
  }

  private ValidationInfo validateTextField(List<ValidationRule> validators,
                                           JTextComponent textField) {
    Border originalBorder = fetchOriginalFieldBorder(textField);
    for (ValidationRule rule : validators) {
      boolean isValid = rule == ValidationRule.ALIAS_UNIQUE
                        ? validateAliasUniqueRule(textField)
                        : rule.getValidationFunction().apply(textField.getText());
      if (!isValid) {
        return getValidationInfo(textField, rule.getErrorMessage(), originalBorder);
      }
    }
    resetValidationError(textField, originalBorder);
    return null;
  }

  private static boolean validateAliasUniqueRule(final JTextComponent textField) {
    Object predicate = textField.getClientProperty(ALIAS_UNIQUE_VALIDATION_PREDICATE_KEY);
    if (predicate instanceof Predicate<?> typedPredicate) {
      return ((Predicate<String>)typedPredicate).test(textField.getText());
    }
    return true;
  }

  private ValidationInfo validateTextField(Predicate<String> fieldValidatorPredicate,
                                           JTextComponent textField, String errorMessage) {
    Border originalBorder = fetchOriginalFieldBorder(textField);
    boolean isValid = fieldValidatorPredicate.test(textField.getText());
    if (!isValid) {
      return getValidationInfo(textField, errorMessage, originalBorder);
    }
    resetValidationError(textField, originalBorder);
    return null;
  }

  private static Border fetchOriginalFieldBorder(JTextComponent textField) {
    Border originalBorder = (Border) textField.getClientProperty("Validator_OriginalBorder");
    if (originalBorder == null) {
      originalBorder = textField.getBorder();
      textField.putClientProperty("Validator_OriginalBorder", originalBorder);
    }
    return originalBorder;
  }

  private @NotNull ValidationInfo getValidationInfo(JTextComponent textField, String errorMessage, Border originalBorder) {
    if (!isFieldAlreadyAddedToInvalidList(textField)) {
      invalidFields.add(textField);
    }
    if (originalBorder instanceof CompoundBorder compoundBorder) {
      Border outerPadding = compoundBorder.getOutsideBorder();
      Border redInnerBorder = new RoundedLineBorder(new Color(183, 42, 59), 1, 15);

      textField.setBorder(new CompoundBorder(outerPadding, redInnerBorder));
    } else {
      textField.setBorder(JBUI.Borders.customLine(JBColor.RED, 1));
    }
    return new ValidationInfo(errorMessage, textField);
  }

  public ValidationInfo validateAll() {
    return validationSuppliers.stream()
      .map(Supplier::get)
      .filter(Objects::nonNull)
      .findFirst()
      .orElse(null);
  }

  private void resetValidationError(JTextComponent textField, Border originalBorder) {
    invalidFields.remove(textField);
    textField.setBorder(originalBorder);
  }

  private boolean isFieldAlreadyAddedToInvalidList(JTextComponent field) {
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
      if (component instanceof JTextComponent textField) {
        addValidation(textField);
      }
    }
  }

  private static void setChangeListener(JTextComponent textField) {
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

  public void enableValidation(JTextComponent textField, boolean enable) {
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

      if (component instanceof JTextComponent textField) {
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

  private boolean checkForClientProperty(Component component, String key, String value) {
    if (component instanceof JComponent jComponent) {
      Object clientProperty = jComponent.getClientProperty(key);
      return clientProperty != null && clientProperty.equals(value);
    }
    return false;
  }

  /**
   * Determines whether two text components represent the same logical UI field.
   *
   * The reason for this functionality is to handle some edge cases where text component
   * could logically be inside the set of invalids fields, but for some reason this field
   * has been recreated so hashes are not the same.
   */
  private boolean areFieldsEqual(JTextComponent fieldFromList, JTextComponent targetField) {
    if (fieldFromList.getParent() == null || targetField.getParent() == null) {
      return false;
    }

    Container rootContainerForFieldFromList = UIUtils.findRootContainer(fieldFromList);
    Container rootContainerForTargetField = UIUtils.findRootContainer(targetField);
    String pathToFieldFromList = UIFieldUtil.getPathToComponent(fieldFromList, rootContainerForFieldFromList).toString();
    String pathToTargetField = UIFieldUtil.getPathToComponent(targetField, rootContainerForTargetField).toString();
    boolean isComponentRefsEqual = pathToFieldFromList.equals(pathToTargetField);
    if (fieldFromList instanceof ConfigLabeledTextComponent labeledComp1 &&
        targetField instanceof ConfigLabeledTextComponent labeledComp2) {
      return isComponentRefsEqual && labeledComp1.getLabelText().equals(labeledComp2.getLabelText());
    }
    return isComponentRefsEqual;
  }

  public Set<JTextComponent> getInvalidFields() {
    return invalidFields;
  }

  public boolean isFieldValid(JTextComponent field) {
    return !isFieldAlreadyAddedToInvalidList(field);
  }
}
