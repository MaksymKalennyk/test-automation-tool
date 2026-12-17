// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.CloneableField;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_INPUT_TOP_PADDING;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.*;

public class ConfigLabeledTextField extends JTextField implements ConfigLabeledTextComponent, CloneableField<ConfigLabeledTextField> {

  private final JLabel myLabel;

  public ConfigLabeledTextField(String labelText) {
    myLabel = initLabel(labelText);
    stylePanel();
  }

  public ConfigLabeledTextField(String labelText, Color bgColor) {
    myLabel = initLabel(labelText);
    stylePanel();
    setBackground(bgColor);
  }

  private JLabel initLabel(String labelText) {
    final JLabel myLabel;
    myLabel = new JLabel(labelText);
    myLabel.setBounds(12, 0, myLabel.getPreferredSize().width + 5, LABEL_HEIGHT);
    if (UiUtil.checkSystemFont()) {
      myLabel.setFont(UIUtil.getLabelFont(UIUtil.FontSize.MINI));
    } else {
      myLabel.setFont(UIUtil.getLabelFont(UIUtil.FontSize.SMALL));
    }
    myLabel.setOpaque(true);
    myLabel.setLabelFor(this);
    myLabel.setForeground(UIUtil.getInactiveTextColor());
    return myLabel;
  }

  private void stylePanel() {
    add(myLabel);
    setOpaque(false);
    setBorder(UiUtil.createCompoundBorderForConfigField());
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
  public ConfigLabeledTextField cloneField() {
    return new ConfigLabeledTextField(getLabelText());
  }
}
