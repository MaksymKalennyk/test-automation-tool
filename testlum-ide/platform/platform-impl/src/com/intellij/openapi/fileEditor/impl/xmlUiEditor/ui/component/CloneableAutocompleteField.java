// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import javax.swing.*;
import java.awt.*;

public class CloneableAutocompleteField extends JPanel implements CloneableField<CloneableAutocompleteField> {
  private final AutocompleteLabeledTextField field;

  public CloneableAutocompleteField(AutocompleteLabeledTextField field) {
    super(new BorderLayout());
    this.field = field;
    add(field, BorderLayout.CENTER);
  }

  public AutocompleteLabeledTextField getInnerField() {
    return field;
  }

  @Override
  public CloneableAutocompleteField cloneField() {
    AutocompleteLabeledTextField cloned = new AutocompleteLabeledTextField(
      field.getLabelText(), field.getSuggestionProvider()
    );
    cloned.setText(field.getText());
    return new CloneableAutocompleteField(cloned);
  }
}
