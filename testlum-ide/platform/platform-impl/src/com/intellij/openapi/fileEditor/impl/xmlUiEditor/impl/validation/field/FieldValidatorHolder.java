// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.shared.references.alias.AliasReferenceFindService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Number;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.tags.SettingsTagsHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.variation.DataFilesCollector;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.CodeField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledSpinner;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator.LocatorIdsHolder;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.awt.*;
import java.lang.annotation.Annotation;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * Provides proper validators for constraint annotations of tag models
 * such as {@link PatternMatch}, {@link Decimal}, {@link NonEmpty} etc.
 * It knows how certain annotation should be treated
 * to validate a content of its field
 *
 * @author Serhii Diakonov
 */
public class FieldValidatorHolder {
  private static final Disposable DISPOSABLE = Disposer.newDisposable();

  private static final Map<Class<? extends Annotation>, BiFunction<Annotation, String, Boolean>> annotationValidatorMap =
    new HashMap<>() {{
      put(PatternMatch.class, (anno, content) -> content.matches(((PatternMatch)anno).value()));
      put(NonEmpty.class, (anno, content) -> !StringUtil.isEmptyOrSpaces(content));
      put(Locator.class, (anno, content) ->  {
        LocatorIdsHolder holder = LocatorIdsHolder.getInstance();
        return content.contains("{{") || holder.getLocatorSuggestions().contains(content);
      });
      put(ScenarioTag.class, (anno, content) -> ContainerUtil.and(content.split(","), tag -> SettingsTagsHolder.getTags().contains(tag)));
      put(MinLength.class, (anno, content) -> content.length() >= ((MinLength)anno).value());
      put(MaxLength.class, (anno, content) -> content.length() <= ((MaxLength)anno).value());
      put(Number.class, FieldValidatorHolder::validateNumber);
      put(Decimal.class, FieldValidatorHolder::validateDecimal);
      put(VariationsFile.class, FieldValidatorHolder::validateVariationField);
      put(Dataset.class, FieldValidatorHolder::validateDatasetField);
      put(DateFormat.class, FieldValidatorHolder::validateDateFormatField);
      put(NumberOrVar.class, FieldValidatorHolder::validateNumberOrVar);
      put(Alias.class, FieldValidatorHolder::validateAlias);
    }};

  private static final Map<Class<? extends JComponent>, ValidationStrategy> validationStrategies = new HashMap<>() {{
    put(CodeField.class, new TextFieldValidationStrategy(DISPOSABLE));
    put(LabeledTextField.class, new TextFieldValidationStrategy(DISPOSABLE));
    put(AutocompleteLabeledTextField.class, new TextFieldValidationStrategy(DISPOSABLE));
    put(LabeledSpinner.class, new SpinnerValidationStrategy(DISPOSABLE));
    put(ComboBox.class, new ComboBoxValidationStrategy(DISPOSABLE));
    put(JTextField.class, new TextFieldValidationStrategy(DISPOSABLE));
  }};

  private static final Map<Component, Map<Annotation, BiFunction<Annotation, String, Boolean>>> activeValidators = new HashMap<>();

  private static boolean validateNumber(Annotation annotation, String content) {
    if (StringUtil.isEmptyOrSpaces(content)) {
      return true;
    }
    try {
      int integer = Integer.parseInt(content);
      Number number = (Number)annotation;
      return integer >= number.min() && integer <= number.max();
    } catch (NumberFormatException e) {
      return false;
    }
  }

  private static boolean validateDecimal(Annotation annotation, String content) {
    if (StringUtil.isEmptyOrSpaces(content)) {
      return true;
    }
    try {
      double value = Double.parseDouble(content);
      Decimal decimal = (Decimal)annotation;
      return value >= decimal.min() && value <= decimal.max();
    } catch (NumberFormatException e) {
      return false;
    }
  }

  private static boolean validateVariationField(Annotation annotation, String content) {
    return content == null || content.trim().isEmpty()
           || DataFilesCollector.getFilteredDataFiles(ActiveProjectHolder.getActiveProject(),
                                                   DataFilesCollector::isCSVFile).contains(content);
  }

