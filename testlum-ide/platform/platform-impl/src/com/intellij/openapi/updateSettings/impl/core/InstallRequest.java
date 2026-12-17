// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.updateSettings.impl.core;

import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

public record InstallRequest(
  @NotNull Path artifact,
  @NotNull Path helperScriptOrBinary,
  @NotNull String appDir,
  @NotNull String promptText
) { }
