// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.token;

import com.intellij.ide.authentication.http.RequestSender;
import com.intellij.ide.authentication.subscription.notify.SseEventMessageBusListener;
import com.intellij.ide.authentication.util.ActionsUtil;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;

import java.util.Map;

public final class TokenUtil {

  public static final String ACCESS_TOKEN_KEY = "AccessToken";
  public static final String REFRESH_TOKEN_KEY = "RefreshToken";

  public static void setNewJwtTokens(Map<String, String> tokensMap) {
    if (tokensMap.containsKey(ACCESS_TOKEN_KEY)) {
      String accessToken = tokensMap.get(ACCESS_TOKEN_KEY);
      System.out.println("[setNewJwtTokens] access token: " + accessToken);
      saveAccessToken(accessToken);
      saveRefreshTokenIfPresent(tokensMap);
    }
  }

  public static void saveAccessToken(String accessToken) {
    TokenServiceImpl.getInstance().saveAccessToken(accessToken);
  }

  public static void saveRefreshTokenIfPresent(Map<String, String> tokensMap) {
    if (tokensMap.containsKey(REFRESH_TOKEN_KEY)) {
      String refreshToken = tokensMap.get(REFRESH_TOKEN_KEY);
      System.out.println("refresh token: " + refreshToken);
      TokenServiceImpl.getInstance().saveRefreshToken(refreshToken);
    } else {
      System.err.println("Refresh token is missing");
    }
  }

  public static boolean checkAccessTokenIsNotExpiredOrRefresh() {
    System.out.println("checking access token expiration");
    if (TokenServiceImpl.getInstance().isAccessTokenExpired()) {
      System.out.println("access token expired");
      boolean refreshSuccessful = RequestSender.sendRefreshTokenRequest();
      if (!refreshSuccessful && LoginDetailsKeeper.getInstance().getIsLoggedIn()) {
        System.out.println("logout as refresh token request failed");
        ActionsUtil.logoutAction();
        System.out.println("~~~ checkAccessTokenExpiration: logout action executed");
        ApplicationManager.getApplication().getMessageBus().syncPublisher(SseEventMessageBusListener.TOPIC).onLogoutEvent();
      }
      return refreshSuccessful;
    }
    System.out.println("access token is not expired");
    return true;
  }

}