  public static Map<Class<? extends Annotation>, BiFunction<Annotation, String, Boolean>> getAnnotationValidatorMap() {
    return annotationValidatorMap;
  }

  public static Map<Class<? extends JComponent>, ValidationStrategy> getValidationStrategies() {
    return validationStrategies;
  }

  public static void addFieldValidator(Component component, Annotation annotation) {
    activeValidators.computeIfAbsent(component, k -> new HashMap<>())
      .put(annotation, getAnnotationValidatorMap().get(annotation.annotationType()));
  }

  public static void addFieldValidators(Component component,
                                        Map<Annotation, BiFunction<Annotation, String, Boolean>> currentFieldValidators) {
    activeValidators.put(component, currentFieldValidators);
  }

  public static void removeFieldValidator(Component component, Class<? extends Annotation> annotation) {
    activeValidators.get(component).keySet().removeIf(a -> a.annotationType().equals(annotation));
  }

  public static void removeAllFieldValidators(Component component) {
    activeValidators.remove(component);
    if (component instanceof JComponent jc) {
      jc.setBorder(UIManager.getBorder("TextField.border"));
      jc.setToolTipText(null);
      ComponentValidator.getInstance(jc).ifPresent(validator -> {
        validator.updateInfo(null);
        validator.revalidate();
      });
      jc.repaint();
    }
  }

  private static boolean validateDatasetField(final Annotation annotation, final String content) {
    if (StringUtil.isEmptyOrSpaces(content)) {
      return false;
    }
    Set<String> allFiles = new HashSet<>(DataFilesCollector.getFilteredDataFiles(ActiveProjectHolder.getActiveProject(),
                                                                                 DataFilesCollector::isDatasetCompatibleFile));
    return allFiles.contains(content.trim());
  }

  private static Boolean validateDateFormatField(Annotation annotation, String content) {
    if (StringUtil.isEmpty(content)) {
      return true;
    }
    if (content.trim().matches("^\\{\\{.+}}$")) {
      return true;
    }
    if (hasUnquotedInvalidChars(content)) {
      return false;
    }
    try {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern(content)
        .withResolverStyle(ResolverStyle.STRICT);
      ZonedDateTime now = ZonedDateTime.now();
      String formatted = formatter.format(now);
      formatter.parse(formatted);
      return true;
    } catch (RuntimeException e) {
      return false;
    }
  }

  public static boolean hasUnquotedInvalidChars(String pattern) {
    String cleaned = pattern.replaceAll("'[^']*'", "");
    String allowedLetters = "yMdHmsSnuEaZzXx";
    for (char c : cleaned.toCharArray()) {
      if (Character.isLetter(c)) {
        if (allowedLetters.indexOf(c) == -1) {
          return true;
        }
      } else if (Character.isDigit(c)) {
        return true;
      }
    }
    return false;
  }

  private static Boolean validateNumberOrVar(Annotation annotation, String content) {
    if (StringUtil.isEmpty(content)) {
      return true;
    }
    if (content.trim().matches("^\\{\\{.+}}$")) {
      return true;
    }
    try {
      Integer.parseInt(content);
      return true;
    } catch (NumberFormatException e) {
      return false;
    }
  }

  private static boolean validateAlias(Annotation annotation, String content) {
    AliasReferenceFindService crossReferenceService = AliasReferenceFindService.getInstance(ActiveProjectHolder.getActiveProject());
    return crossReferenceService.getAllIdentifiersForScenarioTag(
      CrossReferenceType.INTEGRATION, ((Alias)annotation).tagName()).contains(content);
  }

  public static void clearActiveValidators() {
    activeValidators.clear();
  }

  public static void revalidateActiveFields() {
    for (Component component : activeValidators.keySet()) {
      if (component instanceof JComponent jc) {
        ComponentValidator.getInstance(jc).ifPresent(ComponentValidator::revalidate);
      }
    }
  }
}
