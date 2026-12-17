// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.http;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellij.ide.BrowserUtil;
import com.intellij.ide.authentication.device.DeviceIdentifierStore;
import com.intellij.ide.authentication.device.DeviceInfoUtil;
import com.intellij.ide.authentication.token.TokenServiceImpl;
import com.intellij.ide.authentication.token.TokenUtil;
import com.intellij.ide.authentication.trial.service.TrialServiceDelegate;
import com.intellij.ide.authentication.userIdentifier.ClientUUIDManager;
import com.intellij.ide.authentication.util.ActionsUtil;
import com.intellij.ide.authentication.util.BuildOptionsDelegate;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.wm.impl.welcomeScreen.config.BuildConfigProperties;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.PromoCodeResponse;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionDetailsResponse;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static com.intellij.ide.authentication.http.HttpUtil.*;

public final class RequestSender {

  public static final String ACCESS_TOKEN_RESPONSE_FIELD = "accessToken";
  public static final String REFRESH_TOKEN_RESPONSE_FIELD = "refreshToken";;
  public static final String ACCESS_TOKEN_MISSING_MSG = "No JWT access token in response body";
  public static final String REFRESH_TOKEN_MISSING_MSG = "No JWT refresh token in response body";

  public static void sendUpdateTrialWithEmail(final String email) {
    OkHttpClient client = buildOkHttpClient();
    String deviceIdentifier = DeviceIdentifierStore.getInstance().getDeviceId().orElse(null);
    System.out.println("sending trial email update request for client: " + ClientUUIDManager.getClientUuid());
    String body = """
        {
          "clientUuid": "%s",
          "deviceIdentifier": "%s",
          "email": "%s"
        }
      """.formatted(ClientUUIDManager.getClientUuid(), deviceIdentifier, email);

    BuildOptionsDelegate buildOptionsProvider = getBuildOptionsProvider();
    String apiKeyValue = buildOptionsProvider.getTestlumWebsiteApiKeyHeaderValue();

    RequestBody requestBody = RequestBody.create(APPLICATION_JSON_MEDIA_TYPE, body);
    Request request = new Request.Builder()
      .url(buildOptionsProvider.getTestlumWebsiteBackendBaseUrl().concat(UPDATE_TRIAL_EMAIL_URL))
      .put(requestBody)
      .addHeader(API_KEY_HEADER_NAME, apiKeyValue)
      .build();

    try (Response response = client.newCall(request).execute()) {
      System.out.println("update trial email request has been send");
      if (response.isSuccessful()) {
        System.out.println("update trial email response is successful");
      } else {
        System.out.println("update trial email request failed");
      }
    } catch (IOException e) {
      System.err.println("error in sending update trial email request");
      e.printStackTrace();
    }
  }

  public static void redirectUserWithPromoCodeFlow(String path) {
    if (LoginDetailsKeeper.getInstance().getIsLoggedIn()
        && !LoginDetailsKeeper.getInstance().isHasActiveSubscription()
        && LoginDetailsKeeper.getInstance().getTrialEndedAt() != null) {
      TrialServiceDelegate trialService = ApplicationManager.getApplication().getService(TrialServiceDelegate.class);
      Optional<PromoCodeResponse> promoCodeResponse = trialService.sendCreatePromoCodeRequest(LoginDetailsKeeper.getInstance());
      if (promoCodeResponse.isPresent()) {
        path = path.concat("&promo=" + promoCodeResponse.get().getBody().getPromoCode());
      }
    }
    BuildOptionsDelegate options = getBuildOptionsProvider();
    if (options != null) {
      String baseUrl = options.getTestlumFrontendBaseUrl();
      final String finalPath = path;
      ApplicationManager.getApplication().invokeLater(() -> BrowserUtil.browse(baseUrl.concat(finalPath)));
    }
  }

