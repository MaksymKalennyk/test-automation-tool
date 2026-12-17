// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.token;

public interface TokenService {

  void saveAccessToken(String token);

  String getAccessToken();

  void removeAccessToken();

  void saveRefreshToken(String token);

  String getRefreshToken();

  void removeRefreshToken();

  boolean isAccessTokenExpired();
}
