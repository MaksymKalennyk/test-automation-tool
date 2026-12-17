// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.project.Project;
import com.intellij.util.messages.MessageBusConnection;

public class ScenarioRunEventHandler {

  private static final TestlumLogger LOG = TestlumLogger.of(ScenarioRunEventHandler.class);

  public static void register(Project project, Runnable callback, Disposable parentDisposable) {
    MessageBusConnection connection = project.getMessageBus().connect(parentDisposable);
    connection.subscribe(SelectedScenarioRunListener.TOPIC, new SelectedScenarioRunListener() {
      @Override
      public void onScenarioStart() {
        LOG.debug().log("Scenario run event handler run: onScenarioStart");
        callback.run();
        if (parentDisposable instanceof XmlPreviewFileEditor fileEditor) {
          fileEditor.forceNextReparse();
        }
      }
    });
  }

}
