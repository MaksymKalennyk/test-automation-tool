// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.references;

public enum CrossReferenceType {

  INTEGRATION("integration"),
  LOCATOR("locator");

  private final String typeId;

  private CrossReferenceType(String typeId) {
    this.typeId = typeId;
  }

  public String getTypeId() {
    return typeId;
  }

  public static CrossReferenceType fromTypeId(String typeId) {
    for (CrossReferenceType type : values()) {
      if (type.typeId.equals(typeId)) {
        return type;
      }
    }
    return null;
  }
}
