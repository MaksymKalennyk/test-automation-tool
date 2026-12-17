// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.CloneableField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_INPUT_TOP_PADDING;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.*;

public class ConfigLabeledTextArea extends JTextArea implements ConfigLabeledTextComponent, CloneableField<ConfigLabeledTextArea> {

  private final JLabel myLabel;

  public ConfigLabeledTextArea(String labelText) {
    myLabel = new JLabel(labelText);
    myLabel.setBounds(12, 0, myLabel.getPreferredSize().width + 5, LABEL_HEIGHT);
    myLabel.setFont(UIUtil.getLabelFont(UIUtil.FontSize.SMALL));
    myLabel.setOpaque(true);
    myLabel.setLabelFor(this);
    myLabel.setForeground(UIUtil.getInactiveTextColor());
    add(myLabel);
    setOpaque(false);
    setLineWrap(true);

    Border grayBorder = new RoundedLineBorder(Color.GRAY, 1, 15);
    Border outerPadding = new EmptyBorder(CONFIG_INPUT_TOP_PADDING, 0, 0, 0);
    setBorder(new CompoundBorder(outerPadding, grayBorder));
    setPreferredSize(new Dimension(FIELD_WIDTH, FIELD_HEIGHT + CONFIG_INPUT_TOP_PADDING));
  }

  @Override
  public void addNotify() {
    super.addNotify();
    if (myLabel != null && getParent() != null) {
      myLabel.setBackground(getParent().getBackground());
    }
  }

  @Override
  public String getLabelText() {
    return myLabel.getText();
  }

  @Override
  public JLabel getLabelComponent() {
    return myLabel;
  }

  @Override
  public void markLabelAsRequired() {
    String originalLabel = myLabel.getText();
    if (!originalLabel.endsWith("*")) {
      myLabel.setText(originalLabel + "*");
    }
  }

  @Override
  public ConfigLabeledTextArea cloneField() {
    return new ConfigLabeledTextArea(getLabelText());
  }
}
