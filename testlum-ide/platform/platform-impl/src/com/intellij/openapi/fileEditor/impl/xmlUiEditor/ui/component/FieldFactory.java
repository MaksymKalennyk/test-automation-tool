// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import org.w3c.dom.Node;

import javax.swing.*;

@FunctionalInterface
public interface FieldFactory<T extends JComponent & CloneableField<T>> {
  T createField(Node node);
}