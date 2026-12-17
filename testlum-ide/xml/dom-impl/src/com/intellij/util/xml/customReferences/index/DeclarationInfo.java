// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index;

import java.util.Objects;

public final class DeclarationInfo {

  private final String typeId;
  private final String identifier;
  private final String tagName;
  private final String attributeName;

  public DeclarationInfo(String typeId, String identifier, String tagName, String attributeName) {
    this.typeId = typeId;
    this.identifier = identifier;
    this.tagName = tagName;
    this.attributeName = attributeName;
  }

  public String getTypeId() {
    return typeId;
  }

  public String getIdentifier() {
    return identifier;
  }

  public String getTagName() {
    return tagName;
  }

  public String getAttributeName() {
    return attributeName;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof DeclarationInfo that)) {
      return false;
    }
    return typeId.equals(that.typeId)
           && identifier.equals(that.identifier)
           && tagName.equals(that.tagName)
           && attributeName.equals(that.attributeName);
  }

  @Override
  public int hashCode() {
    return Objects.hash(typeId, identifier, tagName, attributeName);
  }

}
