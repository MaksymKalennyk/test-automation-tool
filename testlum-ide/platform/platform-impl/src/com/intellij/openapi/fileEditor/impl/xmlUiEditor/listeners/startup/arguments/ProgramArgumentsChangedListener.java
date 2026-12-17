// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments;

import com.intellij.util.messages.Topic;

/**
 * A listener interface for receiving notifications when program arguments change.
 * Classes interested in monitoring changes to program arguments should use this interface.
 */
public interface ProgramArgumentsChangedListener {

  Topic<ProgramArgumentsChangedListener> TOPIC = Topic
                .create("ProgramArgumentsChanged", ProgramArgumentsChangedListener.class);

  void programArgumentsChanged();

}

