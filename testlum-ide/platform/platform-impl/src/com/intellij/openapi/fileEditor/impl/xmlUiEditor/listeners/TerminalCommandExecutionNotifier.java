// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners;

import com.intellij.util.messages.Topic;

public interface TerminalCommandExecutionNotifier {

  @Topic.ProjectLevel
  Topic<TerminalCommandExecutionNotifier> TOPIC = Topic.create("terminal_command_run_topic", TerminalCommandExecutionNotifier.class);

  void runBeforeTerminalCommandExecution();
}