// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.fields;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.ui.DocumentAdapter;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.JTextComponent;
import java.util.function.Consumer;

public class TextFieldNodeChangeDocumentListener extends DocumentAdapter {
  private final JTextComponent textField;
  private final Node node;
  private final Consumer<String> consumer;

  public TextFieldNodeChangeDocumentListener(JTextComponent textField, Node node, Consumer<String> consumer) {
    this.textField = textField;
    this.node = node;
    this.consumer = consumer;
  }

  @Override
  protected void textChanged(@NotNull DocumentEvent e) {
    try {
      Document document = e.getDocument();
      consumer.accept(document.getText(0, document.getLength()));
    } catch (BadLocationException ex) {
      consumer.accept(textField.getText());
    } finally {
      if (node != null) {
        UIFieldUtil.afterValueChange(textField, node);
      }
    }
  }
}
