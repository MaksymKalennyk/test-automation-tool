// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.searching;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.DEFAULT_ALIAS_VALUE;

public class SearchingFormData extends FormData {

  private String alias = DEFAULT_ALIAS_VALUE;
  private boolean enabled = true;
  private boolean truncate;
  private SearchingTool searchingTool = SearchingTool.ELASTICSEARCH;
  private String host = WizardUiBundle.message("generator.elastic.host");
  private String port = WizardUiBundle.message("generator.elastic.port");
  private String schema = WizardUiBundle.message("generator.elastic.schema");
  private String connectionTimeout = WizardUiBundle.message("generator.elastic.connection.timeout");
  private String socketTimeout = WizardUiBundle.message("generator.elastic.socket.timeout");
  private boolean signer;
  private String serviceName = WizardUiBundle.message("generator.elastic.service.name");
  private String region = WizardUiBundle.message("generator.elastic.region");
  private String username = WizardUiBundle.message("generator.elastic.username");
  private String password = WizardUiBundle.message("generator.elastic.password");

  public String getAlias() {
    return alias;
  }

  public void setAlias(String alias) {
    this.alias = alias;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public boolean isTruncate() {
    return truncate;
  }

  public void setTruncate(boolean truncate) {
    this.truncate = truncate;
  }

  public SearchingTool getSearchingTool() {
    return searchingTool;
  }

  public void setSearchingTool(SearchingTool searchingTool) {
    this.searchingTool = searchingTool;
  }

  public String getHost() {
    return host;
  }

  public void setHost(String host) {
    this.host = host;
  }

  public String getPort() {
    return port;
  }

  public void setPort(String port) {
    this.port = port;
  }

  public String getSchema() {
    return schema;
  }

  public void setSchema(String schema) {
    this.schema = schema;
  }

  public String getConnectionTimeout() {
    return connectionTimeout;
  }

  public void setConnectionTimeout(String connectionTimeout) {
    this.connectionTimeout = connectionTimeout;
  }

  public String getSocketTimeout() {
    return socketTimeout;
  }

  public void setSocketTimeout(String socketTimeout) {
    this.socketTimeout = socketTimeout;
  }

  public boolean isSigner() {
    return signer;
  }

  public void setSigner(boolean signer) {
    this.signer = signer;
  }

  public String getServiceName() {
    return serviceName;
  }

  public void setServiceName(String serviceName) {
    this.serviceName = serviceName;
  }

  public String getRegion() {
    return region;
  }

  public void setRegion(String region) {
    this.region = region;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
