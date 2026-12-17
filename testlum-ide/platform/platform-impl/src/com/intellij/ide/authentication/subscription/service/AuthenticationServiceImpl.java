// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.service;

import com.intellij.ide.BrowserUtil;
import com.intellij.ide.authentication.http.RequestSender;
import com.intellij.ide.authentication.server.AuthenticationServerService;
import com.intellij.ide.authentication.server.AuthenticationServerServiceImpl;
import com.intellij.ide.authentication.subscription.dto.JwtClaimsDto;
import com.intellij.ide.authentication.subscription.dto.LoginServerCallbackDto;
import com.intellij.ide.authentication.subscription.notify.SseSubscriptionService;
import com.intellij.ide.authentication.token.TokenUtil;
import com.intellij.ide.authentication.userIdentifier.ClientUUIDManager;
import com.intellij.ide.authentication.util.NotificationScheduler;
import com.intellij.ide.authentication.util.AesEncryptorDelegate;
import com.intellij.ide.authentication.util.BuildOptionsDelegate;
import com.intellij.ide.authentication.util.IdeJwtParserUtil;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionDetailsResponse;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionType;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionValidationResult;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.validator.SubscriptionValidator;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static com.intellij.ide.authentication.http.HttpUtil.LOGIN_FRONTEND_URL;

@Service
public final class AuthenticationServiceImpl implements AuthenticationService {

  public static AuthenticationService getInstance() {
    return ApplicationManager.getApplication().getService(AuthenticationServiceImpl.class);
  }

  @Override
  public void loginUser(final Runnable updateUiAction, final String redirectUrl) {
    BuildOptionsDelegate options = ApplicationManager.getApplication().getService(BuildOptionsDelegate.class);
    String fullRedirectUrl = (options != null && redirectUrl != null)
            ? options.getTestlumFrontendBaseUrl().concat(redirectUrl)
            : null;
    ApplicationManager.getApplication().executeOnPooledThread(() -> {
      processAuthenticationWithCallbackServer(updateUiAction, fullRedirectUrl);
    });
  }

  private void processAuthenticationWithCallbackServer(final Runnable updateUiAction, final String redirectUrl) {
    AuthenticationServerService authService = AuthenticationServerServiceImpl.getInstance();
    try {
      String sessionId = UUID.randomUUID().toString();

      String verificationCode = UUID.randomUUID().toString();
      System.out.println("generated raw PKCE: " + verificationCode);

      String encryptedPKCE = getEncryptedPKCE(verificationCode);
      System.out.println("sent encrypted PKCE: " + encryptedPKCE);

      AtomicReference<String> userStateCode = new AtomicReference<>();

      int port = authService.startAuthenticationServer(
        getAuthenticationResponseAction(updateUiAction, userStateCode, verificationCode), redirectUrl);

      System.out.println("port: " + port);
      if (port == -1) {
        return;
      }

      userStateCode.set(getUserAuthenticationCode(sessionId, port));
      System.out.println("sent session code: " + userStateCode.get());

      String loginUrl = getFrontendLoginUrl(userStateCode, encryptedPKCE);
      System.out.println("formatted login redirect url: " + loginUrl);
      ApplicationManager.getApplication().invokeLater(() -> BrowserUtil.browse(loginUrl), ModalityState.any());
    } catch (Exception e) {
      System.err.println("Cannot start server");
      showServerErrorMessage();
    }
  }

  @Override
  public void loginUserWithActivationCode(final String activationCode, final Runnable updateUiAction) {
    System.out.println("activation code: " + activationCode);
    Map<String, String> tokensMap = RequestSender.sendExchangeActivationCodeRequest(activationCode);
    if (!tokensMap.isEmpty()) {
      processExchangeCodeResponse(tokensMap);
      ApplicationManager.getApplication().invokeLater(updateUiAction, ModalityState.any());
    }
  }

  @Override
  public boolean checkSubscriptionRequest(final String accessToken) {
    System.out.println("checking subscription");
    Optional<JwtClaimsDto> jwtClaimsDtoOpt = IdeJwtParserUtil.parseJwtToken(accessToken);
    if (jwtClaimsDtoOpt.isEmpty()) {
      System.err.println("Error in parsing JWT token");
      return false;
    }
    JwtClaimsDto jwtClaimsDto = jwtClaimsDtoOpt.get();
    Optional<SubscriptionDetailsResponse> subscriptionResponseOpt = RequestSender.sendSubscriptionCheckRequest(accessToken);
    if (subscriptionResponseOpt.isEmpty()) {
      disableSubscriptionInternally(jwtClaimsDto);
      System.err.println("No active subscription");
      return false;
    } else {
      return checkAndUpdateSubscriptionInternally(subscriptionResponseOpt.get(), jwtClaimsDto);
    }
  }

  private static String getEncryptedPKCE(String verificationCode) {
    AesEncryptorDelegate aesEncryptor = ApplicationManager.getApplication().getService(AesEncryptorDelegate.class);
    return aesEncryptor.encryptCode(verificationCode);
  }

  private static String getFrontendLoginUrl(final AtomicReference<String> userStateCode, final String encryptedPKCE) {
    return RequestSender.getBuildOptionsProvider().getTestlumFrontendBaseUrl()
      .concat(LOGIN_FRONTEND_URL)
      .concat("?sessionCode=").concat(userStateCode.get())
      .concat("&verificationCode=").concat(encryptedPKCE)
      .concat("&deviceId=").concat(ClientUUIDManager.getClientUuid());
  }

