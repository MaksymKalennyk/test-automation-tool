// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PromoCodeResponse {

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

    @JsonProperty("promoCode")
    private String promoCode;

    public String getPromoCode() {
      return promoCode;
    }

    public void setPromoCode(final String promoCode) {
      this.promoCode = promoCode;
    }
  }

}
