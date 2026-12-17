// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellij.ide.authentication.device.DeviceIdentifierStore;
import com.intellij.ide.authentication.token.TokenServiceImpl;
import com.intellij.ide.authentication.token.TokenUtil;
import com.intellij.ide.authentication.trial.action.ShowTrialDialogAction;
import com.intellij.ide.authentication.trial.service.TrialServiceDelegate;
import com.intellij.ide.authentication.userIdentifier.ClientUUIDManager;
import com.intellij.ide.authentication.util.BuildOptionsDelegate;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.ide.recorder.auth.AuthenticationInfo;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.PromoCodeResponse;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionDetailsResponse;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.encryption.EncryptionUtils;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static com.intellij.ide.authentication.http.HttpUtil.API_KEY_HEADER_NAME;
import static com.intellij.ide.authentication.http.HttpUtil.BEARER;
import static com.intellij.ide.authentication.http.HttpUtil.APPLICATION_JSON_MEDIA_TYPE;
import static com.intellij.ide.authentication.http.HttpUtil.IDE_ACCESS_TOKEN_HEADER;
import static com.intellij.ide.recorder.util.constant.HttpUtil.CHECK_SUBSCRIPTION_ENDPOINT;
import static com.intellij.ide.recorder.util.constant.HttpUtil.API_KEY_VALUE;
import static com.intellij.ide.recorder.util.constant.HttpUtil.CREATE_PROMO_CODE_ENDPOINT;
import static com.intellij.ide.recorder.util.constant.HttpUtil.GET_PROMO_CODE_AFTER_TRIAL_ENDPOINT;
import static com.intellij.ide.recorder.util.constant.HttpUtil.IDE_EVENT_ENDPOINT;
import static com.intellij.ide.recorder.util.constant.HttpUtil.SEND_TEST_SUMMARY_ENDPOINT;
import static com.intellij.ide.recorder.util.constant.HttpUtil.LOGIN_ENDPOINT;
import static com.intellij.ide.recorder.util.constant.HttpUtil.BASE_SERVER_URL;
import static com.intellij.ide.recorder.util.constant.HttpUtil.LOCATOR_API_URL;
import static com.intellij.ide.recorder.util.constant.HttpUtil.LOGIN_HISTORY_ENDPOINT;

//todo refactor
public class RequestSender {

  public static final String FIND_TRIAL_URL = "/subscription/trial";
  private final ObjectMapper objectMapper = new ObjectMapper();

  public SubscriptionDetailsResponse sendSubscriptionCheckRequest(final String email) {
    if (!TokenUtil.checkAccessTokenIsNotExpiredOrRefresh()) {
      return null;
    }
    String token = TokenServiceImpl.getInstance().getAccessToken();
    String encryptedEmail = EncryptionUtils.encryptEmail(email);
    OkHttpClient client = buildHttpClient();
    Request request = new Request.Builder()
      .url(CHECK_SUBSCRIPTION_ENDPOINT)
      .get()
      .addHeader(API_KEY_HEADER_NAME, encryptedEmail)
      .addHeader(IDE_ACCESS_TOKEN_HEADER, BEARER + token)
      .build();
    try (Response response = client.newCall(request).execute()) {
      if (response.code() == 200) {
        String jsonResponse = response.body().string();
        System.out.println("checking user's subscription: " + jsonResponse);
        return objectMapper.readValue(jsonResponse, SubscriptionDetailsResponse.class);
      }
      System.out.println("error in checking subscription: " + response.body().string());
      return null;
    }
    catch (IOException e) {
      UIUtils.executeSafelyInEDTSynchronously(() -> {
        Messages.showErrorDialog("Server is temporarily unavailable ", "Internal server error");
      });
      return null;
    }
  }

  public Optional<PromoCodeResponse> sendCreatePromoCodeRequest(final String email) {
    if (!TokenUtil.checkAccessTokenIsNotExpiredOrRefresh()) {
      return Optional.empty();
    }
    OkHttpClient client = buildHttpClient();
    String payload = String.format("""
                                     {
                                       "email": "%s",
                                       "clientUuid": "%s",
                                       "deviceIdentifier": "%s"
                                     }""", email,
                                   ClientUUIDManager.getClientUuid(),
                                   DeviceIdentifierStore.getInstance().getDeviceId().orElse(null));
    RequestBody requestBody = RequestBody.create(APPLICATION_JSON_MEDIA_TYPE, payload);
    Request request = new Request.Builder()
      .url(CREATE_PROMO_CODE_ENDPOINT)
      .post(requestBody)
      .addHeader(IDE_ACCESS_TOKEN_HEADER, BEARER + TokenServiceImpl.getInstance().getAccessToken())
      .addHeader(API_KEY_HEADER_NAME, API_KEY_VALUE)
      .build();
    try (Response response = client.newCall(request).execute()) {
      String responseBody = response.body().string();
      if (response.code() == 200) {
        PromoCodeResponse promoCodeResponse = objectMapper.readValue(responseBody, PromoCodeResponse.class);
        return Optional.ofNullable(promoCodeResponse);
      } else if (isPromoCodePresentForClient(response, responseBody) || isPromoCodeUsedByUser(response, responseBody)){
        return sendGetPromoCodeRequest();
      }
      return Optional.empty();
    }
    catch (IOException e) {
      return Optional.empty();
    }
  }

