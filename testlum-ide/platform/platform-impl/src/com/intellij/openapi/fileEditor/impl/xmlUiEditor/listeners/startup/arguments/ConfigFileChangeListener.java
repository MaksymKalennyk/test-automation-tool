// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.arguments;

import com.intellij.util.messages.Topic;

/**
 * Represents a listener that listens for changes to global configuration files.
 * Classes interested in monitoring changes to global config file should use this interface.
 */
public interface ConfigFileChangeListener {

  Topic<ConfigFileChangeListener> TOPIC = Topic.create("ConfigFileChanged", ConfigFileChangeListener.class);

  void configFileChanged();

}