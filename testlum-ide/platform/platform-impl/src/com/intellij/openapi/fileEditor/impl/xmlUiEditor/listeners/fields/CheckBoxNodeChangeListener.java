// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.fields;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.util.function.Consumer;

public class CheckBoxNodeChangeListener implements ChangeListener {
  private final JCheckBox checkBox;
  private final Node node;
  private final Consumer<Boolean> consumer;

  public CheckBoxNodeChangeListener(JCheckBox checkBox, Node node, Consumer<Boolean> consumer) {
    this.checkBox = checkBox;
    this.node = node;
    this.consumer = consumer;
  }

  @Override
  public void stateChanged(ChangeEvent e) {
    consumer.accept(checkBox.isSelected());
    UIFieldUtil.afterValueChange(checkBox, node);
  }
}
