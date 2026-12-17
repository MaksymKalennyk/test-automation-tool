// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event;

import com.intellij.util.messages.Topic;

public interface MultipartFileChangedListener {

  Topic<MultipartFileChangedListener> TOPIC = Topic.create("MultipartFileChangedListener", MultipartFileChangedListener.class);

  void onMultipartFileChanged();

}
