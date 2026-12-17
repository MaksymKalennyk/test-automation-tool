// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.ui.error;

import com.intellij.openapi.ui.Messages;
import com.intellij.ui.components.JBLabel;

import javax.swing.*;
import java.awt.*;

public final class EnvDeleteErrorDialogPanel extends JPanel {

  private static final Icon ERROR_ICON = Messages.getErrorIcon();

  public EnvDeleteErrorDialogPanel(final String errorMessage) {
    super(new BorderLayout());
    add(createErrorLabel(errorMessage), BorderLayout.CENTER);
  }

  public static JBLabel createErrorLabel(final String errorMessage) {
    JBLabel label = new JBLabel(errorMessage);
    label.setIcon(ERROR_ICON);
    return label;
  }

}
