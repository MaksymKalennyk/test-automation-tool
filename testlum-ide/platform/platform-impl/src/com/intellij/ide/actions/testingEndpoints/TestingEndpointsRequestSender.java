// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.testingEndpoints;

import com.intellij.ide.authentication.http.RequestSender;
import com.intellij.ide.authentication.trial.service.TrialServiceDelegate;
import com.intellij.ide.authentication.userIdentifier.ClientUUIDManager;
import com.intellij.ide.authentication.util.BuildOptionsDelegate;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.ui.Messages;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.intellij.ide.authentication.http.HttpUtil.*;

public final class TestingEndpointsRequestSender {

  private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

  public static boolean sendRemoveTrialByClientUuid() {
    String clientUuid = ClientUUIDManager.getClientUuid();
    OkHttpClient client = RequestSender.buildOkHttpClient();
    System.out.println("sending remove trial for client (test endpoint): " + clientUuid);

    BuildOptionsDelegate buildOptionsProvider = RequestSender.getBuildOptionsProvider();
    String apiKeyValue = buildOptionsProvider.getTestlumWebsiteApiKeyHeaderValue();

    String removeTrialUrl = buildOptionsProvider.getTestlumWebsiteBackendBaseUrl()
      .concat(REMOVE_TRIAL_BY_CLIENT_UUID_URL).concat("/").concat(clientUuid);
    Request request = new Request.Builder()
      .url(removeTrialUrl)
      .delete()
      .addHeader(API_KEY_HEADER_NAME, apiKeyValue)
      .addHeader(TESTING_ENDPOINT_AUTH_HEADER, TESTING_ENDPOINT_AUTH_KEY)
      .build();

    try (Response response = client.newCall(request).execute()) {
      System.out.println("remove trial request has been send");
      ResponseBody responseBody = response.body();
      if (response.isSuccessful()) {
        System.out.println("remove trial response is successful");
        return true;
      } else {
        System.out.println("remove trial request failed");
        showErrorMessageOnFailure(responseBody.string());
        return false;
      }
    } catch (IOException e) {
      System.err.println("error in sending update trial email request");
      e.printStackTrace();
      return false;
    }
  }

  public static void sendUpdateTrialByClientUuid(final LocalDateTime expirationTime) {
    String clientUuid = ClientUUIDManager.getClientUuid();
    OkHttpClient client = RequestSender.buildOkHttpClient();
    System.out.println("sending updating trial for client (test endpoint): " + clientUuid);

    BuildOptionsDelegate buildOptionsProvider = RequestSender.getBuildOptionsProvider();
    String apiKeyValue = buildOptionsProvider.getTestlumWebsiteApiKeyHeaderValue();

    String body = """
        {
          "expiredAt": "%s"
        }
      """.formatted(expirationTime.format(DATE_TIME_FORMATTER));

    RequestBody requestBody = RequestBody.create(APPLICATION_JSON_MEDIA_TYPE, body);

    String removeTrialUrl = buildOptionsProvider.getTestlumWebsiteBackendBaseUrl()
      .concat(UPDATE_TRIAL_BY_CLIENT_UUID_URL).concat("/").concat(clientUuid);
    Request request = new Request.Builder()
      .url(removeTrialUrl)
      .put(requestBody)
      .addHeader(API_KEY_HEADER_NAME, apiKeyValue)
      .addHeader(TESTING_ENDPOINT_AUTH_HEADER, TESTING_ENDPOINT_AUTH_KEY)
      .build();

    try (Response response = client.newCall(request).execute()) {
      System.out.println("update trial request has been send");
      ResponseBody responseBody = response.body();
      if (response.isSuccessful()) {
        System.out.println("update trial response is successful");
        TrialServiceDelegate trialServiceDelegate = ApplicationManager.getApplication().getService(TrialServiceDelegate.class);
        trialServiceDelegate.sendFindTrialOrCreateRequest();
      } else {
        System.out.println("update trial request failed");
        showErrorMessageOnFailure(responseBody.string());
      }
    } catch (IOException e) {
      System.err.println("error in sending update trial email request");
      e.printStackTrace();
    }
  }

  private static void showErrorMessageOnFailure(final String errorMessage) {
    ApplicationManager.getApplication().invokeLater(() -> {
      Messages.showErrorDialog("Error: " + errorMessage, "Error Message");
    });
  }

}
