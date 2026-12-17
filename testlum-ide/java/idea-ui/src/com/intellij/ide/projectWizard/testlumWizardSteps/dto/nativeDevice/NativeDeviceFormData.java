// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.nativeDevice;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.DeviceFormData;

public class NativeDeviceFormData extends DeviceFormData {

  private boolean appPackageSelected;
  private String appPackage;
  private String appActivity;
  private String app;
  private boolean googlePlaySelected;
  private String googlePlayEmail;
  private String googlePlayPassword;

  public boolean isAppPackageSelected() {
    return appPackageSelected;
  }

  public void setAppPackageSelected(boolean appPackageSelected) {
    this.appPackageSelected = appPackageSelected;
  }

  public String getApp() {
    return app;
  }

  public void setApp(String app) {
    this.app = app;
  }

  public String getAppPackage() {
    return appPackage;
  }

  public void setAppPackage(String appPackage) {
    this.appPackage = appPackage;
  }

  public String getAppActivity() {
    return appActivity;
  }

  public void setAppActivity(String appActivity) {
    this.appActivity = appActivity;
  }

  public boolean isGooglePlaySelected() {
    return googlePlaySelected;
  }

  public void setGooglePlaySelected(boolean googlePlaySelected) {
    this.googlePlaySelected = googlePlaySelected;
  }

  public String getGooglePlayEmail() {
    return googlePlayEmail;
  }

  public void setGooglePlayEmail(String googlePlayEmail) {
    this.googlePlayEmail = googlePlayEmail;
  }

  public String getGooglePlayPassword() {
    return googlePlayPassword;
  }

  public void setGooglePlayPassword(String googlePlayPassword) {
    this.googlePlayPassword = googlePlayPassword;
  }
}
