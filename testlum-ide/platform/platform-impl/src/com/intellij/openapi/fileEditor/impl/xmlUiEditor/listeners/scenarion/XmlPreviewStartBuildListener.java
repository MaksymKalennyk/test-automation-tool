// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.ex.AnActionListener;
import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.project.Project;
import com.intellij.util.messages.MessageBusConnection;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class XmlPreviewStartBuildListener implements AnActionListener {

  private final TestlumLogger LOG = TestlumLogger.of(XmlPreviewStartBuildListener.class);
  private static final List<String> TARGET_ACTION_IDS = List.of(
    "Run", "Debug", "RunRecorderActions", "RunTestsInCloudAction", "RunScenarioScope"
  );

  private final Runnable callback;
  private final Runnable requireReparseAction;

  private XmlPreviewStartBuildListener(Runnable callback, Runnable requireReparseAction) {
    this.callback = callback;
    this.requireReparseAction = requireReparseAction;
  }

  @Override
  public void beforeActionPerformed(@NotNull AnAction action, AnActionEvent event) {
    LOG.debug().log("XmlPreviewStartBuildListener run: beforeActionPerformed");
    String actionId = event.getActionManager().getId(action);
    if (actionId != null && TARGET_ACTION_IDS.contains(actionId)) {
      callback.run();
      requireReparseAction.run();
    } else {
      LOG.debug().log("XmlPreviewStartBuildListener run: beforeActionPerformed, but actionId is not in TARGET_ACTION_IDS");
    }
  }

  public static void register(Project project, Runnable callback, Disposable parentDisposable) {
    MessageBusConnection connection = project.getMessageBus().connect(parentDisposable);
    Runnable requireReparseAction = (parentDisposable instanceof XmlPreviewFileEditor fileEditor)
                                    ? fileEditor::forceNextReparse : () -> {};
    connection.subscribe(TOPIC, new XmlPreviewStartBuildListener(callback, requireReparseAction));
  }
}
