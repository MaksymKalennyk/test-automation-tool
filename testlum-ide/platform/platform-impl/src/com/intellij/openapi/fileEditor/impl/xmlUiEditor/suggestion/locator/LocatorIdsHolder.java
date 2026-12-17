// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.util.Disposer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LocatorIdsHolder implements Disposable {

  private static volatile LocatorIdsHolder instance;
  private final List<String> locatorIds = new ArrayList<>();

  private LocatorIdsHolder(Disposable parentDisposable) {
    Disposer.register(parentDisposable, this);
  }

  public List<String> getLocatorSuggestions() {
    if (locatorIds.isEmpty()) {
      locatorIds.addAll(LocatorFilesParser.findLocatorIds(Objects.requireNonNull(ActiveProjectHolder.getActiveProject()).getBasePath()));
    }
    return locatorIds;
  }

  public void updateLocatorSuggestions(final List<String> updatedLocatorIds) {
    locatorIds.clear();
    locatorIds.addAll(updatedLocatorIds);
  }

  @Override
  public void dispose() {
    clearLocators();
  }

  public static LocatorIdsHolder getInstance() {
    LocatorIdsHolder result = instance;

    if (result != null) {
      return result;
    }

    synchronized (LocatorIdsHolder.class) {
      if (instance == null) {
        instance = new LocatorIdsHolder(ActiveProjectHolder.getActiveProject());
      }
      return instance;
    }
  }

  public void clearLocators() {
    locatorIds.clear();
  }
}
