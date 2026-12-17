// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.subscription;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.net.MediaType;
import com.intellij.ide.authentication.device.DeviceIdentifierStore;
import com.intellij.ide.authentication.subscription.dialog.creator.authenticatedUser.AuthenticatedUserSubscriptionPanelCreatorUtil;
import com.intellij.ide.authentication.trial.dialog.expiration.TrialCustomDialog;
import com.intellij.ide.authentication.trial.dialog.expiration.TrialDialogCreator;
import com.intellij.ide.authentication.trial.service.TrialServiceDelegate;
import com.intellij.ide.authentication.userIdentifier.ClientUUIDManager;
import com.intellij.ide.authentication.util.ActionsUtil;
import com.intellij.ide.recorder.http.RequestSender;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.wm.impl.welcomeScreen.config.BuildConfigProperties;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.PromoCodeResponse;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionType;
import okhttp3.*;

import javax.swing.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;

import static com.intellij.ide.authentication.http.HttpUtil.*;

@Service
public final class TrialSubscriptionService implements TrialServiceDelegate {

  private static final String TRIAL_END_WITHOUT_PROMO_NOTIFICATION =
    "Your trial has ended. Subscribe now to continue enjoying our services.";

  private static final String NO_ACTIVE_SUBSCRIPTION_NOTIFICATION =
    "You don't have active subscription. Activate or renew one to continue using Testlum.";

  private static final Map<Long, SubscriptionType> notifications = Map.of(
    0L, SubscriptionType.TRIAL_ONE_DAY_LEFT,
    1L, SubscriptionType.TRIAL_ONE_DAY_LEFT,
    3L, SubscriptionType.TRIAL_THREE_DAYS_LEFT,
    7L, SubscriptionType.TRIAL_ONE_WEEK_LEFT
  );
  private static final String ACTIVATE_SUBSCRIPTION_BUTTON = "Activate subscription";
  private static final String MANAGE_SUBSCRIPTION_BUTTON = "Manage subscription";
  private static final String TRIAL_START_TITLE = "Trial start";
  private static final String NO_SUBSCRIPTION_TITLE = "No subscription";

  private final RequestSender requestSender = new RequestSender();

  @Override
  public boolean activateTrial() {
    Request request = formatActivateTrialRequest();
    OkHttpClient client = new OkHttpClient();
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    try (Response response = client.newCall(request).execute()) {
      if (response.code() == 200 && request.body() != null) {
        String bodyStr = response.body().string();
        System.out.println("Received trial from request: " + bodyStr);
        Optional<LocalDateTime> expDateOpt = getExpirationTimeFromResponse(bodyStr);
        if (expDateOpt.isPresent()) {
          changeTrialStatusInternally(loginDetailsKeeper, true, expDateOpt.get());
          com.intellij.ide.authentication.http.RequestSender.sendIdeEventRequest("TRIAL_ACTIVATION");
          return true;
        }
      }
      LocalDateTime trialEndedDate = loginDetailsKeeper.getTrialEndedAt();
      changeTrialStatusInternally(loginDetailsKeeper, false, trialEndedDate);
      return false;
    } catch (IOException e) {
      e.printStackTrace();
      changeTrialStatusInternally(loginDetailsKeeper, false, loginDetailsKeeper.getTrialEndedAt());
      return false;
    }
  }