  private AuthResultAction getAuthenticationResponseAction(final Runnable updateUiAction,
                                                           final AtomicReference<String> userStateCode,
                                                           final String verificationCode) {
    return new AuthResultAction() {
      @Override
      public void onCodeReceived(final LoginServerCallbackDto response) {
        System.out.println("Received body: " + response.getResponseBody());
        String authCode = response.getParams().get("code");
        String sessionState = response.getParams().get("state");
        if (userStateCode.get().equals(sessionState)) {
          processLoginWithAuthorizationCode(authCode, verificationCode);
          ApplicationManager.getApplication().invokeLater(updateUiAction, ModalityState.any());
        }
      }

      @Override
      public void onError(final String message) {
        System.err.println("Auth failed: " + message);
        showServerErrorMessage();
      }
    };
  }

  private void processExchangeCodeResponse(Map<String, String> tokensMap) {
    if (tokensMap.containsKey(TokenUtil.ACCESS_TOKEN_KEY)) {
      String accessToken = tokensMap.get(TokenUtil.ACCESS_TOKEN_KEY);
      System.out.println("[processExchangeCodeResponse] access token: " + accessToken);
      TokenUtil.saveAccessToken(accessToken);
      TokenUtil.saveRefreshTokenIfPresent(tokensMap);
      boolean subscriptionActive = checkSubscriptionRequest(accessToken);
      if (subscriptionActive) {
        RequestSender.sendIdeEventRequest("LOGIN_WITH_SUBSCRIPTION");
      }
      ApplicationManager.getApplication().invokeLater(() -> {
        ApplicationManager.getApplication().getService(SseSubscriptionService.class).startListening(false);
      });
    } else {
      showAuthenticationErrorMessage().run();
    }
  }

  private static void showServerErrorMessage() {
    UIUtils.executeSafelyInEDTSynchronously(() -> Messages
      .showErrorDialog("Cannot process authentication. Please try again", "Authentication error"));
  }

  private static Runnable showAuthenticationErrorMessage() {
    return () -> UIUtils.executeSafelyInEDTSynchronously(() ->
        Messages.showErrorDialog("Error in authentication. Please try again", "Authentication error"));
  }

  private void processLoginWithAuthorizationCode(final String authorizationCode, final String verificationCode) {
    if (authorizationCode == null) {
      return;
    }
    Map<String, String> tokensMap = RequestSender.sendExchangeAuthorizationCodeRequest(authorizationCode, verificationCode);
    processExchangeCodeResponse(tokensMap);
  }

  private static boolean checkAndUpdateSubscriptionInternally(final SubscriptionDetailsResponse subscriptionResponse,
                                                           final JwtClaimsDto jwtClaimsDto) {
    SubscriptionValidationResult validationResult = SubscriptionValidator.validateSubscription(subscriptionResponse);
    if (validationResult == null) {
      System.err.println("Subscription is invalid");
      return false;
    }
    SubscriptionType type = getSubscriptionTypeFromResponse(subscriptionResponse);
    LocalDateTime expirationDate = getExpirationDateFromResponse(subscriptionResponse);
    System.out.println(validationResult.isValid() ? "subscription active" : "subscription not active");
    enableSubscriptionInternally(jwtClaimsDto, expirationDate, type, validationResult.isValid());
    NotificationScheduler.getInstance().scheduleNotification(validationResult.getMessage());
    return validationResult.isValid();
  }

  private static SubscriptionType getSubscriptionTypeFromResponse(final SubscriptionDetailsResponse subscriptionResponse) {
    String statusFromResponse = subscriptionResponse.getBody().getStatus();
    return statusFromResponse != null ? SubscriptionType.fromValue(statusFromResponse) : null;
  }

  private static LocalDateTime getExpirationDateFromResponse(final SubscriptionDetailsResponse subscriptionResponse) {
    String expirationDateFromResponse = subscriptionResponse.getBody().getExpiredAt();
    return expirationDateFromResponse != null ? LocalDateTime.parse(expirationDateFromResponse) : null;
  }

  private static void disableSubscriptionInternally(final JwtClaimsDto jwtClaimsDto) {
    LoginDetailsKeeper.updateLoginDetails(
      jwtClaimsDto.getEmail(),
      jwtClaimsDto.getUsername(),
      true,
      LoginDetailsKeeper.getInstance().isTrialActive(),
      false,
      LoginDetailsKeeper.getInstance().getTrialEndedAt(),
      null,
      null
    );
  }

  private static void enableSubscriptionInternally(final JwtClaimsDto jwtClaimsDto, final LocalDateTime expirationDate,
                                                   final SubscriptionType type, final boolean subscriptionValid) {
    LoginDetailsKeeper.updateLoginDetails(
      jwtClaimsDto.getEmail(),
      jwtClaimsDto.getUsername(),
      true,
      LoginDetailsKeeper.getInstance().isTrialActive(),
      subscriptionValid,
      LoginDetailsKeeper.getInstance().getTrialEndedAt(),
      expirationDate,
      type
    );
  }

  private String getUserAuthenticationCode(final String sessionId, final int port) {
    AesEncryptorDelegate aesEncryptor = ApplicationManager.getApplication().getService(AesEncryptorDelegate.class);
    return aesEncryptor.encryptCode(sessionId + ":" + port);
  }

}
