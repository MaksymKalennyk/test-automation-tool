// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion;

import com.intellij.util.messages.Topic;

import java.util.EventListener;

public interface SelectedScenarioRunListener extends EventListener {

  Topic<SelectedScenarioRunListener> TOPIC =
    Topic.create("Selected scenario run event", SelectedScenarioRunListener.class);

  void onScenarioStart();
}
