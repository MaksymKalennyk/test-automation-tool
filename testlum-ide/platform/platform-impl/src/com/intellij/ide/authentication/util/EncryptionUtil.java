// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class EncryptionUtil {

  public static String hashWithSha256(String rawCode) {
    try {
      MessageDigest hashAlgorithm = MessageDigest.getInstance("SHA-256");
      byte[] hash = hashAlgorithm.digest(rawCode.getBytes());
      StringBuilder hashBuilder = new StringBuilder();
      for (byte b : hash) {
        String hex = Integer.toHexString(0xff & b);
        if (hex.length() == 1) {
          hashBuilder.append('0');
        }
        hashBuilder.append(hex);
      }
      return hashBuilder.toString();
    } catch (NoSuchAlgorithmException e) {
      throw new RuntimeException("Cannot get hash algorithm", e);
    }
  }

}
