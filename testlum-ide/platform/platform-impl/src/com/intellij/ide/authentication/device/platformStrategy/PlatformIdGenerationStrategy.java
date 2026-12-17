// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.device.platformStrategy;

import com.intellij.ide.authentication.device.platformStrategy.impl.MacOsIdGeneratorStrategy;
import com.intellij.ide.authentication.device.platformStrategy.impl.WindowsIdGeneratorStrategy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.Optional;

public abstract class PlatformIdGenerationStrategy {

  private static final Map<MachinePlatform, Class<? extends PlatformIdGenerationStrategy>> STRATEGY_MAP = Map.of(
    MachinePlatform.MAC_OS, MacOsIdGeneratorStrategy.class,
    MachinePlatform.WINDOWS, WindowsIdGeneratorStrategy.class
  );

  public abstract Optional<String> generateMachineId();

  protected Optional<String> runCommand(final String command) {
    try {
      Process commandProcess = Runtime.getRuntime().exec(command);
      StringBuilder outputBuilder = new StringBuilder();
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(commandProcess.getInputStream()))) {
        String output;
        while ((output = reader.readLine()) != null) {
          outputBuilder.append(output);
        }
        return Optional.of(outputBuilder.toString());
      } catch (IOException e) {
        e.printStackTrace();
      }
    } catch (IOException e) {
      System.err.println("Cannot execute command");
      e.printStackTrace();
    }
    System.err.println("Cannot execute command");
    return Optional.empty();
  }

  public static Class<? extends PlatformIdGenerationStrategy> getIdGenerationStrategy(final MachinePlatform platform) {
    return STRATEGY_MAP.get(platform);
  }
}
