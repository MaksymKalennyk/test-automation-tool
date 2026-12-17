// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.messaging;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.DEFAULT_ALIAS_VALUE;

public class MessagingFormData extends FormData {

  private String alias = DEFAULT_ALIAS_VALUE;
  private boolean enabled = true;
  private MessagingTool messagingTool = MessagingTool.SENDGRID;

  // SendGrid
  private String apiKey;

  // SES
  private String region = WizardUiBundle.message("generator.ses.region");
  private String endpoint = WizardUiBundle.message("generator.ses.endpoint");
  private String accessKeyId;
  private String secretAccessKey;

  // SMTP
  private String host = WizardUiBundle.message("generator.smtp.host");
  private String port = WizardUiBundle.message("generator.smtp.port");
  private String username = WizardUiBundle.message("generator.smtp.username");
  private String password = WizardUiBundle.message("generator.smtp.password");
  private boolean smtpAuth;
  private boolean smtpStarttlsEnable;

  // Twilio
  private String accountSid;
  private String authToken;
  private String twilioNumber;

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

  public MessagingTool getMessagingTool() {
    return messagingTool;
  }

  public void setMessagingTool(MessagingTool messagingTool) {
    this.messagingTool = messagingTool;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getApiKey() {
    return apiKey;
  }

  public void setApiKey(String apiKey) {
    this.apiKey = apiKey;
  }

  public String getRegion() {
    return region;
  }

  public void setRegion(String region) {
    this.region = region;
  }

  public String getEndpoint() {
    return endpoint;
  }

  public void setEndpoint(String endpoint) {
    this.endpoint = endpoint;
  }

  public String getAccessKeyId() {
    return accessKeyId;
  }

  public void setAccessKeyId(String accessKeyId) {
    this.accessKeyId = accessKeyId;
  }

  public String getSecretAccessKey() {
    return secretAccessKey;
  }

  public void setSecretAccessKey(String secretAccessKey) {
    this.secretAccessKey = secretAccessKey;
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

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public boolean isSmtpAuth() {
    return smtpAuth;
  }

  public void setSmtpAuth(boolean smtpAuth) {
    this.smtpAuth = smtpAuth;
  }

  public boolean isSmtpStarttlsEnable() {
    return smtpStarttlsEnable;
  }

  public void setSmtpStarttlsEnable(boolean smtpStarttlsEnable) {
    this.smtpStarttlsEnable = smtpStarttlsEnable;
  }

  public String getAccountSid() {
    return accountSid;
  }

  public void setAccountSid(String accountSid) {
    this.accountSid = accountSid;
  }

  public String getAuthToken() {
    return authToken;
  }

  public void setAuthToken(String authToken) {
    this.authToken = authToken;
  }

  public String getTwilioNumber() {
    return twilioNumber;
  }

  public void setTwilioNumber(String twilioNumber) {
    this.twilioNumber = twilioNumber;
  }
}
