// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.dialog.creator;

import com.intellij.ide.authentication.subscription.dialog.SubscriptionDialog;
import com.intellij.ide.authentication.subscription.notify.SseEventMessageBusListener;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.components.Service;

@Service(Service.Level.APP)
public final class SubscriptionDialogManager implements SseEventMessageBusListener, Disposable {

  private SubscriptionDialog subscriptionDialog;

  public SubscriptionDialogManager() {
    ApplicationManager.getApplication().getMessageBus()
      .connect(this)
      .subscribe(TOPIC, this);
  }

  @Override
  public void dispose() {
    if (subscriptionDialog != null && !subscriptionDialog.isDisposed()) {
      subscriptionDialog.disposeIfNeeded();
    }
  }

  public static SubscriptionDialogManager getInstance() {
    return ApplicationManager.getApplication().getService(SubscriptionDialogManager.class);
  }

  public SubscriptionDialog createSubscriptionDialog() {
    if (subscriptionDialog == null || subscriptionDialog.isDisposed()) {
      System.out.println("~~~~ manager createSubscriptionDialog(): create new dialog");
      this.subscriptionDialog = new SubscriptionDialog();
    }
    return subscriptionDialog;
  }

  public void openOrRefreshDialog() {
    if (subscriptionDialog == null || subscriptionDialog.isDisposed()) {
      ApplicationManager.getApplication().invokeLater(() -> {
        System.out.println("~~~~ manager openOrRefreshDialog(): create new dialog");
        subscriptionDialog = new SubscriptionDialog();
        subscriptionDialog.setModal(false);
        subscriptionDialog.show();
      }, ModalityState.NON_MODAL);
    } else {
      System.out.println("~~~~ manager openOrRefreshDialog(): refresh UI");
      subscriptionDialog.refreshUI();
    }
  }

  @Override
  public void onSessionInitialized() {
    if (subscriptionDialog != null && !subscriptionDialog.isDisposed()) {
      subscriptionDialog.refreshUI();
    }
  }

  @Override
  public void onRefreshEvent() {
    if (subscriptionDialog != null && !subscriptionDialog.isDisposed()) {
      subscriptionDialog.refreshUI();
    }
  }

  @Override
  public void onLogoutEvent() {
    System.out.println("~~~~ onLogoutEvent openOrRefreshDialog(): refresh UI");
    openOrRefreshDialog();
  }
}
