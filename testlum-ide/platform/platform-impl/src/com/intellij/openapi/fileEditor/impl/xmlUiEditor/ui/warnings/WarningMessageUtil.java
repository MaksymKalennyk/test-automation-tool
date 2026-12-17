// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.warnings;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.MessageType;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.openapi.wm.StatusBar;
import com.intellij.openapi.wm.WindowManager;
import com.intellij.ui.awt.RelativePoint;

public class WarningMessageUtil {

  public static void processWarningMessage(Project project, String warningMessage) {
    Balloon balloon = JBPopupFactory.getInstance()
      .createHtmlTextBalloonBuilder(warningMessage, MessageType.WARNING, null)
      .setFadeoutTime(5000)
      .createBalloon();
    StatusBar statusBar = WindowManager.getInstance().getStatusBar(project);
    if (statusBar != null && statusBar.getComponent() != null) {
      balloon.show(RelativePoint.getNorthEastOf(statusBar.getComponent()), Balloon.Position.atRight);
    }
  }
}
