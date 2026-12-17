// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.popups;

import com.intellij.openapi.ui.MessageType;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import org.jetbrains.annotations.NotNull;

public class PopupUtil {

  public static @NotNull Balloon createInfoBalloon(String message) {
    return JBPopupFactory.getInstance()
      .createHtmlTextBalloonBuilder(message, MessageType.CONFIG_INFO, null)
      .createBalloon();
  }

  public static void hideBalloon(Balloon balloon) {
    if (!balloon.isDisposed()) {
      balloon.hide();
    }
  }

}
