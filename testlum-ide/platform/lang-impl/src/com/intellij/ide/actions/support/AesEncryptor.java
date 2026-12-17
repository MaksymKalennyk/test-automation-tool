// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.support;

import com.intellij.ide.authentication.util.AesEncryptorDelegate;
import com.intellij.openapi.wm.impl.welcomeScreen.config.BuildConfigProperties;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class AesEncryptor implements AesEncryptorDelegate {

  private static final String ALGORITHM = "AES";
  private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
  private static final String SECRET_KEY = BuildConfigProperties.INSTANCE.getTestlumFrontendSecretKey();
  private static final String INIT_VECTOR = BuildConfigProperties.INSTANCE.getTestlumFrontendInitVector();

  @Override
  public String encryptEmail(final String email) {
    byte[] encrypted = getEncryptedBytes(email);
    return Base64.getEncoder().encodeToString(encrypted);
  }

  @Override
  public String encryptCode(String code) {
    byte[] encrypted = getEncryptedBytes(code);
    return Base64.getUrlEncoder().encodeToString(encrypted);
  }

  private static byte[] getEncryptedBytes(String value) {
    try {
      byte[] decodedKey = Base64.getDecoder().decode(SECRET_KEY);
      byte[] decodedIv = Base64.getDecoder().decode(INIT_VECTOR);

      SecretKeySpec skeySpec = new SecretKeySpec(decodedKey, ALGORITHM);
      IvParameterSpec ivSpec = new IvParameterSpec(decodedIv);

      Cipher cipher = Cipher.getInstance(TRANSFORMATION);
      cipher.init(Cipher.ENCRYPT_MODE, skeySpec, ivSpec);

      return cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
    } catch (Exception e) {
      throw new RuntimeException("Encryption failed", e);
    }
  }
}
