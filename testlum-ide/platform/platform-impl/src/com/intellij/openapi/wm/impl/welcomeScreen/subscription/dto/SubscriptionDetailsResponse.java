// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SubscriptionDetailsResponse {

  @JsonProperty("body")
  private Body body;

  public Body getBody() {
    return body;
  }

  public void setBody(final Body body) {
    this.body = body;
  }

  @JsonIgnoreProperties(ignoreUnknown = true)
  public static class Body {
    @JsonProperty("subscriptionName")
    private String subscriptionName;

    @JsonProperty("status")
    private String status;

    @JsonProperty("expiredAt")
    private String expiredAt;

    @JsonProperty("memberStatus")
    private String memberStatus;

    public String getSubscriptionName() {
      return subscriptionName;
    }

    public void setSubscriptionName(final String subscriptionName) {
      this.subscriptionName = subscriptionName;
    }

    public String getStatus() {
      return status;
    }

    public void setStatus(final String status) {
      this.status = status;
    }

    public String getExpiredAt() {
      return expiredAt;
    }

    public void setExpiredAt(final String expiredAt) {
      this.expiredAt = expiredAt;
    }

    public String getMemberStatus() {
      return memberStatus;
    }

    public void setMemberStatus(String memberStatus) {
      this.memberStatus = memberStatus;
    }
  }

}
