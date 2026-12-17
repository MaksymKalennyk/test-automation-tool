// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.dialog.creator.activationCode;

import com.intellij.ide.authentication.subscription.dialog.SubscriptionDialog;
import com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionPanelCreatorUtil;
import com.intellij.ide.authentication.subscription.service.AuthenticationServiceImpl;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextArea;
import com.intellij.util.ui.JBFont;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

import static com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionPanelConstants.ACTIVATION_CODE_TEXT_AREA_PLACEHOLDER;
import static com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionPanelConstants.ACTIVATE_CODE_BUTTON_TEXT;
import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_INPUT_TOP_PADDING;

public final class ActivationCodeSubscriptionPanelCreator {

  public static JPanel createActivationKeyPanel(final SubscriptionDialog dialog) {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setOpaque(false);
    JBTextArea keyArea = creteActivationCodeTextArea();
    JPanel activationButtonPanel = createActivationButtonPanel(dialog, keyArea);
    JBScrollPane scrollPane = new JBScrollPane(keyArea);
    scrollPane.setBorder(JBUI.Borders.empty());
    JPanel textAreaContainer = new JPanel(new BorderLayout());
    textAreaContainer.setOpaque(false);
    textAreaContainer.add(scrollPane, BorderLayout.CENTER);
    panel.add(textAreaContainer, BorderLayout.CENTER);
    panel.add(activationButtonPanel, BorderLayout.SOUTH);
    return panel;
  }

  private static JBTextArea creteActivationCodeTextArea() {
    JBTextArea keyArea = new JBTextArea(3, 30);
    keyArea.getEmptyText().setText(ACTIVATION_CODE_TEXT_AREA_PLACEHOLDER);
    keyArea.setOpaque(false);
    keyArea.setBorder(createCompoundBorderForTextArea());
    keyArea.setFont(JBFont.regular().biggerOn(1.5f));
    return keyArea;
  }

  private static CompoundBorder createCompoundBorderForTextArea() {
    Border coloredBorder = new RoundedLineBorder(JBColor.GRAY, 1, 10);
    Border outerPadding = JBUI.Borders.emptyTop(CONFIG_INPUT_TOP_PADDING);
    CompoundBorder visualBorder = new CompoundBorder(outerPadding, coloredBorder);
    Border paddingBorder = JBUI.Borders.empty(5);
    return BorderFactory.createCompoundBorder(visualBorder, paddingBorder);
  }

  private static JPanel createActivationButtonPanel(final SubscriptionDialog dialog, final JBTextArea keyArea) {
    JButton activateButton = createActivateKeyButton(dialog, keyArea);
    SubscriptionPanelCreatorUtil.setButtonAsDefaultForDialog(activateButton);
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    buttonPanel.setOpaque(false);
    buttonPanel.setBorder(JBUI.Borders.emptyTop(15));
    buttonPanel.add(activateButton);
    return buttonPanel;
  }

  private static JButton createActivateKeyButton(final SubscriptionDialog dialog, final JBTextArea keyArea) {
    JButton activateButton = new JButton(ACTIVATE_CODE_BUTTON_TEXT) {
      @Override
      public boolean isDefaultButton() {
        return true;
      }
    };
    activateButton.putClientProperty("JButton.buttonType", "default");
    activateButton.setFocusable(false);
    activateButton.addActionListener(e -> {
      activateButton.setEnabled(false);
      AuthenticationServiceImpl.getInstance().loginUserWithActivationCode(keyArea.getText(), () -> {
        if (!dialog.isDisposed()) {
          System.out.println("~~~~ createActivateKeyButton refreshUI(): refresh UI");
          dialog.refreshUI();
          activateButton.setEnabled(true);
        }
      });
    });
    setResettingActivateButtonOnTextAreaChange(keyArea, activateButton);
    return activateButton;
  }

  private static void setResettingActivateButtonOnTextAreaChange(JBTextArea keyArea, JButton activateButton) {
    keyArea.getDocument().addDocumentListener(new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent e) {
        enableButton();
      }

      @Override
      public void removeUpdate(DocumentEvent e) {
        enableButton();
      }

      @Override
      public void changedUpdate(DocumentEvent e) {
        enableButton();
      }

      private void enableButton() {
        if (!activateButton.isEnabled()) {
          activateButton.setEnabled(true);
        }
      }
    });
  }
}
