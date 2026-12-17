// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event;

import com.intellij.util.messages.Topic;

public interface EnvChangedListener {

  Topic<EnvChangedListener> TOPIC = Topic.create("EnvChangedListener", EnvChangedListener.class);

  void onEnvChanged();

}
