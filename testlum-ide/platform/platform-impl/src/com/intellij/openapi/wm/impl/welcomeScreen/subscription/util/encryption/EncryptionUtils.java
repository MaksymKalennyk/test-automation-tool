// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.encryption;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class EncryptionUtils {

  private static final String ALGORITHM = "AES";
  private static final String TRANSFORMATION = "AES";
  private static final int NONCE_LENGTH = 12;
  private static final int GCM_TAG_LENGTH = 128;
  private static final String TRANSFORMATION_GCM = "AES/GCM/NoPadding";
  private static final int AES_KEY_SIZE = 256;

  public static byte[] encrypt(final String data) throws Exception {
    Cipher cipher = Cipher.getInstance(TRANSFORMATION);
    SecretKeySpec key = new SecretKeySpec(EncryptionConstant.INTERNAL_ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
    cipher.init(Cipher.ENCRYPT_MODE, key);
    return cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
  }

  public static String decrypt(final byte[] encryptedData) throws Exception {
    Cipher cipher = Cipher.getInstance(TRANSFORMATION);
    SecretKeySpec key = new SecretKeySpec(EncryptionConstant.INTERNAL_ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
    cipher.init(Cipher.DECRYPT_MODE, key);
    byte[] result = cipher.doFinal(encryptedData);
    return new String(result, StandardCharsets.UTF_8);
  }

  public static String encryptEmail(final String email) {
    String actualEmail = email;
    if (actualEmail == null) {
      actualEmail = "unknown";
    }
    try {
      byte[] nonce = createRandomByteArray();
      SecretKeySpec keySpec = new SecretKeySpec(EncryptionConstant.TESTLUM_WEBSITE_ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
      Cipher cipher = Cipher.getInstance(TRANSFORMATION_GCM);
      GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, nonce);
      cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec);
      byte[] ciphertext = cipher.doFinal(actualEmail.getBytes(StandardCharsets.UTF_8));

      byte[] combined = new byte[nonce.length + ciphertext.length];
      System.arraycopy(nonce, 0, combined, 0, nonce.length);
      System.arraycopy(ciphertext, 0, combined, nonce.length, ciphertext.length);
      return Base64.getUrlEncoder().withoutPadding().encodeToString(combined);
    } catch (Exception e) {
      System.err.println("Error while encrypting email: " + e.getMessage());
    }
    return "";
  }

  public static byte[] encryptTokens(String data, SecretKey key) throws Exception {
    byte[] nonce = createRandomByteArray();
    Cipher cipher = Cipher.getInstance(TRANSFORMATION_GCM);
    cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH, nonce));
    byte[] ciphertext = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));

    byte[] combined = new byte[nonce.length + ciphertext.length];
    System.arraycopy(nonce, 0, combined, 0, nonce.length);
    System.arraycopy(ciphertext, 0, combined, nonce.length, ciphertext.length);
    return combined;
  }

  public static String decryptTokens(byte[] encrypted, SecretKey key) throws Exception {
    byte[] nonce = Arrays.copyOfRange(encrypted, 0, NONCE_LENGTH);
    byte[] ciphertext = Arrays.copyOfRange(encrypted, NONCE_LENGTH, encrypted.length);

    Cipher cipher = Cipher.getInstance(TRANSFORMATION_GCM);
    cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH, nonce));
    byte[] plaintext = cipher.doFinal(ciphertext);
    return new String(plaintext, StandardCharsets.UTF_8);
  }

  public static SecretKey generateAesKey() throws Exception {
    KeyGenerator gen = KeyGenerator.getInstance(ALGORITHM);
    gen.init(AES_KEY_SIZE);
    return gen.generateKey();
  }

  public static SecretKey loadKeyFromBytes(byte[] keyBytes) {
    return new SecretKeySpec(keyBytes, ALGORITHM);
  }

  private static byte[] createRandomByteArray() {
    byte[] bytes = new byte[NONCE_LENGTH];
    new SecureRandom().nextBytes(bytes);
    return bytes;
  }

}
