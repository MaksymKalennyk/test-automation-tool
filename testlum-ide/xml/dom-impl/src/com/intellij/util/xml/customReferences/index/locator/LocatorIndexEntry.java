// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.locator;


import java.util.Objects;

/*
 * Record for Locator Index
 */
public final class LocatorIndexEntry {

  public enum Type { DECLARATION, INCLUDE }

  private final Type type;
  private final String locatorId;
  private final String fileName;
  private final String componentName;
  private final String dirType;

  public LocatorIndexEntry(Type type, String locatorId, String fileName, String componentName, String dirType) {
    this.type = type;
    this.locatorId = locatorId;
    this.fileName = fileName;
    this.componentName = componentName;
    this.dirType = dirType;
  }

  public Type getType() {
    return type;
  }

  public String getLocatorId() {
    return locatorId;
  }

  public String getFileName() {
    return fileName;
  }

  public String getComponentName() {
    return componentName;
  }

  public String getDirType() {
    return dirType;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof LocatorIndexEntry otherLocatorEntry)) {
      return false;
    }
    return type == otherLocatorEntry.type
           && Objects.equals(locatorId, otherLocatorEntry.locatorId)
           && fileName.equals(otherLocatorEntry.fileName)
           && Objects.equals(componentName, otherLocatorEntry.componentName)
           && dirType.equals(otherLocatorEntry.dirType);
  }

  @Override
  public int hashCode() {
    return Objects.hash(type, locatorId, fileName, componentName, dirType);
  }
}