  public static boolean checkPromoCodeAvailable() {
    OkHttpClient client = buildOkHttpClient();
    String clientUuid = ClientUUIDManager.getClientUuid();
    BuildOptionsDelegate buildOptionsProvider = getBuildOptionsProvider();
    String checkPromoCodeUrl = buildOptionsProvider.getTestlumWebsiteBackendBaseUrl()
      .concat(PROMO_CODE_CHECK_URL.concat("/").concat(clientUuid));

    Request request = new Request.Builder()
      .url(checkPromoCodeUrl)
      .get()
      .addHeader(API_KEY_HEADER_NAME, buildOptionsProvider.getTestlumWebsiteApiKeyHeaderValue())
      .build();
    try (Response response = client.newCall(request).execute()) {
      System.out.println("send check promo code request");
      if (response.isSuccessful()) {
        String responseBody = response.body().string();
        System.out.println("Response promo code availability response: " + responseBody);
        return parseCheckPromoCodeJsonResponse(responseBody);
      } else {
        System.err.println("failed in checking promo code");
      }
    } catch (IOException e) {
      System.err.println("error in checking promo code");
    }
    return false;
  }

  private static boolean parseCheckPromoCodeJsonResponse(final String responseBody) throws JsonProcessingException {
    JsonNode responseTree = new ObjectMapper().readTree(responseBody);
    if (Objects.isNull(responseTree) || Objects.isNull(responseTree.path("body"))) {
      return false;
    }
    JsonNode treeBodyNode = responseTree.path("body");
    if (Objects.isNull(treeBodyNode.path("isAvailable"))) {
      return false;
    }
    boolean isPromoAvailable = treeBodyNode.path("isAvailable").asBoolean();
    if (!isPromoAvailable) {
      System.out.println("promo code is unavailable");
      return false;
    }
    JsonNode promoCodeResponse = treeBodyNode.path("promoCode");
    if (Objects.nonNull(promoCodeResponse) && LoginDetailsKeeper.getInstance().getIsLoggedIn()) {
      System.out.println("user logged in with email: " + LoginDetailsKeeper.getInstance().getEmail());
      String emailOfLoggedInUser = LoginDetailsKeeper.getInstance().getEmail();
      JsonNode emailNode = promoCodeResponse.path("email");
      if (Objects.nonNull(emailNode) && !emailOfLoggedInUser.equals(emailNode.asText())) {
        System.out.println("emails are not the same. returning false promo check. email from promo: " + emailNode.asText());
        return false;
      }
    }
    System.out.println("promo code available, returning true");
    return true;
  }

