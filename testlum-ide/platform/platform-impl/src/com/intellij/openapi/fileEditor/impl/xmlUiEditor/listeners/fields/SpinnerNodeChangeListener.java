// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.fields;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.util.function.Consumer;

public class SpinnerNodeChangeListener implements ChangeListener {
  private final JSpinner spinner;
  private final Node node;
  private final Consumer<Integer> consumer;

  public SpinnerNodeChangeListener(JSpinner spinner, Node node, Consumer<Integer> consumer) {
    this.spinner = spinner;
    this.node = node;
    this.consumer = consumer;
  }

  @Override
  public void stateChanged(ChangeEvent e) {
    Object value = spinner.getValue();
    if (value instanceof Integer) {
      consumer.accept((Integer) value);
    }
    UIFieldUtil.afterValueChange(spinner, node);
  }
}
