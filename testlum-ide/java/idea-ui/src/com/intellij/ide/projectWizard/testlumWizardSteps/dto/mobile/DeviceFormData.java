// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.DEFAULT_ALIAS_VALUE;

public class DeviceFormData extends FormData {

  // common device's fields
  private String alias = DEFAULT_ALIAS_VALUE;
  private boolean deviceEnabled = true;
  private String platformName;

  // appium related fields
  private String appiumDeviceName;
  private String appiumPlatformVersion;
  private String appiumUdid;

  // browser stack fields
  private String browserStackDeviceName;
  private String browserStackPlatformVersion;

  public String getAlias() {
    return alias;
  }

  public void setAlias(String alias) {
    this.alias = alias;
  }

  public boolean isDeviceEnabled() {
    return deviceEnabled;
  }

  public void setDeviceEnabled(boolean deviceEnabled) {
    this.deviceEnabled = deviceEnabled;
  }

  public String getPlatformName() {
    return platformName;
  }

  public void setPlatformName(String platformName) {
    this.platformName = platformName;
  }

  public String getAppiumDeviceName() {
    return appiumDeviceName;
  }

  public void setAppiumDeviceName(String appiumDeviceName) {
    this.appiumDeviceName = appiumDeviceName;
  }

  public String getAppiumPlatformVersion() {
    return appiumPlatformVersion;
  }

  public void setAppiumPlatformVersion(String appiumPlatformVersion) {
    this.appiumPlatformVersion = appiumPlatformVersion;
  }

  public String getAppiumUdid() {
    return appiumUdid;
  }

  public void setAppiumUdid(String appiumUdid) {
    this.appiumUdid = appiumUdid;
  }

  public String getBrowserStackDeviceName() {
    return browserStackDeviceName;
  }

  public void setBrowserStackDeviceName(String browserStackDeviceName) {
    this.browserStackDeviceName = browserStackDeviceName;
  }

  public String getBrowserStackPlatformVersion() {
    return browserStackPlatformVersion;
  }

  public void setBrowserStackPlatformVersion(String browserStackPlatformVersion) {
    this.browserStackPlatformVersion = browserStackPlatformVersion;
  }
}
