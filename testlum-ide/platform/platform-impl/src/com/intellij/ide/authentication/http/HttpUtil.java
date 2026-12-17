// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.http;

import okhttp3.MediaType;

public final class HttpUtil {

  public static final MediaType APPLICATION_JSON_MEDIA_TYPE = MediaType.parse("application/json");
  public static final String API_KEY_HEADER_NAME = "x-api-key";
  public static final String UPDATE_TRIAL_EMAIL_URL = "/subscription/trial";
  public static final String REMOVE_TRIAL_BY_CLIENT_UUID_URL = "/ideTesting/trial";
  public static final String UPDATE_TRIAL_BY_CLIENT_UUID_URL = "/ideTesting/trial";
  public static final String PRICING_PAGE_WITH_AUTHENTICATION_FLOW_URL = "/pricing?flow=authenticated";
  public static final String ACTIVATE_TRIAL_URL = "/subscription/trial";
  public static final String INVOICES_URL = "/account/invoices";
  public static final String PROMO_CODE_CHECK_URL = "/subscription/promoCode";
  public static final String LOGIN_FRONTEND_URL = "/sign-in";
  public static final String CHECK_SUBSCRIPTION_STATUS_URL = "/statistics/subscription/ide/status";
  public static final String EXCHANGE_AUTHENTICATION_CODE_URL = "/token/ide/code/exchange";
  public static final String REFRESH_TOKEN_URL = "/token/ide/refresh";
  public static final String SSE_SUBSCRIBE_URL = "/ideSseSession/subscribe";
  public static final String SSE_UNSUBSCRIBE_URL = "/ideSseSession/unsubscribe";
  public static final String IDE_ACCESS_TOKEN_HEADER = "IdeAccessToken";
  public static final String BEARER = "Bearer ";
  public static final String TESTING_ENDPOINT_AUTH_HEADER = "IdeTestingKey";
  public static final String TESTING_ENDPOINT_AUTH_KEY = "54f27746a7f18e4e59a65d15d4206c44d3757071c26708c2b78680838fbcf974f5881d1ad90dfa4a25fc32e";
}
