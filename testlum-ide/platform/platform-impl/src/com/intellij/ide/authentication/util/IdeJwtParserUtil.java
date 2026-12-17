// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.util;

import com.intellij.ide.authentication.subscription.dto.JwtClaimsDto;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.jetbrains.annotations.NotNull;

import java.security.Key;
import java.util.Date;
import java.util.Optional;

public final class IdeJwtParserUtil {

  private static final String USER_EMAIL_CLAIM = "user_email";
  private static final String USER_FULL_NAME_CLAIM = "full_name";
  private static final String SUBSCRIPTION_STATUS = "subscription_status";
  private static final String BASE64_SECRET =
    "NDQxOGNlYjNlZTgwNDk5ODAyN2E2N2U1NThmMTR"
    + "lYTk0YmZlMTJiZDIzNjdhZDE1OWQyMDIwNGI1NDRhZjNlMGEwY2IxNDA"
    + "xMmYxMTRmODI2NmRlM2I5MWE2YTYxMTViZWQwYmI5YjQyZWIyZGMxNzhhNGYyOGE4NzFhYzNiN2Q=";

  public static Key getJwtKey() {
    byte[] keyBytes = Decoders.BASE64.decode(BASE64_SECRET);
    return Keys.hmacShaKeyFor(keyBytes);
  }

  public static Optional<JwtClaimsDto> parseJwtToken(final String jwt) {
    try {
      System.out.println("JWT token: " + jwt);
      Claims claims = Jwts.parserBuilder()
        .setSigningKey(getJwtKey())
        .build()
        .parseClaimsJws(jwt)
        .getBody();
      return Optional.of(parseJwtClaims(claims));
    } catch (Exception e) {
      System.out.println("exception of parsing jwt: " + e);
    }
    return Optional.empty();
  }

  private static JwtClaimsDto parseJwtClaims(final Claims claims) {
    String userId = claims.getSubject();
    Date expiration = claims.getExpiration();
    String email = (String)claims.get(USER_EMAIL_CLAIM);
    String username = (String)claims.get(USER_FULL_NAME_CLAIM);
    Boolean subscriptionStatus = (Boolean)claims.get(SUBSCRIPTION_STATUS);
    System.out.println("Token parsed");
    return new JwtClaimsDto(userId, email, username, subscriptionStatus, expiration);
  }
}