  private static boolean isPromoCodePresentForClient(Response response, String responseBody) {
    return response.code() == 409 && responseBody.contains("TRIAL_PROMO_CODE_ALREADY_PRESENT");
  }

  private static boolean isPromoCodeUsedByUser(Response response, String responseBody) {
    return response.code() == 400 && responseBody.contains("ALREADY_USED_PROMO_CODE");
  }

  private Optional<PromoCodeResponse> sendGetPromoCodeRequest() {
    OkHttpClient client = buildHttpClient();
    Request request = new Request.Builder()
      .url(GET_PROMO_CODE_AFTER_TRIAL_ENDPOINT)
      .get()
      .addHeader(IDE_ACCESS_TOKEN_HEADER, BEARER + TokenServiceImpl.getInstance().getAccessToken())
      .build();
    try (Response response = client.newCall(request).execute()) {
      if (response.code() == 200) {
        String jsonResponse = response.body().string();
        PromoCodeResponse promoCodeResponse = objectMapper.readValue(jsonResponse, PromoCodeResponse.class);
        return Optional.ofNullable(promoCodeResponse);
      }
      return Optional.empty();
    }
    catch (IOException e) {
      return Optional.empty();
    }
  }

  public boolean sendLoginRequestToTestlumWebsite(final String userKey, final String password) {
    String userKeyType = userKey.startsWith("+") ? "PHONE_NUMBER" : "EMAIL";
    OkHttpClient client = buildHttpClient();
    String payload = String.format("""
                                     {
                                       "userKey": "%s",
                                       "password": "%s",
                                       "userKeyType": "%s"
                                     }""", userKey, password, userKeyType);
    RequestBody requestBody = RequestBody.create(APPLICATION_JSON_MEDIA_TYPE, payload);
    Request request = new Request.Builder()
      .url(LOGIN_ENDPOINT)
      .post(requestBody)
      .build();
    try (Response response = client.newCall(request).execute()) {
      if (response.code() == 200) {
        com.intellij.ide.authentication.http.RequestSender.sendIdeEventRequest("LOGIN_WITH_SUBSCRIPTION");
        return true;
      }
      return false;
    }
    catch (IOException e) {
      UIUtils.executeSafelyInEDTSynchronously(() -> {
        Messages.showErrorDialog("Server is temporarily unavailable ", "Internal server error");
      });
      return false;
    }
  }

  public void sendFindTrialOrCreateRequest() {
    OkHttpClient client = buildHttpClient();
    String clientUuid = ClientUUIDManager.getClientUuid();
    String deviceIdentifier = DeviceIdentifierStore.getInstance().getDeviceId().orElse(null);
    System.out.println("Fetching trial for client UUID: " + clientUuid);
    BuildOptionsDelegate buildOptionsProvider = ApplicationManager.getApplication().getService(BuildOptionsDelegate.class);
    String findTrialUrl = FIND_TRIAL_URL.concat("/").concat(clientUuid);
    if (deviceIdentifier != null) {
      findTrialUrl = findTrialUrl.concat("?deviceIdentifier=" + deviceIdentifier);
    }
    Request request = new Request.Builder()
      .url(buildOptionsProvider.getTestlumWebsiteBackendBaseUrl().concat(findTrialUrl))
      .get()
      .addHeader(API_KEY_HEADER_NAME, API_KEY_VALUE)
      .build();

    try (Response response = client.newCall(request).execute()) {
      System.out.println("Send find trial request");
      if (response.isSuccessful()) {
        System.out.println("Find trial request succeed");
        boolean isTrialFound = setSubscriptionData(response);
        if (!isTrialFound) {
          TrialServiceDelegate trialServiceDelegate = ApplicationManager.getApplication().getService(TrialServiceDelegate.class);
          boolean trialActivated = trialServiceDelegate.activateTrial();
          setTrialDialogShowProperty(trialActivated);
        }
      } else {
        System.err.println("failed in fetching trial");
      }
    } catch (IOException e) {
      System.err.println("error in fetching trial");
      e.printStackTrace();
    }
  }

  private static void setTrialDialogShowProperty(final boolean trialActivated) {
    if (trialActivated) {
      PropertiesComponent.getInstance().setValue(ShowTrialDialogAction.TRIAL_ACTIVATED_KEY, true);
    } else {
      PropertiesComponent.getInstance().setValue(ShowTrialDialogAction.TRIAL_ACTIVATED_KEY, false);
    }
  }

