// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.enums;

public enum VarTagType {
  FILE("file", "fromFile"),
  PATH("path", "fromPath"),
  CONSTANT("constant", "fromConstant"),
  SQL("sql", "fromSQL"),
  EXPRESSION("expression", "fromExpression"),
  GENERATE("generate", "fromRandomGenerate"),
  RANDOM_REGEXP("randomRegexp", "randomRegexp"),
  DOM("dom", "fromDom"),
  ATTRIBUTE("attribute", "elementAttribute"),
  PRESENT("present", "elementPresent"),
  DATE("date", "fromDate"),
  BEFORE_NOW("beforeNow", "dateShift"),
  AFTER_NOW("afterNow", "dateShift");

  private final String nodeName;
  private final String key;

  VarTagType(String nodeName, String key) {
    this.nodeName = nodeName;
    this.key = key;
  }

  public String getNodeName() {
    return nodeName;
  }

  public String getKey() {
    return key;
  }

  public static VarTagType from(String nodeName) {
    for (VarTagType type : values()) {
      if (type.nodeName.equals(nodeName)) {
        return type;
      }
    }
    return null;
  }
}