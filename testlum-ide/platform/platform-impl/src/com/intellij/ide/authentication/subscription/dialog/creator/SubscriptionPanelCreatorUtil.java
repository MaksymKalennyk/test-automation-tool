// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.dialog.creator;

import com.intellij.icons.AllIcons;
import com.intellij.ide.authentication.http.RequestSender;
import com.intellij.ide.authentication.subscription.dialog.SubscriptionDialog;
import com.intellij.ide.authentication.subscription.service.AuthenticationServiceImpl;
import com.intellij.ide.authentication.ui.TagLabel;
import com.intellij.ide.authentication.util.ActionsUtil;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

import static com.intellij.ide.authentication.http.HttpUtil.*;
import static com.intellij.ide.authentication.subscription.dialog.creator.SubscriptionPanelConstants.*;

public class SubscriptionPanelCreatorUtil {

  protected static final String DATE_FORMAT = "d MMM, yyyy";
  public static final String ACTIVATE_SUBSCRIPTION_TITLE = "Activate a subscription from your Testlum account";
  public static final String RENEW_SUBSCRIPTION_TITLE = "Your subscription is not active. Renew it from your Testlum account";
  public static final String ACTIVATE_SUBSCRIPTION_BUTTON_LABEL = "Activate subscription";

  public static void setSubscriptionRelatedFields(final LocalDateTime expirationDate, final String label,
                                                  final JPanel headerPanel) {
    String dateStr = formatExpirationDate(expirationDate);
    JBLabel statusLabel = getStatusLabel(dateStr);
    TagLabel tag = getStatusTag(label);
    headerPanel.add(statusLabel);
    headerPanel.add(Box.createVerticalStrut(8));
    headerPanel.add(tag);
  }

  public static String formatExpirationDate(final LocalDateTime expirationDate) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
    return expirationDate.format(formatter);
  }

  public static JBLabel getStatusLabel(final String dateStr) {
    JBLabel statusLabel = new JBLabel("Active until " + dateStr);
    statusLabel.setFont(JBUI.Fonts.label(18f));
    statusLabel.setForeground(JBUI.CurrentTheme.Label.foreground());
    statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    return statusLabel;
  }

  public static JBPanel<?> createHeaderPanelWithTestlumIcon() {
    JBPanel<?> headerPanel = new JBPanel<>(new BorderLayout(15, 0));
    headerPanel.setBorder(JBUI.Borders.emptyBottom(10));
    JLabel testlumIcon = new JLabel(AllIcons.Testlum.Icons.Logo);
    headerPanel.add(testlumIcon, BorderLayout.WEST);
    return headerPanel;
  }

  private static TagLabel getStatusTag(final String label) {
    JBColor bgColor = label.equals(TRIAL_PERIOD_LABEL) ? TRIAL_PERIOD_BG_LABEL_COLOR : PRO_SUBSCRIPTION_BG_COLOR;
    JBColor fgColor = label.equals(TRIAL_PERIOD_LABEL) ? TRIAL_PERIOD_FG_LABEL_COLOR : PRO_SUBSCRIPTION_FG_COLOR;
    TagLabel tag = new TagLabel(label, bgColor, fgColor);
    tag.setAlignmentX(Component.LEFT_ALIGNMENT);
    return tag;
  }

  public static void setButtonAsDefaultForDialog(final JButton button) {
    SwingUtilities.invokeLater(() -> {
      JRootPane rootPane = button.getRootPane();
      if (rootPane != null) {
        rootPane.setDefaultButton(button);
      }
    });
  }

  public static JBLabel getActivateSubscriptionTitle(final boolean userHadSubscription) {
    JBLabel testlumAccountText = new JBLabel(userHadSubscription ? RENEW_SUBSCRIPTION_TITLE : ACTIVATE_SUBSCRIPTION_TITLE);
    testlumAccountText.setAlignmentX(Component.LEFT_ALIGNMENT);
    testlumAccountText.setBorder(JBUI.Borders.emptyBottom(12));
    return testlumAccountText;
  }

  public static JButton createActiveButton() {
    return createDefaultDialogButton(ACTIVATE_SUBSCRIPTION_BUTTON_LABEL, SubscriptionPanelCreatorUtil::setActivateSubscriptionButtonListener);
  }

  public static JButton addManageSubscriptionButton() {
    return createDefaultDialogButton(MANAGE_SUBSCRIPTION_BUTTON_LABEL, SubscriptionPanelCreatorUtil::setManageSubscriptionButtonAction);
  }

  private static JButton createDefaultDialogButton(final String label, final Consumer<JButton> buttonAction) {
    JButton mainButton = new JButton(label) {
      @Override
      public boolean isDefaultButton() {
        return true;
      }
    };
    mainButton.setFocusable(false);
    mainButton.putClientProperty("JButton.buttonType", "default");
    setButtonAsDefaultForDialog(mainButton);
    buttonAction.accept(mainButton);
    return mainButton;
  }

  private static void setActivateSubscriptionButtonListener(final JButton activateButton) {
    activateButton.addActionListener(e -> {
      if (!LoginDetailsKeeper.getInstance().getIsLoggedIn()) {
        redirectUserWithAuthenticationFlow(PRICING_PAGE_WITH_AUTHENTICATION_FLOW_URL);
      } else {
        ApplicationManager.getApplication().executeOnPooledThread(() -> {
          RequestSender.redirectUserWithPromoCodeFlow(PRICING_PAGE_WITH_AUTHENTICATION_FLOW_URL);
        });
      }
      System.out.println("~~~~ setActivateSubscriptionButtonListener refreshDialog(): refresh UI");
      refreshDialog(activateButton);
    });
  }

  private static void setManageSubscriptionButtonAction(final JButton manageButton) {
    manageButton.addActionListener(e -> {
      ActionsUtil.getRedirectToManageSubscriptionPageAction().run();
    });
  }

  private static void redirectUserWithAuthenticationFlow(final String path) {
    AuthenticationServiceImpl.getInstance().loginUser(() -> {}, path);
  }

  private static void refreshDialog(final JButton activateButton) {
    DialogWrapper dialogInstance = DialogWrapper.findInstance(activateButton);
    if (dialogInstance instanceof SubscriptionDialog subscriptionDialog) {
      subscriptionDialog.refreshUI();
    }
  }
}
