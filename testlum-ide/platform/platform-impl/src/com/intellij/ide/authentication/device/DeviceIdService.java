// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.device;

import java.util.Optional;

public interface DeviceIdService {

  Optional<String> generateDeviceId();

}
