// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.server;

import com.intellij.openapi.util.io.FileUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class AuthenticationServerUtil {

  public static final String TEMPLATE_PATH = "/templates/authenticationResponse.html";
  public static final String LOOPBACK_ADDRESS = "127.0.0.1";
  public static final String LOGIN_CALLBACK = "/login";
  public static final String AUTHENTICATION_FAILED_RESPONSE_TITLE = "Authentication Failed";
  public static final String AUTHENTICATION_FAILED_RESPONSE_SUBTITLE =
    "Something went wrong during the login process.<br>Please close this tab and try again.";
  public static final String AUTHENTICATION_SUCCESS_RESPONSE_TITLE = "You Have Been Signed In Successfully!";
  public static final String AUTHENTICATION_SUCCESS_RESPONSE_SUBTITLE = "You can close this tab and return to Testlum";
  public static final int SERVER_RUN_ATTEMPTS = 5;
  public static final int LOGIN_TIMEOUT_SECONDS = 120;
  public static final String LOCATION_HEADER = "Location";
  public static final int REDIRECT_URL_RESPONSE_CODE = 302;

  public static String formatHtmlResponse(final boolean isSuccess) {
    try {
      if (isSuccess) {
        return getLoginResponseMessage(
          loadResource("/templates/successfulAuthenticationIcon.svg"),
          AUTHENTICATION_SUCCESS_RESPONSE_TITLE,
          AUTHENTICATION_SUCCESS_RESPONSE_SUBTITLE
        );
      } else {
        return getLoginResponseMessage(
          loadResource("/templates/failedAuthenticationIcon.svg"),
          AUTHENTICATION_FAILED_RESPONSE_TITLE,
          AUTHENTICATION_FAILED_RESPONSE_SUBTITLE
        );
      }
    } catch (IOException e) {
      return "<html><body><h1>Error loading template</h1></body></html>";
    }
  }

  private static String getLoginResponseMessage(final String iconSvg, final String title, final String subtitle) {
    try {
      String template = loadResource(TEMPLATE_PATH);
      return template
        .replace("{{ICON}}", iconSvg)
        .replace("{{TITLE}}", title)
        .replace("{{SUBTITLE}}", subtitle);
    } catch (IOException e) {
      return "<html><body><h1>Error loading template</h1></body></html>";
    }
  }

  private static String loadResource(final String path) throws IOException {
    try (InputStream stream = AuthenticationServerUtil.class.getResourceAsStream(path)) {
      if (stream == null) {
        throw new IOException("Resource not found: " + path);
      }
      return new String(FileUtil.loadBytes(stream), StandardCharsets.UTF_8);
    }
  }
}
