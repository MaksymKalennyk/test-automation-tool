// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.notify;

import com.intellij.ide.authentication.http.RequestSender;
import com.intellij.ide.authentication.subscription.service.AuthenticationServiceImpl;
import com.intellij.ide.authentication.token.TokenServiceImpl;
import com.intellij.ide.authentication.token.TokenUtil;
import com.intellij.ide.authentication.util.ActionsUtil;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.components.Service;
import com.intellij.util.concurrency.AppExecutorUtil;
import com.intellij.util.messages.MessageBus;
import okhttp3.*;
import okhttp3.sse.EventSource;
import okhttp3.sse.EventSourceListener;
import okhttp3.sse.EventSources;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static com.intellij.ide.authentication.http.HttpUtil.*;
import static com.intellij.ide.authentication.subscription.notify.SseSubscriptionUtil.*;

@Service
public final class SseSubscriptionService implements Disposable {

  private final MessageBus messageBus = ApplicationManager.getApplication().getMessageBus();
  private final AtomicInteger reconnectAttempts = new AtomicInteger(0);
  private final AtomicBoolean isIntentionalDisconnect = new AtomicBoolean(false);
  private volatile EventSource eventSource;
  private final OkHttpClient sseClient = buildOkHttpClient();
  private final AtomicBoolean isSseReconnectDialogShowing = new AtomicBoolean(false);
  private ScheduledFuture<?> sseReconnectTask;

  public void startListening(final boolean forceNewSession) {
    if (!TokenUtil.checkAccessTokenIsNotExpiredOrRefresh()) {
      return;
    }
    if (sseReconnectTask != null && !sseReconnectTask.isDone()) {
      sseReconnectTask.cancel(false);
    }
    isIntentionalDisconnect.set(true);
    if (eventSource != null) {
      EventSource oldSource = eventSource;
      eventSource = null;
      oldSource.cancel();
    }
    isIntentionalDisconnect.set(false);
    RequestBody requestBody = formatSubscribePayload(forceNewSession);

    String token = TokenServiceImpl.getInstance().getAccessToken();
    Request request = new Request.Builder()
      .url(RequestSender.getBuildOptionsProvider().getTestlumWebsiteBackendBaseUrl().concat(SSE_SUBSCRIBE_URL))
      .post(requestBody)
      .header(IDE_ACCESS_TOKEN_HEADER, BEARER + token)
      .header(ACCEPT_HEADER, STREAM_ACCEPT_HEADER_VALUE)
      .build();

    EventSource.Factory factory = EventSources.createFactory(sseClient);
    eventSource = factory.newEventSource(request, new SseEventListener());
    System.out.println("send SSE connection request");
  }

  public void stopListening() {
    System.out.println("Stopping SSE listener manually...");
    isIntentionalDisconnect.set(true);
    if (sseReconnectTask != null && !sseReconnectTask.isDone()) {
      sseReconnectTask.cancel(false);
    }
    if (eventSource != null) {
      eventSource.cancel();
      eventSource = null;
      RequestSender.sendUnsubscribeOnSseRequest();
    }
    reconnectAttempts.set(0);
  }

  @Override
  public void dispose() {
    stopListening();
    sseClient.dispatcher().executorService().shutdown();
  }

  private static OkHttpClient buildOkHttpClient() {
    return new OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(0, TimeUnit.MILLISECONDS)
      .writeTimeout(0, TimeUnit.MILLISECONDS)
      .build();
  }

  private class SseEventListener extends EventSourceListener {

    @Override
    public void onEvent(@NotNull EventSource eventSource, @Nullable String id, @Nullable String type, @NotNull String data) {
      System.out.println("event: " + data + ", time: " + LocalDateTime.now());
      processOnEvent(eventSource, type, data);
    }

    @Override
    public void onClosed(@NotNull EventSource eventSource) {
      processOnClose(eventSource);
    }

    @Override
    public void onFailure(@NotNull EventSource eventSource, @Nullable Throwable t, @Nullable Response response) {
      processOnFailure(eventSource, response);
    }

    @Override
    public void onOpen(@NotNull EventSource eventSource, @NotNull Response response) {
      System.out.println("SSE connection opened");
      reconnectAttempts.set(0);
    }

