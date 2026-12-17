// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.updateSettings.impl.core;

import org.jetbrains.annotations.NotNull;

public interface UpdateApplier {
  void install(@NotNull InstallRequest request) throws Exception;
}