  public static Map<String, String> sendExchangeActivationCodeRequest(final String activationCode) {
    OkHttpClient client = buildOkHttpClient();
    String exchangeActivationCodeUrl = BuildConfigProperties.INSTANCE.getTestlumWebsiteBackendBaseUrl() + "/token/activation/code/exchange";
    String body = """
      {
        "activationCode": "%s"
      }
      """.formatted(activationCode);
    RequestBody requestBody = RequestBody.create(APPLICATION_JSON_MEDIA_TYPE, body);
    Request request = new Request.Builder()
      .url(exchangeActivationCodeUrl)
      .post(requestBody)
      .header(API_KEY_HEADER_NAME, BuildConfigProperties.INSTANCE.getTestlumWebsiteApiKeyHeaderValue())
      .build();
    try (Response response = client.newCall(request).execute()) {
      if (response.code() == 200) {
        return parseJwtTokenResponse(response);
      } else {
        ActionsUtil.showActivationCodeErrorMessage();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return Map.of();
  }

  private static Map<String, String> parseJwtTokenResponse(final Response response) throws IOException {
    Map<String, String> tokensMap = new HashMap<>();
    String responseBody = response.body().string();
    System.out.println("received token body: " + responseBody);
    JsonNode responseTree = new ObjectMapper().readTree(responseBody);
    JsonNode jsonBodyNode = responseTree.path("body");
    if (Objects.isNull(jsonBodyNode)) {
      System.err.println("No JWT response body");
      return Map.of();
    }
    fetchTokenFromResponse(jsonBodyNode, ACCESS_TOKEN_RESPONSE_FIELD, TokenUtil.ACCESS_TOKEN_KEY, tokensMap, ACCESS_TOKEN_MISSING_MSG);
    fetchTokenFromResponse(jsonBodyNode, REFRESH_TOKEN_RESPONSE_FIELD, TokenUtil.REFRESH_TOKEN_KEY, tokensMap, REFRESH_TOKEN_MISSING_MSG);
    return tokensMap;
  }

  public static Optional<SubscriptionDetailsResponse> sendSubscriptionCheckRequest(String accessToken) {
    if (!TokenUtil.checkAccessTokenIsNotExpiredOrRefresh()) {
      return Optional.empty();
    }
    OkHttpClient client = new OkHttpClient();
    String subscriptionCheckUrl = BuildConfigProperties.INSTANCE.getTestlumWebsiteBackendBaseUrl() + CHECK_SUBSCRIPTION_STATUS_URL;
    Request request = new Request.Builder()
      .url(subscriptionCheckUrl)
      .get()
      .header(IDE_ACCESS_TOKEN_HEADER, BEARER + accessToken)
      .build();
    try (Response response = client.newCall(request).execute()) {
      if (response.code() == 200) {
        String jsonResponse = response.body().string();
        System.out.println("subscription check response: " + jsonResponse);
        return Optional.of(new ObjectMapper().readValue(jsonResponse, SubscriptionDetailsResponse.class));
      } else {
        return Optional.empty();
      }
    } catch (IOException e) {
      System.err.println("Error in checking subscription");
      e.printStackTrace();
      UIUtils.executeSafelyInEDTSynchronously(
        () -> Messages.showErrorDialog("Error in checking subscription. Please try again", "Authentication error"));
      return Optional.empty();
    }
  }

  public static boolean sendRefreshTokenRequest() {
    OkHttpClient client = buildOkHttpClient();
    String refreshTokenUrl = BuildConfigProperties.INSTANCE.getTestlumWebsiteBackendBaseUrl() + REFRESH_TOKEN_URL;
    String refreshToken = TokenServiceImpl.getInstance().getRefreshToken();
    if (refreshToken == null) {
      return false;
    }
    String refreshTokenPayload = """
                    {
                      "refreshToken": "%s"
                    }
                  """.formatted(refreshToken);
    RequestBody requestBody = RequestBody.create(APPLICATION_JSON_MEDIA_TYPE, refreshTokenPayload);
    Request request = new Request.Builder()
      .url(refreshTokenUrl)
      .header(API_KEY_HEADER_NAME, BuildConfigProperties.INSTANCE.getTestlumWebsiteApiKeyHeaderValue())
      .post(requestBody)
      .build();
    try (Response response = client.newCall(request).execute()) {
      if (response.code() == 200) {
        System.out.println("refresh token response is 200");
        Map<String, String> tokensMap = parseJwtTokenResponse(response);
        TokenUtil.setNewJwtTokens(tokensMap);
        return tokensMap.containsKey(TokenUtil.ACCESS_TOKEN_KEY);
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    System.out.println("refresh token request failed");
    return false;
  }

  public static Map<String, String> sendExchangeAuthorizationCodeRequest(final String authorizationCode, final String verificationCode) {
    OkHttpClient client = buildOkHttpClient();
    String authorizationCodeExchangeUrl = BuildConfigProperties.INSTANCE.getTestlumWebsiteBackendBaseUrl() +
                                          EXCHANGE_AUTHENTICATION_CODE_URL;
    System.out.println("sent PKCE to backend: " + verificationCode);
    String exchangeTokenPayload = """
                    {
                      "authorizationCode": "%s",
                      "verificationCode": "%s"
                    }
                  """.formatted(authorizationCode, verificationCode);
    RequestBody requestBody = RequestBody.create(APPLICATION_JSON_MEDIA_TYPE, exchangeTokenPayload);
    Request request = new Request.Builder()
      .url(authorizationCodeExchangeUrl)
      .header(API_KEY_HEADER_NAME, BuildConfigProperties.INSTANCE.getTestlumWebsiteApiKeyHeaderValue())
      .post(requestBody)
      .build();
    try (Response response = client.newCall(request).execute()) {
      if (response.code() == 200) {
        return parseJwtTokenResponse(response);
      } else {
        ActionsUtil.showAuthenticationCodeErrorMessage();
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return Map.of();
  }

  public static void sendUnsubscribeOnSseRequest() {
    if (!TokenUtil.checkAccessTokenIsNotExpiredOrRefresh()) {
      return;
    }
    OkHttpClient client = buildOkHttpClient();
    System.out.println("sending unsubscribe event");

    String token = TokenServiceImpl.getInstance().getAccessToken();

    String payload = """
      {
        "clientUuid": "%s",
        "deviceIdentifier": "%s"
      }
      """.formatted(ClientUUIDManager.getClientUuid(), DeviceIdentifierStore.getInstance().getDeviceId().orElse(null));
    RequestBody requestBody = RequestBody.create(APPLICATION_JSON_MEDIA_TYPE, payload);
    Request request = new Request.Builder()
      .url(getBuildOptionsProvider().getTestlumWebsiteBackendBaseUrl().concat(SSE_UNSUBSCRIBE_URL))
      .post(requestBody)
      .addHeader(IDE_ACCESS_TOKEN_HEADER, BEARER + token)
      .build();

    try (Response response = client.newCall(request).execute()) {
      if (response.isSuccessful()) {
        System.out.println("unsubscribed");
      } else {
        System.out.println("unsubscribe request failed");
      }
    } catch (IOException e) {
      System.out.println("error on unsubscribe request");
    }
  }

  public static void sendIdeEventRequest(final String eventType) {
    OkHttpClient client = buildOkHttpClient();
    Map<String, String> userDetails = new HashMap<>();
    userDetails.put("clientUuid", ClientUUIDManager.getClientUuid());
    DeviceIdentifierStore.getInstance().getDeviceId().ifPresent(deviceId -> {
      userDetails.put("deviceIdentifier", deviceId);
    });
    if (LoginDetailsKeeper.getInstance().getIsLoggedIn()) {
      userDetails.put("email", LoginDetailsKeeper.getInstance().getEmail());
    }
    Map<String, Object> rootRequestObj = Map.of(
      "userDetails", userDetails,
      "eventType", eventType,
      "platformName", DeviceInfoUtil.getPlatformName(),
      "ideVersion", DeviceInfoUtil.getIdeVersion()
    );
    try {
      String payload = new ObjectMapper().writeValueAsString(rootRequestObj);
      RequestBody requestBody = RequestBody.create(APPLICATION_JSON_MEDIA_TYPE, payload);
      Request request = new Request.Builder()
        .url(getBuildOptionsProvider().getTestlumWebsiteBackendBaseUrl().concat("/statistics/ide/event"))
        .post(requestBody)
        .addHeader(API_KEY_HEADER_NAME, getBuildOptionsProvider().getTestlumWebsiteApiKeyHeaderValue())
        .build();
      client.newCall(request).execute().close();
    }
    catch (IOException ignored) {

    }
  }

  public static BuildOptionsDelegate getBuildOptionsProvider() {
    return ApplicationManager.getApplication().getService(BuildOptionsDelegate.class);
  }

  public static OkHttpClient buildOkHttpClient() {
    return new OkHttpClient.Builder()
      .connectTimeout(2, TimeUnit.SECONDS)
      .writeTimeout(2, TimeUnit.SECONDS)
      .readTimeout(2, TimeUnit.SECONDS)
      .build();
  }

  private static void fetchTokenFromResponse(final JsonNode jsonBodyNode, final String responseField, final String tokenKey,
                                             final Map<String, String> tokensMap, final String logMessage) {
    JsonNode jsonAccessTokenNode = jsonBodyNode.path(responseField);
    if (Objects.nonNull(jsonAccessTokenNode) && StringUtils.isNotBlank(jsonAccessTokenNode.asText())) {
      System.out.println("from: token " + tokenKey + " is available: " + jsonAccessTokenNode.asText());
      tokensMap.put(tokenKey, jsonAccessTokenNode.asText());
    } else {
      System.err.println(logMessage);
    }
  }
}
