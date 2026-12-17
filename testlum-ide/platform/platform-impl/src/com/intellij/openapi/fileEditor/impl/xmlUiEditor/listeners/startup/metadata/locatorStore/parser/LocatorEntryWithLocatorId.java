// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.parser;

import java.util.Objects;

public class LocatorEntryWithLocatorId extends SimpleLocatorEntry {

  private final String locatorId;

  public LocatorEntryWithLocatorId(final String value, final String strategy, final String locatorId) {
    super(value, strategy);
    this.locatorId = locatorId;
  }

  public String getLocatorId() {
    return locatorId;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!super.equals(o)) return false;
    LocatorEntryWithLocatorId that = (LocatorEntryWithLocatorId) o;
    return Objects.equals(locatorId, that.locatorId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), locatorId);
  }
}
