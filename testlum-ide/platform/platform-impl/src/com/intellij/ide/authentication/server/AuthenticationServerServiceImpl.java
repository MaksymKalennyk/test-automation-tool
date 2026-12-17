// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.server;

import com.intellij.ide.authentication.subscription.service.AuthResultAction;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.ui.Messages;
import com.intellij.util.ConcurrencyUtil;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import static com.intellij.ide.authentication.server.AuthenticationServerUtil.*;

@Service
public final class AuthenticationServerServiceImpl implements AuthenticationServerService, Disposable {

  private final ScheduledExecutorService scheduler = ConcurrencyUtil.newSingleScheduledThreadExecutor("SseTimeoutExecutor");
  private HttpServer server;
  private ScheduledFuture<?> timeoutTask;

  public static AuthenticationServerService getInstance() {
    return ApplicationManager.getApplication().getService(AuthenticationServerServiceImpl.class);
  }

  @Override
  public int startAuthenticationServer(final AuthResultAction authResultAction, final String redirectUrl) {
    return startServer(new AuthenticationCallbackHandler(authResultAction, redirectUrl, this::stopServer));
  }

  /*
   * InetSocketAddress with port 0 gets us free port
   */
  private int startServer(final HttpHandler authResultAction) {
    stopServer();
    int attempts = 0;
    while (attempts < SERVER_RUN_ATTEMPTS) {
      try {
        server = HttpServer.create(new InetSocketAddress(LOOPBACK_ADDRESS, 0), 0);
        server.createContext(LOGIN_CALLBACK, authResultAction);
        server.setExecutor(null);
        server.start();
        scheduleTimeout();
        return server.getAddress().getPort();
      }
      catch (IOException e) {
        System.err.println("Cannot start server. Trying again...");
        attempts++;
      }
    }
    System.err.println("Failed to start the local server after " + SERVER_RUN_ATTEMPTS + " attempts. ");
    showFailedToStartServerError();
    return -1;
  }

  private static void showFailedToStartServerError() {
    ApplicationManager.getApplication().invokeLater(() -> {
      Messages.showErrorDialog(
        "Failed to process authentication",
        "Server Error"
      );
    });
  }

  private void scheduleTimeout() {
    if (timeoutTask != null && !timeoutTask.isDone()) {
      timeoutTask.cancel(false);
    }
    timeoutTask = scheduler.schedule(() -> {
      System.err.println("Login timeout. Stopping server");
      stopServer();
    }, LOGIN_TIMEOUT_SECONDS, TimeUnit.SECONDS);
  }

  @Override
  public void stopServer() {
    if (timeoutTask != null && !timeoutTask.isDone()) {
      timeoutTask.cancel(false);
    }
    if (server != null) {
      server.stop(0);
      server = null;
    }
  }

  @Override
  public void dispose() {
    stopServer();
    scheduler.shutdownNow();
  }
}
