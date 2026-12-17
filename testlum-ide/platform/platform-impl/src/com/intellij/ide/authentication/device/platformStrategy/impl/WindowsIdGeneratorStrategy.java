// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.device.platformStrategy.impl;

import com.intellij.ide.authentication.device.platformStrategy.PlatformIdGenerationStrategy;

import java.util.Optional;

public final class WindowsIdGeneratorStrategy extends PlatformIdGenerationStrategy {

  private static final String WINDOWS_DEVICE_IDENTIFIER_COMMAND = "wmic csproduct get uuid";

  @Override
  public Optional<String> generateMachineId() {
    try {
    return runCommand(WINDOWS_DEVICE_IDENTIFIER_COMMAND);
    } catch (Exception e) {
      System.err.println("Cannot fetch device identifier");
      return Optional.empty();
    }
  }

}
