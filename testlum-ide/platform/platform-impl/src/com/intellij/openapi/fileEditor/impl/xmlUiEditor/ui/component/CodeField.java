// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import org.jetbrains.annotations.NotNull;

import javax.swing.event.DocumentEvent;
import javax.swing.text.BadLocationException;

/**
 * Specific field which sets a restriction for user input
 * to match it to expected response code of
 * {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Response#code}.
 */
public class CodeField extends NumberField {
  /**
   * Max allowed amount of digits. After reaching this amount
   * all further attempts to add content to the field are ignored
   */
  private final int maxLength;

  /**
   * Flag which enables/disables field restriction, in other words
   * only digits and length limitation.
   * <p>
   * It's required to set value from XML file where it's impossible to
   * restrict user from entering any characters except of digits. So
   * to make synchronization of UI and XML easier, during programmatic setup
   * restrictions are disabled to make the field accept any text data from XML file.
   * Then restrictions are enabled so further interacting with the field via UI
   * will be validated and discarded if violation is present.
   */
  private boolean isIgnoreRestriction = false;

  public CodeField(int maxLength) {
    super();
    this.maxLength = maxLength;
  }

  @Override
  public void setText(String text) {
    isIgnoreRestriction = true;
    super.setText(text);
    isIgnoreRestriction = false;
  }

  @Override
  protected boolean isChangeAllowed(@NotNull DocumentEvent e) throws BadLocationException {
    return isIgnoreRestriction
           || (super.isChangeAllowed(e) && (e.getOffset() + e.getLength()) <= maxLength);
  }
}
