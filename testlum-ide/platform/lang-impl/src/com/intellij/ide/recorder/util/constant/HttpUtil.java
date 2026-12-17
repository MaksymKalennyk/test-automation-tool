// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.util.constant;

import com.intellij.ide.util.build.BuildOptions;

public class HttpUtil {

    public static final String BASE_SERVER_URL = "http://localhost:8073/api/v1";
    public static final String TESTLUM_WEBSITE_API_BASE_URL = BuildOptions.getInstance().getTestlumWebsiteBackendBaseUrl();
    public static final String LOGIN_URL = "/login";
    public static final String SCENARIO_API_URL = "/scenario/scenario";
    public static final String LOCATOR_API_URL = "/locator/locators";
    public static final String SEND_TEST_SUMMARY_ENDPOINT = TESTLUM_WEBSITE_API_BASE_URL.concat("/statistics/test");
    public static final String API_KEY_HEADER_NAME = "x-api-key";
    public static final String API_KEY_VALUE = BuildOptions.getInstance().getTestlumWebsiteApiKeyHeaderValue();
    public static final String LOGIN_ENDPOINT = TESTLUM_WEBSITE_API_BASE_URL.concat("/auth/login");
    public static final String CHECK_SUBSCRIPTION_ENDPOINT = TESTLUM_WEBSITE_API_BASE_URL.concat("/statistics/subscription/ide/status");
    public static final String CREATE_PROMO_CODE_ENDPOINT = TESTLUM_WEBSITE_API_BASE_URL.concat("/subscription/ide/promoCode");
    public static final String GET_PROMO_CODE_AFTER_TRIAL_ENDPOINT = TESTLUM_WEBSITE_API_BASE_URL.concat("/subscription/ide/promoCode/trial");
    public static final String LOGIN_HISTORY_ENDPOINT = TESTLUM_WEBSITE_API_BASE_URL.concat("/statistics/testlum/loginHistory");
    public static final String IDE_EVENT_ENDPOINT = TESTLUM_WEBSITE_API_BASE_URL.concat("/statistics/ide/event");

}