  @Override
  public void checkTrialSubscriptionDetails() {
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    if (!loginDetailsKeeper.isHasActiveSubscription()) {
      if (AuthenticatedUserSubscriptionPanelCreatorUtil.checkWhetherShowRenewFlow()) {
        notifyUserOnNoActiveSubscription();
      } else if (loginDetailsKeeper.getTrialEndedAt() != null) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime trialEndedAt = loginDetailsKeeper.getTrialEndedAt();
        if (now.isAfter(trialEndedAt)) {
          changeTrialStatusInternally(loginDetailsKeeper, false, trialEndedAt);
          notifyUserOnTrialSubscriptionEnding(TRIAL_END_WITHOUT_PROMO_NOTIFICATION, true);
        } else {
          long daysBetween = ChronoUnit.DAYS.between(now.toLocalDate(), trialEndedAt.toLocalDate());
          if (notifications.containsKey(daysBetween)) {
            notifyUserOnTrialSubscriptionEnding(notifications.get(daysBetween).getMessage(), true);
          }
        }
      } else {
        System.err.println("Inner trial ended at date is null. Trying to active trial");
        sendFindTrialOrCreateRequest();
      }
    }
  }

  @Override
  public void sendFindTrialOrCreateRequest() {
    requestSender.sendFindTrialOrCreateRequest();
  }

  private static Optional<LocalDateTime> getExpirationTimeFromResponse(final String jsonBody) throws JsonProcessingException {
    JsonNode tree = new ObjectMapper().readTree(jsonBody);
    if (tree == null) {
      return Optional.empty();
    }
    JsonNode body = tree.get("body");
    if (body == null) {
      return Optional.empty();
    }
    JsonNode expirationTimeNode = body.get("expiredAt");
    if (expirationTimeNode == null) {
      return Optional.empty();
    }
    return Optional.of(LocalDateTime.parse(expirationTimeNode.textValue()));
  }

  private static Request formatActivateTrialRequest() {
    String payload = """
      {
        "clientUuid": "%s",
        "deviceIdentifier": "%s"
      }
      """.formatted(ClientUUIDManager.getClientUuid(), DeviceIdentifierStore.getInstance().getDeviceId().orElse(null));
    RequestBody requestBody = RequestBody.create(okhttp3.MediaType.get(MediaType.JSON_UTF_8.toString()), payload);
    return new Request.Builder()
      .url(BuildConfigProperties.INSTANCE.getTestlumWebsiteBackendBaseUrl().concat(ACTIVATE_TRIAL_URL))
      .post(requestBody)
      .header(API_KEY_HEADER_NAME, BuildConfigProperties.INSTANCE.getTestlumWebsiteApiKeyHeaderValue())
      .build();
  }

  @Override
  public Optional<PromoCodeResponse> sendCreatePromoCodeRequest(final LoginDetailsKeeper loginDetailsKeeper) {
    return requestSender.sendCreatePromoCodeRequest(loginDetailsKeeper.getEmail());
  }

  private static void changeTrialStatusInternally(final LoginDetailsKeeper loginDetailsKeeper,
                                                  final boolean isTrialActive,
                                                  final LocalDateTime expDate) {
    LoginDetailsKeeper.updateLoginDetails(
      loginDetailsKeeper.getEmail(),
      loginDetailsKeeper.getFullName(),
      loginDetailsKeeper.getIsLoggedIn(),
      isTrialActive,
      loginDetailsKeeper.isHasActiveSubscription(),
      expDate,
      loginDetailsKeeper.getSubscriptionEnd(),
      loginDetailsKeeper.getSubscriptionType()
    );
  }

  private void notifyUserOnTrialSubscriptionEnding(final String message, final boolean showSpecialOffer) {
    ApplicationManager.getApplication().executeOnPooledThread(() -> {
      boolean isOfferAvailable = showSpecialOffer && com.intellij.ide.authentication.http.RequestSender.checkPromoCodeAvailable();
      ApplicationManager.getApplication().invokeLater(() -> {
        TrialCustomDialog dialog = new TrialCustomDialog(
          ACTIVATE_SUBSCRIPTION_BUTTON,
          MANAGE_SUBSCRIPTION_BUTTON,
          TRIAL_START_TITLE,
          TrialDialogCreator.createTrialDialog(message, isOfferAvailable),
          ActionsUtil.getActivateSubscriptionFlowAction(),
          ActionsUtil.getShowManageSubscriptionDialogAction()
        );
        dialog.setModal(false);
        dialog.show();
      }, ModalityState.NON_MODAL);
    });
  }

  private void notifyUserOnNoActiveSubscription() {
    ApplicationManager.getApplication().invokeLater(() -> {
      TrialCustomDialog dialog = new TrialCustomDialog(
        MANAGE_SUBSCRIPTION_BUTTON,
        null,
        NO_SUBSCRIPTION_TITLE,
        TrialDialogCreator.createTrialDialog(NO_ACTIVE_SUBSCRIPTION_NOTIFICATION, false),
        ActionsUtil.getRedirectToManageSubscriptionPageAction(),
        null
      );
      dialog.setModal(false);
      dialog.show();
    }, ModalityState.NON_MODAL);
  }
}
