// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.device;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

@Service
@State(
  name = "DeviceIdentifierStore",
  storages = @Storage("deviceIdentifierStore.xml")
)
public final class DeviceIdentifierStore implements PersistentStateComponent<DeviceIdentifierStore.State> {

  public static class State {
    public String deviceId = null;
  }

  private State storeState = new State();

  public static DeviceIdentifierStore getInstance() {
    return ApplicationManager.getApplication().getService(DeviceIdentifierStore.class);
  }

  @Override
  public @Nullable State getState() {
    return storeState;
  }

  @Override
  public void loadState(@NotNull DeviceIdentifierStore.State state) {
    this.storeState = state;
  }

  public synchronized Optional<String> getDeviceId() {
    if (storeState.deviceId == null || storeState.deviceId.isEmpty()) {
      storeState.deviceId = DeviceIdServiceImpl.getInstance().generateDeviceId().orElse(null);
    }
    System.out.println("device id: " + storeState.deviceId);
    return Optional.ofNullable(storeState.deviceId);
  }

}
