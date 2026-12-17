// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.notify;

import com.intellij.ide.authentication.device.DeviceIdentifierStore;
import com.intellij.ide.authentication.device.DeviceInfoUtil;
import com.intellij.ide.authentication.userIdentifier.ClientUUIDManager;
import okhttp3.RequestBody;

import static com.intellij.ide.authentication.http.HttpUtil.APPLICATION_JSON_MEDIA_TYPE;

public final class SseSubscriptionUtil {

  public static final String ACCEPT_HEADER = "Accept";
  public static final String STREAM_ACCEPT_HEADER_VALUE = "text/event-stream";
  public static final int SSE_MAX_RECONNECT_ATTEMPTS = 10;
  public static final String IDE_SSE_ACTION_TYPE = "IDE_ACTION";
  public static final String LOGOUT_EVENT = "logout";
  public static final String SUBSCRIPTION_SSE_EVENT_TYPE = "SUBSCRIPTION_UPDATED";
  public static final String REFRESH_EVENT = "refresh";
  public static final String INIT_SSE_TYPE = "INIT";
  public static final String CONNECTED_EVENT = "connected";
  public static final int CONFLICT_RESPONSE_CODE = 409;

  public static RequestBody formatSubscribePayload(boolean forceNewSession) {
    String payload = """
      {
        "forceNewSession": "%b",
        "clientUuid": "%s",
        "deviceIdentifier": "%s",
        "platformName": "%s",
        "ideVersion": "%s"
      }
      """.formatted(forceNewSession, ClientUUIDManager.getClientUuid(),
                    DeviceIdentifierStore.getInstance().getDeviceId().orElse(null),
                    DeviceInfoUtil.getPlatformName(), DeviceInfoUtil.getIdeVersion());

    return RequestBody.create(APPLICATION_JSON_MEDIA_TYPE, payload);
  }

}
