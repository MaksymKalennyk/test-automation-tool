package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store;

import com.intellij.util.xmlb.annotations.Property;

import java.util.ArrayList;
import java.util.List;

public class LocatorStoreState {

  /**
   * {@code alwaysWrite = true} forces the collection to be serialized even when it is empty.
   * Without it, an empty state serializes to an empty element and the platform treats it as
   * "no data": {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.locatorStore.store.LocatorStore}'s
   * storage file is never written (and is deleted if it already exists). Keeping the element
   * non-empty lets the {@code locatorStore.xml} file exist right after project creation.
   */
  @Property(alwaysWrite = true)
  public List<LocatorStoreEntry> entries = new ArrayList<>();
}
