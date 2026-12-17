// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.fields;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.ui.ComboBox;
import org.w3c.dom.Node;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

public class ComboBoxNodeChangeActionListener implements ActionListener {
  private final ComboBox<String> comboBox;
  private final Node node;
  private final Consumer<String> consumer;

  public ComboBoxNodeChangeActionListener(ComboBox<String> comboBox, Node node, Consumer<String> consumer) {
    this.comboBox = comboBox;
    this.node = node;
    this.consumer = consumer;
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    Object selectedItem = comboBox.getSelectedItem();
    if (selectedItem instanceof String) {
      consumer.accept((String) selectedItem);
    }
    UIFieldUtil.afterValueChange(comboBox, node);
  }
}
