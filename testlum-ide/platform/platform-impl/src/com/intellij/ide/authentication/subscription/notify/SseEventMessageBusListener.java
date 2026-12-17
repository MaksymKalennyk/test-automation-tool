// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.notify;

import com.intellij.util.messages.Topic;

public interface SseEventMessageBusListener {

  Topic<SseEventMessageBusListener> TOPIC = Topic.create("SSE Events", SseEventMessageBusListener.class);

  void onSessionInitialized();

  void onRefreshEvent();

  void onLogoutEvent();

}
