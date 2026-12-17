// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.dialog.creator.authenticatedUser;

import com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionPanelCreatorUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionType;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Objects;

import static com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionPanelConstants.*;

public class AuthenticatedUserSubscriptionPanelCreatorUtil {

  private static List<SubscriptionType> SUBSCRIPTION_TYPES_THAT_ALLOWS_RENEWING = List.of(
    SubscriptionType.CANCELED, SubscriptionType.PAYMENT_CANCELED, SubscriptionType.UNPAID);

  public static void createPanel(final LoginDetailsKeeper loginDetailsKeeper, final JPanel rootPanel) {
    JPanel headerPanel = new JPanel();
    headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
    headerPanel.add(createHeaderPanel(loginDetailsKeeper));
    JPanel buttonsPanel = createButtonPanel(loginDetailsKeeper);
    UiPanelUtil.composeWrapperPanel(rootPanel, headerPanel, buttonsPanel);
  }

  public static boolean checkWhetherShowRenewFlow() {
    boolean userHadSubscription = Objects.nonNull(LoginDetailsKeeper.getInstance().getSubscriptionEnd());
    boolean trialIsNotActive = !LoginDetailsKeeper.getInstance().isTrialActive();
    SubscriptionType type = LoginDetailsKeeper.getInstance().getSubscriptionType();
    boolean typeAllowsRenew = type != null && SUBSCRIPTION_TYPES_THAT_ALLOWS_RENEWING.contains(type);
    return userHadSubscription && trialIsNotActive && typeAllowsRenew;
  }

  private static JPanel createHeaderPanel(final LoginDetailsKeeper loginDetailsKeeper) {
    JBPanel<?> headerPanel = SubscriptionPanelCreatorUtil.createHeaderPanelWithTestlumIcon();
    JPanel infoPanel = createInfoPanel(loginDetailsKeeper);
    headerPanel.add(infoPanel, BorderLayout.CENTER);
    return headerPanel;
  }

  private static JPanel createInfoPanel(final LoginDetailsKeeper loginDetailsKeeper) {
    JPanel infoPanel = new JPanel();
    infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
    infoPanel.setOpaque(false);
    if (loginDetailsKeeper.isHasActiveSubscription()) {
      SubscriptionPanelCreatorUtil.setSubscriptionRelatedFields(loginDetailsKeeper.getSubscriptionEnd(), PRO_LABEL, infoPanel);
    } else if (loginDetailsKeeper.isTrialActive()) {
      SubscriptionPanelCreatorUtil.setSubscriptionRelatedFields(loginDetailsKeeper.getTrialEndedAt(), TRIAL_PERIOD_LABEL, infoPanel);
    } else {
      JBLabel statusLabel = new JBLabel(NO_ACTIVE_SUBSCRIPTION_FOUND_LABEL);
      statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 16f));
      infoPanel.add(statusLabel);
    }
    return infoPanel;
  }

  private static JPanel createButtonPanel(final LoginDetailsKeeper loginDetailsKeeper) {
    JBPanel<?> buttonsPanel = new JBPanel<>();
    buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));
    buttonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    buttonsPanel.setBorder(JBUI.Borders.emptyTop(12));
    if (loginDetailsKeeper.isHasActiveSubscription()) {
      buttonsPanel.add(SubscriptionPanelCreatorUtil.addManageSubscriptionButton());
    } else {
      addButtonsForUserWithSubscription(buttonsPanel);
    }
    return buttonsPanel;
  }

  private static void addButtonsForUserWithSubscription(final JBPanel<?> buttonsPanel) {
    boolean subscriptionCanBeRenewed = checkWhetherShowRenewFlow();
    JBLabel title = SubscriptionPanelCreatorUtil.getActivateSubscriptionTitle(subscriptionCanBeRenewed);
    buttonsPanel.add(title);
    JPanel testlumAccountPanelButtons = UiPanelUtil.createLeftAlignmentPanel();
    if (subscriptionCanBeRenewed) {
      testlumAccountPanelButtons.add(SubscriptionPanelCreatorUtil.addManageSubscriptionButton());
    } else {
      testlumAccountPanelButtons.add(SubscriptionPanelCreatorUtil.createActiveButton());
    }
    buttonsPanel.add(testlumAccountPanelButtons);
  }
}
