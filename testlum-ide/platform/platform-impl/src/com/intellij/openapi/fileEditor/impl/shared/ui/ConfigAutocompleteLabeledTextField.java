// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;

import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_INPUT_TOP_PADDING;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.*;

public class ConfigAutocompleteLabeledTextField extends AutocompleteLabeledTextField {

  /**
   * Constructs a new {@code AutocompleteLabeledTextField} with the specified label text and suggestion provider.
   * The suggestion provider is used to supply suggestions based on the project's current state.
   *
   * @param labelText          the label text to display for the text field
   * @param suggestionProvider the provider that supplies suggestions and handles file system subscriptions
   */
  public ConfigAutocompleteLabeledTextField(String labelText,
                                            SuggestionProvider suggestionProvider) {
    super(labelText, suggestionProvider);
    getLabelComponent().setBounds(12, 0, getLabelComponent().getPreferredSize().width + 5, LABEL_HEIGHT);
    setOpaque(false);
    setBorder(UiUtil.createCompoundBorderForConfigField());
    setPreferredSize(new Dimension(FIELD_WIDTH, FIELD_HEIGHT + CONFIG_INPUT_TOP_PADDING));
  }

  @Override
  public void addNotify() {
    super.addNotify();
    if (getLabelComponent() != null && getParent() != null) {
      getLabelComponent().setBackground(getParent().getBackground());
    }
  }
}
