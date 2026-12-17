// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator;

import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.util.text.Strings;

import java.util.function.Function;

public enum ValidationRule {
  NOT_EMPTY(content -> !StringUtil.isEmptyOrSpaces(content), "Field cannot be empty"),
  URL(content -> content.matches("https?://[\\w.-]+(:\\d+)?(/[\\w.-]+)*"), "Field should be in URL format"),
  WEB_URL(content -> content.matches("https?://[\\w.-]+(:\\d+)?(/[\\w.-]+)*") ||
                     content.matches("chrome-extension://[\\w.-]+(/[\\w.-]+)*") ||
                     content.matches("\\{\\{.*\\}\\}") ,
          "Field should be in URL format"),
  WEB_SOCKET_URL(content -> content.matches("((wss?|https?)://.+)"), "Field should be in Socket URL format"),
  ALIAS(content -> content.matches("[a-zA-Z_\\-/\\d]+"), "Bad alias format"),
  NOT_NEGATIVE_NUMBER(content -> validateNumberGreaterThan(content, -1), "Please enter a valid non-negative number"),
  GREATER_THAN_ZERO_NUMBER(content -> validateNumberGreaterThan(content, 0), "Please enter the number greater than 0"),
  WINDOW_SIZE(content -> Strings.isEmpty(content) || content.matches("(\\d+)x(\\d+)"), "Please enter a valid window size"),;

  private final Function<String, Boolean> validationFunction;
  private final String errorMessage;

  ValidationRule(Function<String, Boolean> function, String errorMessage) {
    validationFunction = function;
    this.errorMessage = errorMessage;
  }

  public Function<String, Boolean> getValidationFunction() {
    return validationFunction;
  }

  public String getErrorMessage() {
    return errorMessage;
  }

  private static boolean validateNumberGreaterThan(String content, int number) {
    if (StringUtil.isEmptyOrSpaces(content)) {
      return true;
    }
    try {
      int integer = Integer.parseInt(content);
      return integer > number;
    } catch (NumberFormatException e) {
      return false;
    }
  }
}
