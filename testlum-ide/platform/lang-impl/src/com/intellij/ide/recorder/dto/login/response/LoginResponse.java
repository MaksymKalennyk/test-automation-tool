// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.login.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginResponse {

    private JwtTokenResponse body;

    public LoginResponse(JwtTokenResponse body) {
        this.body = body;
    }

    public LoginResponse() {
    }

    public JwtTokenResponse getBody() {
        return body;
    }

    public void setBody(JwtTokenResponse body) {
        this.body = body;
    }
}
