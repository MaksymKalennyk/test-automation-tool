// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.trial.dialog.expiration;

import com.intellij.icons.AllIcons;
import com.intellij.ide.authentication.http.RequestSender;
import com.intellij.ide.authentication.trial.dialog.DialogUtil;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBFont;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;

public final class TrialDialogCreator {

  public static final String TRIAL_DIALOG_OFFER_TEXT =
    "<html><body style='text-align: center; color: white;'>" +
    "<div style='font-size: 14pt;'>Use special offer and get Pro with<br>" +
    "discount only for <b>$15.00</b> instead of $49.00 per month</div>" +
    "</body></html>";
  private static final JBColor OFFER_PANEL_BG_COLOR = new JBColor(
    new Color(0x3E4B5B), new Color(0x3E4B5B));

  public static JBPanel<?> createTrialDialog(final String message, final boolean showSpecialOffer) {
    JBPanel<?> contentPanel = DialogUtil.createPanelWithIcon(
      AllIcons.Testlum.Icons.Trial_dialog_icon, formatTrialMessage(message));
    if (showSpecialOffer) {
      contentPanel.add(Box.createVerticalStrut(JBUI.scale(5)));
      addSpecialOfferPanel(contentPanel);
      contentPanel.add(Box.createVerticalStrut(JBUI.scale(5)));
    }
    return DialogUtil.createInfoDialogRootPanel(contentPanel);
  }

  private static void addSpecialOfferPanel(final JBPanel<?> contentPanel) {
    JPanel offerPanel = createSpecialOfferPanel(contentPanel);
    contentPanel.add(offerPanel);
    contentPanel.add(Box.createVerticalStrut(JBUI.scale(5)));
  }

  private static String formatTrialMessage(final String message) {
    return "<html><body style='text-align: center;'>" + message + "</body></html>";
  }

  private static JPanel createSpecialOfferPanel(final JBPanel<?> contentPanel) {
    JPanel offerPanel = createOfferBox(createOfferLabel());
    offerPanel.setMaximumSize(new Dimension(JBUI.scale(450), Integer.MAX_VALUE));
    offerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
    contentPanel.add(Box.createVerticalStrut(JBUI.scale(20)));
    return offerPanel;
  }

  private static JBLabel createOfferLabel() {
    JBLabel label = new JBLabel(TRIAL_DIALOG_OFFER_TEXT);
    label.setFont(JBFont.label().biggerOn(2));
    label.setForeground(JBColor.WHITE);
    label.setHorizontalAlignment(SwingConstants.CENTER);
    return label;
  }

  private static JBPanel<?> createOfferBox(final JBLabel offerLabel) {
    JBPanel<?> box = new JBPanel<JBPanel<?>>(new BorderLayout()) {
      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(OFFER_PANEL_BG_COLOR);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), JBUI.scale(10), JBUI.scale(10));
        g2.dispose();
      }
    };
    box.setOpaque(false);
    box.setBorder(JBUI.Borders.empty(20, 40));
    box.add(offerLabel, BorderLayout.CENTER);
    return box;
  }
}
