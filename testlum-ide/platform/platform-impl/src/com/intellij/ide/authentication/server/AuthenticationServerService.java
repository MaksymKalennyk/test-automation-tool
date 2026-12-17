// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.server;

import com.intellij.ide.authentication.subscription.service.AuthResultAction;

public interface AuthenticationServerService {

  int startAuthenticationServer(AuthResultAction authResultAction, String redirectUrl);

  void stopServer();

}
