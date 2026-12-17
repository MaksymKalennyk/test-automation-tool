// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import javax.swing.*;

public interface ConfigLabeledTextComponent {

  void markLabelAsRequired();

  String getLabelText();

  JLabel getLabelComponent();

}
