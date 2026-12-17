// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.webUi;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.CommonUiFormData;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.DEFAULT_ALIAS_VALUE;

public class WebUIFormData extends CommonUiFormData {

  private String alias = DEFAULT_ALIAS_VALUE;
  private boolean browserEnabled = true;
  private boolean maximizedBrowserWindow = true;
  private boolean headlessMode;
  private String browserWindowSize;
  private BrowserType browserType = BrowserType.LOCAL;
  private WebUIType type = WebUIType.CHROME;

  // local browser fields
  private String driverVersion;

  // browser in docker fields
  private boolean screenRecordingEnabled;
  private String screenRecordingOutputFolder;
  private String browserVersion;
  private boolean enableVNC;
  private String dockerNetwork;

  // remove browser fields
  // browserVersion
  private String remoteBrowserURL;

  // browser in stack fields
  //private String browserVersion;
  private String os;
  private String osVersion;

  public String getAlias() {
    return alias;
  }

  public void setAlias(String alias) {
    this.alias = alias;
  }

  public boolean isBrowserEnabled() {
    return browserEnabled;
  }

  public void setBrowserEnabled(boolean browserEnabled) {
    this.browserEnabled = browserEnabled;
  }

  public boolean isMaximizedBrowserWindow() {
    return maximizedBrowserWindow;
  }

  public void setMaximizedBrowserWindow(boolean maximizedBrowserWindow) {
    this.maximizedBrowserWindow = maximizedBrowserWindow;
  }

  public boolean isHeadlessMode() {
    return headlessMode;
  }

  public void setHeadlessMode(boolean headlessMode) {
    this.headlessMode = headlessMode;
  }

  public String getBrowserWindowSize() {
    return browserWindowSize;
  }

  public void setBrowserWindowSize(String browserWindowSize) {
    this.browserWindowSize = browserWindowSize;
  }

  public BrowserType getBrowserType() {
    return browserType;
  }

  public void setBrowserType(BrowserType browserType) {
    this.browserType = browserType;
  }

  public WebUIType getType() {
    return type;
  }

  public void setType(WebUIType type) {
    this.type = type;
  }

  public String getDriverVersion() {
    return driverVersion;
  }

  public void setDriverVersion(String driverVersion) {
    this.driverVersion = driverVersion;
  }

  public boolean isScreenRecordingEnabled() {
    return screenRecordingEnabled;
  }

  public void setScreenRecordingEnabled(boolean screenRecordingEnabled) {
    this.screenRecordingEnabled = screenRecordingEnabled;
  }

  public String getScreenRecordingOutputFolder() {
    return screenRecordingOutputFolder;
  }

  public void setScreenRecordingOutputFolder(String screenRecordingOutputFolder) {
    this.screenRecordingOutputFolder = screenRecordingOutputFolder;
  }

  public String getBrowserVersion() {
    return browserVersion;
  }

  public void setBrowserVersion(String browserVersion) {
    this.browserVersion = browserVersion;
  }

  public boolean isEnableVNC() {
    return enableVNC;
  }

  public void setEnableVNC(boolean enableVNC) {
    this.enableVNC = enableVNC;
  }

  public String getDockerNetwork() {
    return dockerNetwork;
  }

  public void setDockerNetwork(String dockerNetwork) {
    this.dockerNetwork = dockerNetwork;
  }

  public String getRemoteBrowserURL() {
    return remoteBrowserURL;
  }

  public void setRemoteBrowserURL(String remoteBrowserURL) {
    this.remoteBrowserURL = remoteBrowserURL;
  }

  public String getOs() {
    return os;
  }

  public void setOs(String os) {
    this.os = os;
  }

  public String getOsVersion() {
    return osVersion;
  }

  public void setOsVersion(String osVersion) {
    this.osVersion = osVersion;
  }


  @Override
  public String toString() {
    return "WebUIFormData{" +
           "alias='" + alias + '\'' +
           ", browserEnabled=" + browserEnabled +
           ", maximizedBrowserWindow=" + maximizedBrowserWindow +
           ", headlessMode=" + headlessMode +
           ", browserWindowSize='" + browserWindowSize + '\'' +
           ", browserType=" + browserType +
           ", type=" + type +
           ", driverVersion='" + driverVersion + '\'' +
           ", screenRecordingEnabled=" + screenRecordingEnabled +
           ", screenRecordingOutputFolder=" + screenRecordingOutputFolder +
           ", browserVersion='" + browserVersion + '\'' +
           ", enableVNC=" + enableVNC +
           ", dockerNetwork='" + dockerNetwork + '\'' +
           ", remoteBrowserURL='" + remoteBrowserURL + '\'' +
           ", os='" + os + '\'' +
           ", osVersion='" + osVersion + '\'' +
           '}';
  }
}
