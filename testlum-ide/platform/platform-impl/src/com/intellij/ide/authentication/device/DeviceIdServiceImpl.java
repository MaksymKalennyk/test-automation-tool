// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.device;

import com.intellij.ide.authentication.device.platformStrategy.MachinePlatform;
import com.intellij.ide.authentication.device.platformStrategy.PlatformIdGenerationStrategy;
import com.intellij.ide.authentication.util.EncryptionUtil;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.util.SystemInfo;

import java.util.Optional;

@Service
public final class DeviceIdServiceImpl implements DeviceIdService, Disposable {

  private PlatformIdGenerationStrategy idGenerationStrategy;

  private DeviceIdServiceImpl() {
    try {
      MachinePlatform platform = MachinePlatform.getPlatform(SystemInfo.getOsName());
      if (platform == null) {
        System.err.println("Unknown platform: " + SystemInfo.getOsName());
      } else {
        Class<? extends PlatformIdGenerationStrategy> strategyClass =
          PlatformIdGenerationStrategy.getIdGenerationStrategy(platform);
        idGenerationStrategy = strategyClass.getDeclaredConstructor().newInstance();
      }
    } catch (Exception e) {
      throw new RuntimeException("Cannot get generation strategy", e);
    }
  }

  public static DeviceIdService getInstance() {
    return ApplicationManager.getApplication().getService(DeviceIdServiceImpl.class);
  }

  @Override
  public Optional<String> generateDeviceId() {
    if (idGenerationStrategy == null) {
      return Optional.empty();
    }
    return idGenerationStrategy.generateMachineId().map(EncryptionUtil::hashWithSha256);
  }

  @Override
  public void dispose() {

  }
}
