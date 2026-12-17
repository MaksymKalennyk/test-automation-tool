// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.ui.ComboBox;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.*;

public class LabeledComboBox extends ComboBox<String> {
  private final JLabel myLabel;
  private String originalLabelText;

  public LabeledComboBox(final String labelText) {
    myLabel = new JLabel(labelText);
    originalLabelText = labelText;

    myLabel.setBounds(LABEL_X, LABEL_Y, (int)myLabel.getPreferredSize().getWidth() + 5, LABEL_HEIGHT);
    myLabel.setFont(UIUtil.getLabelFont(UIUtil.FontSize.SMALL));
    myLabel.setBackground(UIUtil.getPanelBackground());
    myLabel.setOpaque(true);
    myLabel.setLabelFor(this);
    myLabel.setForeground(UIUtil.getInactiveTextColor());

    add(myLabel);
    setPreferredSize(new Dimension(FIELD_WIDTH, FIELD_HEIGHT));
    setBackground(UIUtil.getPanelBackground());

    addFocusListener(new FocusAdapter() {
      @Override
      public void focusGained(FocusEvent e) {
        myLabel.setForeground(UIUtil.getFocusedBorderColor());
      }

      @Override
      public void focusLost(FocusEvent e) {
        myLabel.setForeground(UIUtil.getInactiveTextColor());
      }
    });
  }

  public String getLabelText() {
    return myLabel.getText();
  }

  public void markLabelAsRequired() {
    if (!myLabel.getText().endsWith("*")) {
      myLabel.setText(originalLabelText + "*");
    }
  }
}