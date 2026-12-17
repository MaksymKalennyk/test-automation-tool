// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.dialog;

import com.intellij.icons.AllIcons;
import com.intellij.ide.authentication.subscription.notify.SseEventMessageBusListener;
import com.intellij.ide.authentication.subscription.notify.SseSubscriptionService;
import com.intellij.ide.authentication.subscription.service.AuthenticationServiceImpl;
import com.intellij.ide.authentication.subscription.dialog.creator.authenticatedUser.AuthenticatedUserSubscriptionPanelCreatorUtil;
import com.intellij.ide.authentication.subscription.dialog.creator.anonymousUser.AnonymousUserSubscriptionPanelCreator;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.ui.components.ActionLink;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;

public final class SubscriptionDialog extends DialogWrapper {

  private static final String MANAGE_SUBSCRIPTION_DIALOG_TITLE = "Manage Subscription";
  private static final String LOGIN_ACTION_LINK_TITLE = "Login";
  private static final String CLOSE_BUTTON_TITLE = "Close";
  private final JBPanel<JBPanel<?>> centerWrapper = new JBPanel<>(new BorderLayout());
  private final JPanel southWrapper = new JPanel(new BorderLayout());

  public SubscriptionDialog() {
    super(null, true, IdeModalityType.MODELESS);
    setTitle(MANAGE_SUBSCRIPTION_DIALOG_TITLE);
    System.out.println("~~~~ SubscriptionDialog constructor: buildUI");
    buildUI();
    init();
    pack();
  }

  @Override
  protected @Nullable JComponent createCenterPanel() {
    return centerWrapper;
  }

  @Override
  protected JComponent createSouthPanel() {
    return southWrapper;
  }

  public void refreshUI() {
    if (isDisposed() || getRootPane() == null) {
      return;
    }
    ApplicationManager.getApplication().invokeLater(() -> {
      buildUI();
      pack();
    }, ModalityState.stateForComponent(getRootPane()));
  }

  private void buildUI() {
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    refreshCenterPanel(loginDetailsKeeper);
    refreshSouthPanel(loginDetailsKeeper);
  }

  private void refreshCenterPanel(final LoginDetailsKeeper loginDetailsKeeper) {
    centerWrapper.removeAll();
    centerWrapper.setPreferredSize(JBUI.size(600, 270));
    centerWrapper.setBorder(JBUI.Borders.empty(20));
    if (!loginDetailsKeeper.getIsLoggedIn()) {
      AnonymousUserSubscriptionPanelCreator.createPanel(loginDetailsKeeper, centerWrapper, this);
    } else {
      AuthenticatedUserSubscriptionPanelCreatorUtil.createPanel(loginDetailsKeeper, centerWrapper);
    }
    centerWrapper.revalidate();
    centerWrapper.repaint();
  }

  private void refreshSouthPanel(final LoginDetailsKeeper loginDetailsKeeper) {
    southWrapper.removeAll();
    southWrapper.setBorder(JBUI.Borders.empty(12, 8, 8, 8));
    ActionLink actionLink = createLoginOrLogoutActionLink(loginDetailsKeeper);
    JButton closeButton = createCloseDialogButton();
    southWrapper.add(actionLink, BorderLayout.WEST);
    southWrapper.add(closeButton, BorderLayout.EAST);
    southWrapper.revalidate();
    southWrapper.repaint();
  }

  private ActionLink createLoginOrLogoutActionLink(final LoginDetailsKeeper loginDetailsKeeper) {
    ActionLink loginActionLink;
    if (!loginDetailsKeeper.getIsLoggedIn()) {
      loginActionLink = new ActionLink(LOGIN_ACTION_LINK_TITLE, e -> {
        performLogin(null);
      });
    } else {
      loginActionLink = new ActionLink(loginDetailsKeeper.getFullName(), new ProfileActionListener());
    }
    loginActionLink.setIcon(AllIcons.Testlum.Icons.Login);
    loginActionLink.setForeground(JBUI.CurrentTheme.Link.Foreground.ENABLED);
    loginActionLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    loginActionLink.setIconTextGap(5);
    loginActionLink.setFocusPainted(false);
    loginActionLink.setBorder(JBUI.Borders.emptyLeft(5));
    return loginActionLink;
  }

  private JButton createCloseDialogButton() {
    JButton closeButton = createJButtonForAction(getCancelAction());
    closeButton.setText(CLOSE_BUTTON_TITLE);
    closeButton.setFocusable(false);
    return closeButton;
  }

  public void performLogin(final String postLoginRedirectUrl) {
    System.out.println("~~~~ SubscriptionDialog.performLogin(): refresh UI");
    AuthenticationServiceImpl.getInstance().loginUser(this::refreshUI, postLoginRedirectUrl);
  }

  @Override
  protected Action @NotNull [] createActions() {
    return new Action[]{};
  }

  @Override
  protected void createDefaultActions() {
    super.createDefaultActions();
    getCancelAction().putValue(Action.NAME, CLOSE_BUTTON_TITLE);
  }

  /*
   * Reason for returning null - not to save dimension between dialog session
   */
  @Override
  protected @Nullable String getDimensionServiceKey() {
    return null;
  }
}
