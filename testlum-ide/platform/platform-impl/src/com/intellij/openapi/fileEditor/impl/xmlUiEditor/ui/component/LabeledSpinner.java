// Copyright 2000-2024 JetBrains s.r.o. and contributors.
// Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant.*;

public class LabeledSpinner extends JSpinner {

  private static final int INITIAL_VALUE = 1;

  private static final int MIN_VALUE = Integer.MIN_VALUE;

  private static final int MAX_VALUE = Integer.MAX_VALUE;

  private final JLabel myLabel;

  public LabeledSpinner(String labelText) {
    super(new SpinnerNumberModel(INITIAL_VALUE, MIN_VALUE, MAX_VALUE, 1));

    myLabel = new JLabel(labelText);
    myLabel.setBounds(LABEL_X, LABEL_Y, (int)myLabel.getPreferredSize().getWidth(), LABEL_HEIGHT);
    myLabel.setFont(UIUtil.getLabelFont(UIUtil.FontSize.SMALL));
    myLabel.setBackground(UIUtil.getPanelBackground());
    myLabel.setOpaque(true);
    myLabel.setLabelFor(this);
    myLabel.setForeground(UIUtil.getInactiveTextColor());

    myLabel.setFocusable(false);
    myLabel.setRequestFocusEnabled(false);

    add(myLabel);
    setPreferredSize(new Dimension(FIELD_WIDTH, FIELD_HEIGHT));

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

  public String getLabelName() {
    return myLabel.getText();
  }

  public boolean isMouseInsideSpinner() {
    if (!isShowing()) {
      return false;
    }
    PointerInfo pointerInfo = MouseInfo.getPointerInfo();
    if (pointerInfo == null) {
      return false;
    }
    Point mouseLocation = pointerInfo.getLocation();
    Point spinnerLocation = new Point(mouseLocation);
    SwingUtilities.convertPointFromScreen(spinnerLocation, this);
    return contains(spinnerLocation);
  }
}