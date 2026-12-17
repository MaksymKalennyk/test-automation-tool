// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.components.JBTextField;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;

/**
 * Text input field which allows only digits input.
 * Any other character typed is ignored as well as insertion via hot keys
 */
public class NumberField extends JBTextField {

  public NumberField() {
    getDocument().addDocumentListener(new NumberFieldDocumentListener());
  }

  protected boolean isChangeAllowed(@NotNull DocumentEvent e) throws BadLocationException {
    return e.getType().equals(DocumentEvent.EventType.INSERT)
           && e.getDocument().getText(e.getOffset(), e.getLength()).matches("\\d+");
  }

  protected class NumberFieldDocumentListener extends DocumentAdapter {
    @Override
    public void insertUpdate(@NotNull DocumentEvent e) {
      try {
        Document document = e.getDocument();
        if (!isChangeAllowed(e)) {
          SwingUtilities.invokeLater(() -> {
            try {
              document.remove(e.getOffset(), e.getLength());
            }
            catch (BadLocationException ex) {
              System.err.println(ex);
            }
          });
        }
      }
      catch (BadLocationException ex) {
        System.err.println(ex);
      }
    }

    @Override
    protected void textChanged(@NotNull DocumentEvent e) {
    }
  }
}
