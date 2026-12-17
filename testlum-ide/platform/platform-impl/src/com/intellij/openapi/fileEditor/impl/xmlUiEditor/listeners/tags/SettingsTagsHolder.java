// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.tags;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SettingsTagsHolder {

  private static final List<String> tags = new ArrayList<>();

  public static synchronized List<String> getTags() {
    return Collections.unmodifiableList(tags);
  }

  public static synchronized void setTags(List<String> newTags) {
    tags.clear();
    if (newTags != null) {
      tags.addAll(newTags);
    }
  }
}
