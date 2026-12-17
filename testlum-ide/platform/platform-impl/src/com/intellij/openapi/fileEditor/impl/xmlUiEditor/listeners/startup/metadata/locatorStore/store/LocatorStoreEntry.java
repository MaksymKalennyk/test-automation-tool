package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class LocatorStoreEntry {

  public @Nullable String locatorType;

  public @Nullable String value;

  public @Nullable String locatorId;

  public @Nullable String locatorStrategy;

  /**
   * Name (without extension) of the locator definition file that declares this
   * locator (e.g. "HomePage" from locators/pages/HomePage.xml).
   * Null for inline locators.
   */
  public @Nullable String locatorFileName;

  public Map<String, Integer> scenarioUsageCounts = new HashMap<>();

  public LocatorStoreEntry() {}

  public LocatorStoreEntry(final @Nullable String value, final @Nullable String locatorType) {
    this.value = value;
    this.locatorType = locatorType;
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof LocatorStoreEntry that)) {
      return false;
    }
    return Objects.equals(value, that.value) && Objects.equals(locatorType, that.locatorType);
  }

  @Override
  public int hashCode() {
    return Objects.hash(value, locatorType);
  }
}
