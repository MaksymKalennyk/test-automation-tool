// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.MatchesDateFormatFromParent;
import com.intellij.openapi.ui.ComponentValidator;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.ui.DocumentAdapter;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public class TextFieldValidationStrategy implements ValidationStrategy {

  private final Disposable disposable;

  public TextFieldValidationStrategy(Disposable disposable) {
    this.disposable = disposable;
  }

  @Override
  public void addValidation(JComponent component, Annotation[] annotations) {
    JTextField textField = ((JTextField)component);

    Map<Annotation, BiFunction<Annotation, String, Boolean>> validators = new HashMap<>();
    for (Annotation annotation : annotations) {
      if (FieldValidatorHolder.getAnnotationValidatorMap().containsKey(annotation.annotationType())) {
        validators.put(annotation, FieldValidatorHolder.getAnnotationValidatorMap()
          .get(annotation.annotationType()));
      }
      else if (annotation instanceof MatchesDateFormatFromParent) {
        validators.put(annotation, (anno, str) -> true);
      }
    }
    addValidation(validators, textField);
    FieldValidatorHolder.addFieldValidators(component, validators);
  }

  private void addValidation(Map<Annotation, BiFunction<Annotation, String, Boolean>> validators, JTextField textField) {
    new CustomComponentValidator(disposable)
      .withValidator(() -> validateTextField(validators, textField))
      .installOn(textField);
    textField.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(DocumentEvent e) {
        ComponentValidator.getInstance(textField)
          .ifPresent(ComponentValidator::revalidate);
      }
    });

    ComponentValidator.getInstance(textField)
      .ifPresent(ComponentValidator::revalidate);
  }

  private ValidationInfo validateTextField(Map<Annotation, BiFunction<Annotation, String, Boolean>> validators,
                                                  JTextField textField) {
    for (Annotation annotation : validators.keySet()) {

      if (annotation instanceof MatchesDateFormatFromParent) {
        if (!validateContextAware((MatchesDateFormatFromParent) annotation, textField)) {
          String errorMsg = getErrorMessage(annotation);
          String format = resolveFormat(textField, (MatchesDateFormatFromParent) annotation);
          if (format != null) {
            errorMsg += " (" + format + ")";
          }
          return new ValidationInfo(errorMsg, textField);
        }
        continue;
      }
      boolean isValid = validators.get(annotation).apply(annotation, textField.getText());
      if (!isValid) {
        return new ValidationInfo(getErrorMessage(annotation), textField);
      }
    }
    return null;
  }

  private static boolean validateContextAware(MatchesDateFormatFromParent rule, JTextField textField) {
    String content = textField.getText();

    if (StringUtil.isEmpty(content)) {
      return true;
    }

    if (rule.allowVar() && content.trim().matches("^\\{\\{.+}}$")) {
      return true;
    }

    String formatPattern = resolveFormat(textField, rule);

    if (formatPattern.trim().matches("^\\{\\{.+}}$")) {
      return true;
    }

    try {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatPattern);
      formatter.parse(content);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  private static String resolveFormat(JTextField textField, MatchesDateFormatFromParent rule) {
    String formatPattern = rule.defaultFormat();
    Node node = (Node) textField.getClientProperty("xmlNode");

    if (node != null) {
      Node parentNode = node.getParentNode();
      if (parentNode != null) {
        String parentAttrValue = XMLUtil.getNodeAttributeValue(parentNode, rule.parentFormatAttribute());
        if (!StringUtil.isEmpty(parentAttrValue)) {
          formatPattern = parentAttrValue;
        }
      }
    }
    return formatPattern;
  }

  private static String getErrorMessage(Annotation annotation) {
    try {
      Method errorMsg = annotation.getClass().getDeclaredMethod("errorMsg");
      errorMsg.setAccessible(true);
      return (String)errorMsg.invoke(annotation);
    }
    catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
      System.err.println(e.getMessage());
      return e.getMessage();
    }
  }
}