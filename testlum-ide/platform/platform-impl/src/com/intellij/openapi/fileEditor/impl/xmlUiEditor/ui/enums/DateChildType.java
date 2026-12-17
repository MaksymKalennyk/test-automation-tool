// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.enums;

public enum DateChildType {
  CONSTANT("constant"),
  NOW("now"),
  BEFORE_NOW("beforeNow"),
  AFTER_NOW("afterNow");

  private final String nodeName;

  DateChildType(String nodeName) {
    this.nodeName = nodeName;
  }

  public String getNodeName() {
    return nodeName;
  }

  public static DateChildType from(String nodeName) {
    for (DateChildType type : values()) {
      if (type.nodeName.equals(nodeName)) {
        return type;
      }
    }
    return null;
  }
}