  private static boolean setSubscriptionData(final Response response) throws IOException {
    String bodyStr = response.body().string();
    JsonNode responseTree = new ObjectMapper().readTree(bodyStr);
    System.out.println("set trial body:" + bodyStr);
    JsonNode bodyNode = responseTree.get("body");
    if (bodyNode == null || bodyNode.get("isPresent") == null) {
      return false;
    }
    boolean isTrialFound = bodyNode.get("isPresent").asBoolean();
    Optional<JsonNode> expTimeNode = Optional.ofNullable(bodyNode.get("expiredAt"));
    if (isTrialFound && expTimeNode.isPresent()) {
      LocalDateTime expTime = expTimeNode
        .map(JsonNode::asText)
        .map(LocalDateTime::parse)
        .orElse(LoginDetailsKeeper.getInstance().getTrialEndedAt());
      setTrialForUserKeeper(expTime);
      return true;
    }
    return false;
  }

  private static void setTrialForUserKeeper(final LocalDateTime expTime) {
    System.out.println("success in trial found. time: " + expTime);
    LoginDetailsKeeper.updateLoginDetails(
      LoginDetailsKeeper.getInstance().getEmail(),
      LoginDetailsKeeper.getInstance().getFullName(),
      LoginDetailsKeeper.getInstance().getIsLoggedIn(),
      !expTime.isBefore(LocalDateTime.now()),
      LoginDetailsKeeper.getInstance().isHasActiveSubscription(),
      expTime,
      LoginDetailsKeeper.getInstance().getSubscriptionEnd(),
      LoginDetailsKeeper.getInstance().getSubscriptionType()
    );
  }

  public void sendTestSummaryRequest(final String userKey, final int testsStartedCount) {
    OkHttpClient client = buildHttpClient();
    String payload = String.format("""
                                     {
                                       "userKey": "%s",
                                       "testAmount": "%d"
                                     }""", userKey, testsStartedCount);
    RequestBody requestBody = RequestBody.create(MediaType.parse("application/json"), payload);
    Request request = new Request.Builder()
      .url(SEND_TEST_SUMMARY_ENDPOINT)
      .post(requestBody)
      .header(API_KEY_HEADER_NAME, API_KEY_VALUE)
      .build();
    try (Response response = client.newCall(request).execute()) {
      System.out.println("statistics response code: " + response.code());
    }
    catch (IOException e) {
      System.err.println("failed to send statistics request: " + e);
    }
  }

  private static void sendStatisticLoginRequest(final String userKey) {
    OkHttpClient client = buildHttpClient();
    String payload = String.format("""
                                     {
                                       "userKey": "%s"
                                     }""", userKey);
    RequestBody requestBody = RequestBody.create(
      MediaType.parse("application/json"), payload);
    Request request = new Request.Builder()
      .url(LOGIN_HISTORY_ENDPOINT)
      .post(requestBody)
      .header(API_KEY_HEADER_NAME, API_KEY_VALUE)
      .build();
    try (Response response = client.newCall(request).execute()) {
      System.out.println("statistics login response code: " + response.code());
    }
    catch (IOException e) {
      System.err.println("failed to send statistics login request: " + e);
    }
  }

  public boolean sendDeleteLocatorRequest(final Set<String> locatorsToDeletePath) {
    boolean result = true;
    for (String locatorToDelete : locatorsToDeletePath) {
      String url = BASE_SERVER_URL + LOCATOR_API_URL + "?filePath=" + locatorToDelete;
      result = executeDeleteRequest(url);
    }
    return result;
  }


  private static @NotNull OkHttpClient buildHttpClient() {
    return new OkHttpClient.Builder()
      .connectTimeout(2, TimeUnit.SECONDS)
      .writeTimeout(2, TimeUnit.SECONDS)
      .readTimeout(2, TimeUnit.SECONDS)
      .build();
  }

  private static boolean executeDeleteRequest(final String url) {
    AuthenticationInfo authenticationInfo = AuthenticationInfo.getInstance();
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(url)
      .delete()
      .addHeader("Authorization", BEARER + authenticationInfo.getAccessToken())
      .build();
    try (Response response = client.newCall(request).execute()) {
      if (response.code() != 200) {
        logoutUser();
        return false;
      }
    }
    catch (IOException e) {
      logoutUser();
      return false;
    }
    return true;
  }

  private static void logoutUser() {
    AuthenticationInfo.getInstance().setEmail(null);
    AuthenticationInfo.getInstance().setPassword(null);
    AuthenticationInfo.getInstance().setAccessToken(null);
    AuthenticationInfo.getInstance().setRefreshToken(null);

  }
}
