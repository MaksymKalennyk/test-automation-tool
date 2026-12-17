// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.service;

import com.intellij.ide.authentication.subscription.dto.LoginServerCallbackDto;

public interface AuthResultAction {

  void onCodeReceived(LoginServerCallbackDto response);

  void onError(String message);

}
