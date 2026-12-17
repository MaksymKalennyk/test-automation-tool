// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.authentication.subscription.dto;

import java.time.LocalDateTime;
import java.util.Date;

public final class JwtClaimsDto {

  private String userPublicId;
  private String email;
  private String username;
  private boolean subscriptionStatus;
  private Date tokenExpirationTime;

  public JwtClaimsDto(String userPublicId, String email, String username, boolean subscriptionStatus, Date tokenExpirationTime) {
    this.userPublicId = userPublicId;
    this.email = email;
    this.username = username;
    this.subscriptionStatus = subscriptionStatus;
    this.tokenExpirationTime = tokenExpirationTime;
  }

  public String getUserPublicId() {
    return userPublicId;
  }

  public void setUserPublicId(String userPublicId) {
    this.userPublicId = userPublicId;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public boolean isSubscriptionStatus() {
    return subscriptionStatus;
  }

  public void setSubscriptionStatus(boolean subscriptionStatus) {
    this.subscriptionStatus = subscriptionStatus;
  }

  public Date getTokenExpirationTime() {
    return tokenExpirationTime;
  }

  public void setTokenExpirationTime(Date tokenExpirationTime) {
    this.tokenExpirationTime = tokenExpirationTime;
  }
}
