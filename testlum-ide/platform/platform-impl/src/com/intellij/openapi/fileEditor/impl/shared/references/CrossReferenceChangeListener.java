// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.references;

import com.intellij.util.messages.Topic;

/**
 * Subscribe on CrossReferenceChangeListener.TOPIC whenever you need to listen to changes in locators' or integrations' files
 */
public interface CrossReferenceChangeListener {

  Topic<CrossReferenceChangeListener> TOPIC =
    Topic.create("CrossReferenceChanged", CrossReferenceChangeListener.class);

  /**
   * @param typeId "locator" or "integration" (or newly added type if so)
   */
  void onCrossReferencesChanged(String typeId);

}