    private void processOnFailure(final EventSource eventSource, final Response response) {
      if (SseSubscriptionService.this.eventSource != eventSource) {
        System.out.println("Ignoring failure from old canceled SSE connection");
        return;
      }
      System.out.println("SSE connection failed: " + LocalDateTime.now());
      if (isIntentionalDisconnect.get()) {
        System.out.println("Intentional disconnect. Stopping retry.");
        return;
      }
      int code = (response != null) ? response.code() : -1;
      System.out.println("onFailure triggered. Code: " + code);
      eventSource.cancel();
      if (response != null && response.code() == CONFLICT_RESPONSE_CODE) {
        response.close();
        showForceNewSessionDialog();
      } else {
        if (reconnectAttempts.get() < SSE_MAX_RECONNECT_ATTEMPTS) {
          tryToReconnectSse();
        } else {
          reconnectAttempts.set(0);
        }
      }
    }

    private void tryToReconnectSse() {
      int attempt = reconnectAttempts.incrementAndGet();
      long delay = (long) Math.pow(2, attempt);
      System.out.println("Attempting to connect to backend " + attempt);
      sseReconnectTask = AppExecutorUtil.getAppScheduledExecutorService()
        .schedule(() -> startListening(false), delay, TimeUnit.SECONDS);
    }

    private void processOnClose(final EventSource eventSource) {
      if (SseSubscriptionService.this.eventSource != eventSource) {
        System.out.println("Ignoring onClose from old canceled SSE connection");
        return;
      }
      System.out.println("SSE connection closed");
      SseSubscriptionService.this.eventSource = null;
      sseReconnectTask = AppExecutorUtil.getAppScheduledExecutorService().schedule(() -> {
        startListening(false);
      }, 3, TimeUnit.SECONDS);
    }

    private void processOnEvent(final EventSource eventSource, final String type, final String data) {
      if (SseSubscriptionService.this.eventSource != eventSource) {
        System.out.println("Ignoring event from old canceled SSE connection");
        return;
      }
      String token = TokenServiceImpl.getInstance().getAccessToken();
      if (IDE_SSE_ACTION_TYPE.equals(type) && LOGOUT_EVENT.equals(data)) {
        handleLogoutEvent(eventSource);
      } else if (SUBSCRIPTION_SSE_EVENT_TYPE.equals(type) && REFRESH_EVENT.equals(data)) {
        handleRefreshEvent(token);
      } else if (INIT_SSE_TYPE.equals(type) && CONNECTED_EVENT.equals(data)) {
        handleConnectedEvent();
      }
    }

    private void handleLogoutEvent(final EventSource eventSource) {
      isIntentionalDisconnect.set(true);
      eventSource.cancel();
      ActionsUtil.logoutAction();
      System.out.println("~~~ SSE logout event received");
      messageBus.syncPublisher(SseEventMessageBusListener.TOPIC).onLogoutEvent();
    }

    private void handleRefreshEvent(final String token) {
      System.out.println("~~~ SSE refresh event received");
      AuthenticationServiceImpl.getInstance().checkSubscriptionRequest(token);
      messageBus.syncPublisher(SseEventMessageBusListener.TOPIC).onRefreshEvent();
    }

    private void handleConnectedEvent() {
      System.out.println("~~~~ SSE connection initialized");
      messageBus.syncPublisher(SseEventMessageBusListener.TOPIC).onSessionInitialized();
    }

    private void showForceNewSessionDialog() {
      if (!isSseReconnectDialogShowing.compareAndSet(false, true)) {
        return;
      }
      ApplicationManager.getApplication().invokeLater(() -> {
        try {
          isSseReconnectDialogShowing.set(true);
          System.out.println("showing force SSE dialog");
          SseReconnectDialog dialog = new SseReconnectDialog(
            SseDialogCreator.createActiveSessionPanel(),
            getForceSseSessionAction(),
            getDismissSseConnectionWithLogout()
          );
          dialog.setModal(false);
          dialog.show();
          isSseReconnectDialogShowing.set(false);
        } catch (Exception e) {
          e.printStackTrace();
        } finally {
          isSseReconnectDialogShowing.set(false);
        }
      }, ModalityState.NON_MODAL);
    }

    private Runnable getForceSseSessionAction() {
      return () -> {
        isSseReconnectDialogShowing.set(false);
        System.out.println("executing force SSE connection");
        reconnectAttempts.set(0);
        startListening(true);
      };
    }

    private Runnable getDismissSseConnectionWithLogout() {
      return () -> {
        isSseReconnectDialogShowing.set(false);
        System.out.println("dismissing SSE connection");
        isIntentionalDisconnect.set(true);
        ApplicationManager.getApplication().invokeLater(() -> {
          ActionsUtil.logoutAction();
          System.out.println("~~~ getDismissSseConnectionWithLogout: logout action executed");
          messageBus.syncPublisher(SseEventMessageBusListener.TOPIC).onLogoutEvent();
        });
      };
    }
  }
}
