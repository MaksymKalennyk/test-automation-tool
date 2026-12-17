// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.ai.AiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.CommonUiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.api.ApiFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.aws.AwsFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.db.DBFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.messaging.MessagingFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.BrowserStackLoginData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.DeviceFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.mobile.MobileFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.nativeDevice.NativeDeviceFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.queue.QueueFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.searching.SearchingFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.webUi.WebUIFormData;

import java.util.ArrayList;
import java.util.List;

public class ConfigCollector {

  // Common configurations
  private CommonUiFormData webCommonUiFormData;
  private MobileFormData mobileBrowserCommonUiFormData;
  private MobileFormData nativeCommonUiFormData;
  private BrowserStackLoginData browserStackLoginData;

  // List of configurations
  private List<ApiFormData> apiConfigs = new ArrayList<>();
  private List<DBFormData> dbConfigs = new ArrayList<>();
  private List<DeviceFormData> mobileBrowserDeviceConfigs = new ArrayList<>();
  private List<NativeDeviceFormData> nativeDeviceConfigs = new ArrayList<>();
  private List<WebUIFormData> webUIConfigs = new ArrayList<>();
  private List<MessagingFormData> messagingConfigs = new ArrayList<>();
  private List<QueueFormData> queueConfigs = new ArrayList<>();
  private List<AwsFormData> awsConfigs = new ArrayList<>();
  private List<SearchingFormData> searchingConfigs = new ArrayList<>();
  private List<AiFormData> aiConfigs = new ArrayList<>();

  public void clearCollector() {
    webCommonUiFormData = null;
    mobileBrowserCommonUiFormData = null;
    nativeCommonUiFormData = null;
    browserStackLoginData = null;

    apiConfigs.clear();
    dbConfigs.clear();
    mobileBrowserDeviceConfigs.clear();
    nativeDeviceConfigs.clear();
    webUIConfigs.clear();
    messagingConfigs.clear();
    queueConfigs.clear();
    awsConfigs.clear();
    searchingConfigs.clear();
    aiConfigs.clear();
  }

  public CommonUiFormData getWebCommonUiFormData() {
    return webCommonUiFormData;
  }

  public void setWebCommonUiFormData(CommonUiFormData webCommonUiFormData) {
    this.webCommonUiFormData = webCommonUiFormData;
  }

  public MobileFormData getMobileBrowserCommonUiFormData() {
    return mobileBrowserCommonUiFormData;
  }

  public void setMobileBrowserCommonUiFormData(MobileFormData mobileBrowserCommonUiFormData) {
    this.mobileBrowserCommonUiFormData = mobileBrowserCommonUiFormData;
  }

  public MobileFormData getNativeCommonUiFormData() {
    return nativeCommonUiFormData;
  }

  public void setNativeCommonUiFormData(MobileFormData nativeCommonUiFormData) {
    this.nativeCommonUiFormData = nativeCommonUiFormData;
  }

  public BrowserStackLoginData getBrowserStackLoginData() {
    return browserStackLoginData;
  }

  public void setBrowserStackLoginData(BrowserStackLoginData browserStackLoginData) {
    this.browserStackLoginData = browserStackLoginData;
  }

  public List<ApiFormData> getApiConfigs() {
    return apiConfigs;
  }

  public void addApiConfig(ApiFormData apiConfig) {
    apiConfigs.add(apiConfig);
  }

  public List<DBFormData> getDbConfigs() {
    return dbConfigs;
  }

  public void addDbConfig(DBFormData dbConfig) {
    dbConfigs.add(dbConfig);
  }

  public List<DeviceFormData> getMobileBrowserDeviceConfigs() {
    return mobileBrowserDeviceConfigs;
  }

  public void addMobileBrowserDeviceConfig(DeviceFormData mobileBrowserDeviceConfig) {
    mobileBrowserDeviceConfigs.add(mobileBrowserDeviceConfig);
  }

  public List<NativeDeviceFormData> getNativeDeviceConfigs() {
    return nativeDeviceConfigs;
  }

  public void addNativeDeviceConfig(NativeDeviceFormData nativeDeviceConfig) {
    nativeDeviceConfigs.add(nativeDeviceConfig);
  }

  public List<WebUIFormData> getWebUIConfigs() {
    return webUIConfigs;
  }

  public void addWebUIConfig(WebUIFormData webUIConfig) {
    webUIConfigs.add(webUIConfig);
  }

  public List<MessagingFormData> getMessagingConfigs() {
    return messagingConfigs;
  }

  public void addMessagingConfig(MessagingFormData messagingConfig) {
    messagingConfigs.add(messagingConfig);
  }

  public List<QueueFormData> getQueueConfigs() {
    return queueConfigs;
  }

  public void addQueueConfig(QueueFormData queueConfig) {
    queueConfigs.add(queueConfig);
  }

  public List<AwsFormData> getAwsConfigs() {
    return awsConfigs;
  }

  public void addAwsConfig(AwsFormData awsConfig) {
    awsConfigs.add(awsConfig);
  }

  public List<SearchingFormData> getSearchingConfigs() {
    return searchingConfigs;
  }

  public void addSearchingConfig(SearchingFormData searchingConfig) {
    searchingConfigs.add(searchingConfig);
  }

  public List<AiFormData> getAiConfigs() {
    return aiConfigs;
  }

  public void addAiConfig(final AiFormData aiConfig) {
    aiConfigs.add(aiConfig);
  }
}
