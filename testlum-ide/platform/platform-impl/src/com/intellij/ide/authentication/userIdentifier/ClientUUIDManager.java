// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.userIdentifier;

import java.util.UUID;
import java.util.prefs.Preferences;

public final class ClientUUIDManager {

  private static final String PREF_NODE_PATH = "/com/Testlum/TestlumIDE";
  private static final String KEY_CLIENT_UUID = "persistent_user_uuid";

  public static String getClientUuid() {
    Preferences prefs = Preferences.userRoot().node(PREF_NODE_PATH);
    String uuid = prefs.get(KEY_CLIENT_UUID, null);
    if (uuid == null) {
      uuid = UUID.randomUUID().toString();
      prefs.put(KEY_CLIENT_UUID, uuid);
      try {
        prefs.flush();
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
    return uuid;
  }

}
