// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.token;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellij.ide.authentication.util.IdeJwtParserUtil;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.PathManager;
import com.intellij.openapi.components.Service;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.encryption.EncryptionUtils;

import javax.crypto.SecretKey;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

@Service(Service.Level.APP)
public final class TokenServiceImpl implements TokenService {

  private static final String TOKENS_FILE = "testlum-tokens.enc";
  private static final String KEY_FILE = "testlum-tokens.key";
  private final Path tokensPath;
  private final Path keyPath;
  private final ObjectMapper mapper = new ObjectMapper();

  public TokenServiceImpl() {
    Path configDir = PathManager.getConfigDir();
    this.tokensPath = configDir.resolve(TOKENS_FILE);
    this.keyPath = configDir.resolve(KEY_FILE);
  }


  public static TokenService getInstance() {
    return ApplicationManager.getApplication().getService(TokenServiceImpl.class);
  }

  @Override
  public void saveAccessToken(final String token) {
    TokensData tokens = readTokens();
    tokens.setAccessToken(token);
    writeTokens(tokens);
  }

  @Override
  public String getAccessToken() {
    return readTokens().getAccessToken();
  }

  @Override
  public void removeAccessToken() {
    TokensData tokens = readTokens();
    tokens.setAccessToken(null);
    writeTokens(tokens);
  }

  @Override
  public void saveRefreshToken(final String token) {
    TokensData tokens = readTokens();
    tokens.setRefreshToken(token);
    writeTokens(tokens);
  }

  @Override
  public String getRefreshToken() {
    return readTokens().getRefreshToken();
  }

  @Override
  public void removeRefreshToken() {
    TokensData tokens = readTokens();
    tokens.setRefreshToken(null);
    writeTokens(tokens);
  }

  @Override
  public boolean isAccessTokenExpired() {
    String accessToken = getAccessToken();
    if (accessToken == null) {
      return true;
    }
    return IdeJwtParserUtil.parseJwtToken(accessToken)
      .map(token -> {
        if (token.getTokenExpirationTime() == null) {
          return true;
        }
        Instant expirationTime = token.getTokenExpirationTime().toInstant();
        return Instant.now().plusSeconds(60).isAfter(expirationTime);
      }).orElse(true);
  }

  private synchronized TokensData readTokens() {
    if (!Files.exists(tokensPath)) {
      return new TokensData();
    }
    try {
      byte[] encryptedTokensData = Files.readAllBytes(tokensPath);
      String jsonTokens = EncryptionUtils.decryptTokens(encryptedTokensData, getOrCreateKey());
      System.out.println("Tokens have been successfully read and decrypted");
      return mapper.readValue(jsonTokens, TokensData.class);
    } catch (Exception e) {
      System.err.println("Failed to read tokens: " + e.getMessage());
      return new TokensData();
    }
  }

  private synchronized void writeTokens(final TokensData tokens) {
    try {
      Files.createDirectories(tokensPath.getParent());
      String jsonTokens = mapper.writeValueAsString(tokens);
      byte[] encryptedTokens = EncryptionUtils.encryptTokens(jsonTokens, getOrCreateKey());
      Files.write(tokensPath, encryptedTokens);
      System.out.println("Tokens have been successfully encrypted and written");
    } catch (Exception e) {
      System.err.println("Failed to write tokens: " + e.getMessage());
    }
  }

  private SecretKey getOrCreateKey() throws Exception {
    if (Files.exists(keyPath)) {
      return EncryptionUtils.loadKeyFromBytes(Files.readAllBytes(keyPath));
    }
    Files.createDirectories(keyPath.getParent());
    SecretKey secretKey = EncryptionUtils.generateAesKey();
    Files.write(keyPath, secretKey.getEncoded());
    return secretKey;
  }

  private static class TokensData {
    public String accessToken;
    public String refreshToken;

    private String getAccessToken() {
      return accessToken;
    }

    private void setAccessToken(String accessToken) {
      this.accessToken = accessToken;
    }

    private String getRefreshToken() {
      return refreshToken;
    }

    private void setRefreshToken(String refreshToken) {
      this.refreshToken = refreshToken;
    }
  }
}
