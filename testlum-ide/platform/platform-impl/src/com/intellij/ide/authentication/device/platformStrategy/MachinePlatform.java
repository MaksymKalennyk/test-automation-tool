// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.device.platformStrategy;

import com.intellij.util.containers.ContainerUtil;

public enum MachinePlatform {

  MAC_OS("macOS"),
  WINDOWS("Windows");

  private final String platformName;

  MachinePlatform(final String platformName) {
    this.platformName = platformName;
  }

  public String getPlatformName() {
    return platformName;
  }

  public static MachinePlatform getPlatform(final String platformName) {
    return ContainerUtil.find(values(), platform -> platform.platformName.equalsIgnoreCase(platformName));
  }

}
