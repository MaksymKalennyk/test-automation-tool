package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.parser;

import java.util.Objects;

public class SimpleLocatorEntry {

  private final String value;
  private final String strategy;

  public SimpleLocatorEntry(final String value, final String strategy) {
    this.value = value;
    this.strategy = strategy;
  }

  public String getValue() { return this.value; }

  public String getStrategy() { return this.strategy; }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof SimpleLocatorEntry)) return false;
    SimpleLocatorEntry that = (SimpleLocatorEntry) o;
    return Objects.equals(value, that.value) &&
           Objects.equals(strategy, that.strategy);
  }

  @Override
  public int hashCode() {
    return Objects.hash(value, strategy);
  }
}
