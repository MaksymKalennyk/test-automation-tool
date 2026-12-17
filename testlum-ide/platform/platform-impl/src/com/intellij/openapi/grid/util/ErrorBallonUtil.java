// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.util;

import com.intellij.openapi.ui.MessageType;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.ui.awt.RelativePoint;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

public class ErrorBallonUtil {

  public static @NotNull Balloon createErrorBalloon(String message, int showTime) {
    return JBPopupFactory.getInstance()
      .createHtmlTextBalloonBuilder(message, MessageType.ERROR, null)
      .setFadeoutTime(showTime)
      .createBalloon();
  }

  public static Balloon createCenterErrorBalloon(JComponent component, String message, int showTime, Balloon.Position position) {
    Balloon balloon = createErrorBalloon(message, showTime);
    balloon.show(RelativePoint.getCenterOf(component), position);
    return balloon;
  }

  public static Balloon createNothWestErrorBalloon(JComponent component, String message, int showTime, Balloon.Position position) {
    Balloon balloon = createErrorBalloon(message, showTime);
    balloon.show(RelativePoint.getNorthWestOf(component), position);
    return balloon;
  }

  public static void hideBalloon(Balloon balloon) {
    if (!balloon.isDisposed()) {
      balloon.hide();
    }
  }
}
