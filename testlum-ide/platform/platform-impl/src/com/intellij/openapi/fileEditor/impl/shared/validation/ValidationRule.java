// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.validation;

import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.util.text.Strings;

import java.util.function.Function;

/**
 * HOST validation rules -> IPV4 address (255.255.255.255). Invalid hostnames starts/ends with '-', '.', '.'. Underscore at the beginning is allowed
 *
 *
 */
public enum ValidationRule {
  NOT_EMPTY(content -> !StringUtil.isEmptyOrSpaces(content), "Field cannot be empty"),
  HOST(content ->
         content.matches("((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)|[a-zA-Z_]([a-zA-Z0-9\\-_]{0,61}[a-zA-Z0-9_])?(\\.[a-zA-Z0-9_]([a-zA-Z0-9\\-_]{0,61}[a-zA-Z0-9_])?)*"),
       "Host should be a valid hostname or IPV4 address"),
  URL(content -> content.matches("(https?://)?[\\w-]+(\\.[\\w-]+)*(:\\d+)?(/[\\w.-]+)*/?"), "Field should be in URL format"),
  SOFT_URL_WITH_ANY_SYMBOLS(content -> content.matches("(https?://)?[\\w-]+(\\.[\\w-]+)*(:\\d+)?(/[\\w./?&#=!$'()*+,;@%-]*)?"), "Field should be in URL format"),
  WEB_URL(content -> content.matches("https?://[\\w.-]+(:\\d+)?(/[\\w.-]+)*") ||
                     content.matches("chrome-extension://[\\w.-]+(/[\\w.-]+)*") ||
                     content.matches("\\{\\{.*}}") ,
          "Field should be in URL format"),
  STRICT_URL(content -> content.matches("^https?://(?:localhost|(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}|\\d{1,3}(?:\\.\\d{1,3}){3})(?::\\d+)?(?:/[\\w.%-]*)*(?:\\?[\\w.%!$'()*+,;=@&-]*)?(?:#[\\w.%!$'()*+,;=@&/-]*)?$"),
             "Field should be in a valid URL format"),
  GRAPHQL_STRICT_URL(content -> content.matches("^(?:https?|wss?)://(?:localhost|(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}|\\d{1,3}(?:\\.\\d{1,3}){3})(?::\\d+)?(?:/[\\w.%-]*)*(?:\\?[\\w.%!$'()*+,;=@&-]*)?(?:#[\\w.%!$'()*+,;=@&/-]*)?$"),
                     "Field should be in a valid URL format"),
  WEBSOCKET_STRICT_URL(content -> content.matches("^wss?://(?:localhost|(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,}|\\d{1,3}(?:\\.\\d{1,3}){3})(?::\\d+)?(?:/[\\w.%-]*)*(?:\\?[\\w.%!$'()*+,;=@&-]*)?(?:#[\\w.%!$'()*+,;=@&/-]*)?$"),
                       "Field should be in a valid URL format"),
  WEB_SOCKET_URL(content -> content.matches("((wss?|https?)://.+)"), "Field should be in Socket URL format"),
  ALIAS(content -> content.matches("[a-zA-Z_\\-/\\d]+"), "Bad alias format"),
  ALIAS_UNIQUE(content -> true, "Alias should be unique"),
  NOT_NEGATIVE_NUMBER(content -> validateNumberGreaterThan(content, -1), "Please enter a valid non-negative number"),
  GREATER_THAN_ZERO_NUMBER(content -> validateNumberGreaterThan(content, 0), "Please enter the number greater than 0"),
  WINDOW_SIZE(content -> Strings.isEmpty(content) || content.matches("(\\d+)x(\\d+)"), "Please enter a valid window size"),
  MIN_TEN_SYMBOLS(content -> !StringUtil.isEmptyOrSpaces(content) && content.length() >= 10, "Please enter a value with at least 10 characters"),
  LOCATOR(content -> content.matches("^([a-z0-9]+[A-Z]?[a-z0-9]?)*$"), "Invalid locator format (use camelCase, no spaces)"),
  PORT(content -> content.matches("^(?:6553[0-5]|655[0-2][0-9]|65[0-4][0-9]{2}|[1-5][0-9]{4}|[1-9][0-9]{0,3})$"), "Please enter a valid port"),
  OPTIONAL_EMAIL(content -> content.isEmpty() || content.matches("^(?=.{2,250}@.{2,250}$)[a-zA-Z0-9]+[.]{0,1}+([a-zA-Z0-9-_+][.]{0,1})+(\\.[a-z0-9-+_]+)*+[a-zA-Z0-9]+@[a-zA-Z0-9]+[a-zA-Z0-9-]+(\\.[a-zA-Z0-9]+)*(\\.[A-Za-z]{2,})$"),
                 "Please, provide valid email"),
  FOLDER_NAME(content -> content.matches("^[a-zA-Z0-9_\\-./]+$"), "Folder path should contain only letters, digits, underscores, hyphens and dots");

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
    if (content.contains("-")) {
      return false;
    }
    try {
      int integer = Integer.parseInt(content);
      return integer > number;
    } catch (NumberFormatException e) {
      return false;
    }
  }
}
