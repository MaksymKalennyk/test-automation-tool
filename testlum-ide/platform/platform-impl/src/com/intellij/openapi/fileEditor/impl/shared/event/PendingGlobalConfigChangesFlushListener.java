// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.event;

import com.intellij.util.messages.Topic;

public interface PendingGlobalConfigChangesFlushListener {
  Topic<PendingGlobalConfigChangesFlushListener> TOPIC =
    Topic.create("Flush pending Global Config editor changes", PendingGlobalConfigChangesFlushListener.class);

  /**
   * Called by write actions that need UI-editor state to be
   * flushed to Documents before they proceed
   */
  void flushPendingGlobalConfigChanges();
}