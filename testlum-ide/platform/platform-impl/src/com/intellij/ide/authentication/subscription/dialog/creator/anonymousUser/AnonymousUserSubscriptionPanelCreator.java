// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.dialog.creator.anonymousUser;

import com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionPanelCreatorUtil;
import com.intellij.ide.authentication.subscription.dialog.creator.activationCode.ActivationCodeSubscriptionPanelCreator;
import com.intellij.ide.authentication.subscription.service.AuthenticationServiceImpl;
import com.intellij.ide.authentication.subscription.dialog.SubscriptionDialog;
import com.intellij.ide.authentication.ui.TagLabel;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

import static com.intellij.ide.authentication.http.HttpUtil.PRICING_PAGE_WITH_AUTHENTICATION_FLOW_URL;
import static com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionPanelConstants.*;

public final class AnonymousUserSubscriptionPanelCreator {

  public static void createPanel(final LoginDetailsKeeper loginDetailsKeeper, final JPanel rootPanel,
                                 final SubscriptionDialog dialog) {
    rootPanel.setLayout(new BorderLayout());
    rootPanel.setBorder(JBUI.Borders.empty(20));
    JBPanel<?> headerPanel = SubscriptionPanelCreatorUtil.createHeaderPanelWithTestlumIcon();
    JPanel infoPanel = createInfoPanel(loginDetailsKeeper);
    headerPanel.add(infoPanel, BorderLayout.CENTER);
    JPanel selectionPanel = createLoginTypeSelectionPanel(dialog);
    JPanel topWrapper = new JPanel(new BorderLayout());
    topWrapper.setOpaque(false);
    topWrapper.add(headerPanel, BorderLayout.NORTH);
    topWrapper.add(selectionPanel, BorderLayout.CENTER);
    rootPanel.add(topWrapper, BorderLayout.NORTH);
  }

  private static JPanel createLoginTypeSelectionPanel(final SubscriptionDialog dialog) {
    CardLayout cardLayout = new CardLayout();
    JPanel cards = setLoginTypeCards(dialog, cardLayout);
    JPanel selectionPanel = new JPanel();
    selectionPanel.setLayout(new BoxLayout(selectionPanel, BoxLayout.Y_AXIS));
    selectionPanel.setOpaque(false);
    JPanel radioWrapper = addRadioButtonGroupForLoginTypeCards(cardLayout, cards);
    selectionPanel.add(radioWrapper);
    selectionPanel.add(Box.createVerticalStrut(7));
    selectionPanel.add(cards);
    return selectionPanel;
  }

  private static JPanel addRadioButtonGroupForLoginTypeCards(final CardLayout cardLayout, final JPanel cards) {
    JPanel radioWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
    radioWrapper.setOpaque(false);
    JRadioButton accountBtn = new JRadioButton(ACCOUNT_LOGIN_TYPE_BUTTON, true);
    JRadioButton keyBtn = new JRadioButton(ACTIVATION_KEY_LOGIN_TYPE_BUTTON);
    ButtonGroup group = new ButtonGroup();
    group.add(accountBtn);
    group.add(keyBtn);
    accountBtn.addActionListener(e -> cardLayout.show(cards, ACCOUNT_CARD));
    keyBtn.addActionListener(e -> cardLayout.show(cards, KEY_CARD));
    radioWrapper.add(accountBtn);
    radioWrapper.add(Box.createHorizontalStrut(20));
    radioWrapper.add(keyBtn);
    return radioWrapper;
  }

  private static JPanel setLoginTypeCards(final SubscriptionDialog dialog, final CardLayout cardLayout) {
    JPanel cards = new JPanel(cardLayout);
    cards.setOpaque(false);
    JPanel testlumAccountPanel = createTestlumAccountPanel(dialog);
    JPanel activationKeyPanel = ActivationCodeSubscriptionPanelCreator.createActivationKeyPanel(dialog);
    cards.add(testlumAccountPanel, ACCOUNT_CARD);
    cards.add(activationKeyPanel, KEY_CARD);
    return cards;
  }

  private static JPanel createInfoPanel(final LoginDetailsKeeper loginDetailsKeeper) {
    JPanel infoPanel = new JPanel();
    infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
    infoPanel.setOpaque(false);
    if (loginDetailsKeeper.isTrialActive()) {
      setInfoForTrialPeriod(loginDetailsKeeper.getTrialEndedAt(), infoPanel);
    } else {
      setInfoForInactiveStatus(infoPanel);
    }
    return infoPanel;
  }

  private static JPanel createTestlumAccountPanel(final SubscriptionDialog dialog) {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setOpaque(false);
    JBLabel description = new JBLabel(ACCOUNT_AUTH_TYPE_DESCRIPTION);
    description.setBorder(JBUI.Borders.emptyBottom(17));
    panel.add(description, BorderLayout.NORTH);
    JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    buttonsRow.setOpaque(false);
    JButton loginButton = getLoginButton(dialog);
    buttonsRow.add(loginButton);
    SubscriptionPanelCreatorUtil.setButtonAsDefaultForDialog(loginButton);
    panel.add(buttonsRow, BorderLayout.CENTER);
    return panel;
  }

  private static JButton getLoginButton(final SubscriptionDialog dialog) {
    JButton loginButton = new JButton(ACCOUNT_LOGIN_TYPE_BUTTON_TEXT) {
      @Override
      public boolean isDefaultButton() {
        return true;
      }
    };
    loginButton.putClientProperty("JButton.buttonType", "default");
    loginButton.setFocusable(false);
    loginButton.addActionListener(e -> {
      AuthenticationServiceImpl.getInstance().loginUser(() -> {
        if (!dialog.isDisposed()) {
          System.out.println("~~~~ getLoginButton refreshUI(): refresh UI");
          dialog.refreshUI();
        }
      }, PRICING_PAGE_WITH_AUTHENTICATION_FLOW_URL);
    });
    return loginButton;
  }

  private static void setInfoForTrialPeriod(final LocalDateTime date, final JPanel infoPanel) {
    String dateStr = SubscriptionPanelCreatorUtil.formatExpirationDate(date);
    JBLabel statusLabel = SubscriptionPanelCreatorUtil.getStatusLabel(dateStr);
    TagLabel tag = new TagLabel(
      TRIAL_PERIOD_LABEL,
      TRIAL_PERIOD_BG_LABEL_COLOR,
      TRIAL_PERIOD_FG_LABEL_COLOR);
    infoPanel.add(statusLabel);
    infoPanel.add(Box.createVerticalStrut(10));
    infoPanel.add(tag);
    infoPanel.add(Box.createVerticalStrut(2));
  }

  private static void setInfoForInactiveStatus(final JPanel infoPanel) {
    JBLabel statusLabel = new JBLabel(NO_ACTIVE_SUBSCRIPTION_LABEL);
    statusLabel.setFont(JBUI.Fonts.label(18f));
    TagLabel tag = new TagLabel(
      INACTIVE_LABEL,
      INACTIVE_STATUS_BG_LABEL_COLOR,
      INACTIVE_STATUS_FG_LABEL_COLOR);
    infoPanel.add(statusLabel);
    infoPanel.add(Box.createVerticalStrut(10));
    infoPanel.add(tag);
    infoPanel.add(Box.createVerticalStrut(2));
  }
}
