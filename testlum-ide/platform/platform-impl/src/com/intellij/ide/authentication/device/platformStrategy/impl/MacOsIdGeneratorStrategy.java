// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.device.platformStrategy.impl;

import com.intellij.ide.authentication.device.platformStrategy.PlatformIdGenerationStrategy;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MacOsIdGeneratorStrategy extends PlatformIdGenerationStrategy {

  private static final String MAC_COMMAND_TO_EXTRACT_DEVICE_ID = "ioreg -rd1 -c IOPlatformExpertDevice";
  private static final String REGEX_ON_DEVICE_ID_RESPONSE = "\"IOPlatformUUID\"\\s*=\\s*\"(\\S+)\"";

  @Override
  public Optional<String> generateMachineId() {
    return runCommand(MAC_COMMAND_TO_EXTRACT_DEVICE_ID).flatMap(commandOutput -> {
      String[] outputLines = commandOutput.split("\n");
      for (String line : outputLines) {
        if (line.contains("IOPlatformUUID")) {
          Pattern pattern = Pattern.compile(REGEX_ON_DEVICE_ID_RESPONSE);
          Matcher matcher = pattern.matcher(line);
          if (matcher.find()) {
            return Optional.of(matcher.group(1));
          }
        }
      }
      System.err.println("Cannot collect device ID");
      return Optional.empty();
    });
  }

}
