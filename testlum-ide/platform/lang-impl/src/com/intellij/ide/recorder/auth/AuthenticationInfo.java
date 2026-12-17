// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.auth;

public class AuthenticationInfo {

    private static volatile AuthenticationInfo instance;
    private String email;
    private String password;
    private String accessToken;
    private String refreshToken;
    private boolean isTasksRunning;

    private AuthenticationInfo() {

    }

    public static AuthenticationInfo getInstance() {
        AuthenticationInfo result = instance;
        if (result != null) {
            return result;
        }
        synchronized(AuthenticationInfo.class) {
            if (instance == null) {
                instance = new AuthenticationInfo();
            }
            return instance;
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

  public boolean isTasksRunning() {
    return isTasksRunning;
  }

  public void setTasksRunning(boolean tasksRunning) {
    isTasksRunning = tasksRunning;
  }
}
