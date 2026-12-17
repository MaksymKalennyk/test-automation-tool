// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.device;

import com.intellij.openapi.application.ApplicationInfo;
import com.intellij.openapi.util.BuildNumber;
import com.intellij.openapi.util.SystemInfo;

public final class DeviceInfoUtil {

  public static String getPlatformName() {
    return SystemInfo.getOsName();
  }

  public static String getIdeVersion() {
    ApplicationInfo appInfo = ApplicationInfo.getInstance();
    BuildNumber build = appInfo.getBuild();
    return build.asString();
  }

}
