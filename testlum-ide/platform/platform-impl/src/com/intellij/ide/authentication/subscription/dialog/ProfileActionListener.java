// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.dialog;

import com.intellij.ide.DataManager;
import com.intellij.ide.authentication.subscription.dialog.creator.authenticatedUser.AuthenticatedUserSubscriptionPanelCreatorUtil;
import com.intellij.ide.authentication.subscription.notify.SseEventMessageBusListener;
import com.intellij.ide.authentication.subscription.notify.SseSubscriptionService;
import com.intellij.ide.authentication.token.TokenServiceImpl;
import com.intellij.ide.authentication.util.ActionsUtil;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.actionSystem.DefaultActionGroup;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.openapi.ui.popup.ListPopup;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.ui.awt.RelativePoint;
import com.intellij.util.messages.MessageBus;
import com.intellij.util.ui.JBDimension;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;
import org.jetbrains.annotations.NotNull;

import javax.swing.JList;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseAdapter;

public final class ProfileActionListener implements ActionListener {

  public static final String LOGOUT_ACTION_LABEL = "Log out";
  public static final String MANAGE_SUBSCRIPTION_LABEL = "Manage subscription";
  private final MessageBus messageBus = ApplicationManager.getApplication().getMessageBus();

  @Override
  public void actionPerformed(ActionEvent e) {
    DefaultActionGroup actionGroup = createActionGroup();
    Component source = (Component) e.getSource();
    DataContext dataContext = DataManager.getInstance().getDataContext(source);
    ListPopup popup = JBPopupFactory.getInstance().createActionGroupPopup(
      null,
      actionGroup,
      dataContext,
      JBPopupFactory.ActionSelectionAid.SPEEDSEARCH,
      true
    );
    popup.setMinimumSize(new JBDimension(170, 0));
    RelativePoint showPoint = new RelativePoint(source, new Point(JBUI.scale(3), source.getHeight()));
    popup.show(showPoint);
    setPopupListRenderer(popup);
  }

  private DefaultActionGroup createActionGroup() {
    DefaultActionGroup actionGroup = new DefaultActionGroup();
    actionGroup.add(getLogoutAction());
    if (shouldManageSubscriptionItemBeShown()) {
      actionGroup.add(getManageSubscriptionAction());
    }
    return actionGroup;
  }

  private boolean shouldManageSubscriptionItemBeShown() {
    return LoginDetailsKeeper.getInstance().isHasActiveSubscription() ||
           AuthenticatedUserSubscriptionPanelCreatorUtil.checkWhetherShowRenewFlow();
  }

  private AnAction getManageSubscriptionAction() {
    return new AnAction(MANAGE_SUBSCRIPTION_LABEL) {
      @Override
      public void actionPerformed(@NotNull AnActionEvent e) {
        ActionsUtil.getRedirectToManageSubscriptionPageAction().run();
      }
    };
  }

  private AnAction getLogoutAction() {
    return new AnAction(LOGOUT_ACTION_LABEL) {
      @Override
      public void actionPerformed(@NotNull AnActionEvent e) {
        ActionsUtil.logoutAction();
        ApplicationManager.getApplication().executeOnPooledThread(() -> {
          ApplicationManager.getApplication()
            .getService(SseSubscriptionService.class)
            .stopListening();
          TokenServiceImpl.getInstance().removeAccessToken();
          TokenServiceImpl.getInstance().removeRefreshToken();
        });
        System.out.println("~~~ getLogoutAction: logout action executed");
        messageBus.syncPublisher(SseEventMessageBusListener.TOPIC).onLogoutEvent();
      }
    };
  }

  private void setPopupListRenderer(final ListPopup popup) {
    ApplicationManager.getApplication().invokeLater(() -> {
      JList<?> list = UIUtil.findComponentOfType(popup.getContent(), JList.class);
      if (list != null) {
        list.clearSelection();
        list.addMouseMotionListener(getPopupMouseMotionListener(list));
        list.addMouseListener(getPopupMouseExitListener(list));
      }
    });
  }

  private MouseMotionAdapter getPopupMouseMotionListener(final JList<?> list) {
    return new MouseMotionAdapter() {
      @Override
      public void mouseMoved(MouseEvent e) {
        int index = list.locationToIndex(e.getPoint());
        if (index != -1 && list.getSelectedIndex() != index) {
          list.setSelectedIndex(index);
        }
      }
    };
  }

  private MouseAdapter getPopupMouseExitListener(final JList<?> list) {
    return new MouseAdapter() {
      @Override
      public void mouseExited(MouseEvent e) {
        list.clearSelection();
      }
    };
  }
}
