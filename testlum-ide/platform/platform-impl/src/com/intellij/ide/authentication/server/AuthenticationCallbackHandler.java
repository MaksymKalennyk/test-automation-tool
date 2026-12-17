// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.server;

import com.intellij.ide.authentication.subscription.dto.LoginServerCallbackDto;
import com.intellij.ide.authentication.subscription.service.AuthResultAction;
import com.intellij.ide.authentication.trial.service.TrialServiceDelegate;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.PromoCodeResponse;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import io.netty.handler.codec.http.HttpResponseStatus;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.intellij.ide.authentication.server.AuthenticationServerUtil.*;

public final class AuthenticationCallbackHandler implements HttpHandler {

  private final AuthResultAction authResultAction;
  // NOTE: redirect URL could be null
  private final String redirectUrl;
  private final Runnable stopServerAction;

  public AuthenticationCallbackHandler(final AuthResultAction authResultAction,
                                       final String redirectUrl,
                                       final Runnable stopServerAction) {
    this.authResultAction = authResultAction;
    this.redirectUrl = redirectUrl;
    this.stopServerAction = stopServerAction;
  }

  @Override
  public void handle(final HttpExchange exchange) throws IOException {
    try {
      String query = exchange.getRequestURI().getQuery();
      if (query == null || query.contains("error")) {
        sendErrorResponsePage(exchange, query);
        return;
      }
      Map<String, String> params = parseQuery(query);
      authResultAction.onCodeReceived(new LoginServerCallbackDto(query, params));
      String enrichedRedirectUrl = setPromoCodeForUrl();
      if (enrichedRedirectUrl != null && !LoginDetailsKeeper.getInstance().isHasActiveSubscription()) {
        redirectUserToCheckoutWithPromoCode(exchange, enrichedRedirectUrl);
      } else {
        sendResponse(exchange, formatHtmlResponse(true));
      }
    } catch (Exception e) {
      sendResponse(exchange, formatHtmlResponse(false));
      e.printStackTrace();
    } finally {
      exchange.close();
      ApplicationManager.getApplication().executeOnPooledThread(stopServerAction);
    }
  }

  private void redirectUserToCheckoutWithPromoCode(final HttpExchange exchange,
                                                   final String enrichedRedirectUrl) throws IOException {
    exchange.getResponseHeaders().add(LOCATION_HEADER, enrichedRedirectUrl);
    exchange.sendResponseHeaders(REDIRECT_URL_RESPONSE_CODE, -1);
  }

  private String setPromoCodeForUrl() {
    if (checkInternallyWhetherToCheckForPromoCode()) {
      TrialServiceDelegate trialService = getTrialServiceProvider();
      if (trialService == null) {
        System.err.println("Error in creating trial service provider");
        return redirectUrl;
      }
      Optional<PromoCodeResponse> promoCodeResponse = trialService.sendCreatePromoCodeRequest(LoginDetailsKeeper.getInstance());
      if (promoCodeResponse.isPresent() && promoCodeResponse.get().getBody() != null &&
          promoCodeResponse.get().getBody().getPromoCode() != null) {
        String promoCode = promoCodeResponse.get().getBody().getPromoCode();
        System.err.println("Successful response on promo code: " + promoCode);
        return redirectUrl.concat("&promo=" + promoCode);
      }
    }
    return redirectUrl;
  }

  private static TrialServiceDelegate getTrialServiceProvider() {
    return ApplicationManager.getApplication().getService(TrialServiceDelegate.class);
  }

  private boolean checkInternallyWhetherToCheckForPromoCode() {
    return redirectUrl != null && LoginDetailsKeeper.getInstance().getIsLoggedIn()
           && !LoginDetailsKeeper.getInstance().isHasActiveSubscription()
           && LoginDetailsKeeper.getInstance().getTrialEndedAt() != null;
  }

  private void sendErrorResponsePage(final HttpExchange exchange, final String query) throws IOException {
    sendResponse(exchange, formatHtmlResponse(false));
    // only for logging purpose; will be removed
    String errorMessage = query == null || !query.contains("error=") ? "no_message" : query.substring(query.indexOf("error"));
    System.err.println("Login attempt failed - error status with message: " + errorMessage);
  }

  private void sendResponse(final HttpExchange exchange, final String response) throws IOException {
    byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
    exchange.sendResponseHeaders(HttpResponseStatus.OK.code(), responseBytes.length);
    try (OutputStream os = exchange.getResponseBody()) {
      os.write(responseBytes);
    }
  }

  private Map<String, String> parseQuery(final String query) {
    Map<String, String> queryParams = new HashMap<>();
    if (query == null) {
      return queryParams;
    }
    String[] pairs = query.split("&");
    for (String pair : pairs) {
      int idx = pair.indexOf("=");
      if (idx > 0) {
        try {
          String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
          String value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
          queryParams.put(key, value);
        } catch (IllegalArgumentException e) {
          System.err.println("Wrong authorization code response");
        }
      }
    }
    return queryParams;
  }
}
