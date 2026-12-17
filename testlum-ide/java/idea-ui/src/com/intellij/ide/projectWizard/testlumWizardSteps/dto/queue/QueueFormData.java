// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.queue;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.DEFAULT_ALIAS_VALUE;

public class QueueFormData extends FormData {

  private String alias = DEFAULT_ALIAS_VALUE;
  private boolean enabled = true;
  private boolean truncate;
  private QueueTool queueTool = QueueTool.KAFKA;

  // Kafka
  private String bootstrapAddress = WizardUiBundle.message("generator.kafka.address");
  private String autoOffsetReset = WizardUiBundle.message("generator.kafka.auto.offset.reset");
  private String maxPollRecords = WizardUiBundle.message("generator.kafka.max.poll.records");
  private String maxPollIntervalMs =  WizardUiBundle.message("generator.kafka.max.poll.interval");
  private String clientId =  WizardUiBundle.message("generator.kafka.client.id");
  private String groupId =  WizardUiBundle.message("generator.kafka.group.id");
  private String autoCommitTimeout;

  // RabbitMQ
  private String host = WizardUiBundle.message("generator.rabbit.host");
  private String port = WizardUiBundle.message("generator.rabbit.port");
  private String username = WizardUiBundle.message("generator.rabbit.username");
  private String password =  WizardUiBundle.message("generator.rabbit.password");
  private String apiPort = WizardUiBundle.message("generator.rabbit.api.port");
  private String virtualHost = WizardUiBundle.message("generator.rabbit.virtual.host");
  private boolean enabledMetrics;

  // SQS
  private String region =  WizardUiBundle.message("generator.sqs.region");
  private String endpoint =  WizardUiBundle.message("generator.sqs.endpoint");
  private String accessKeyId;
  private String secretAccessKey;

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

  public QueueTool getQueueTool() {
    return queueTool;
  }

  public void setQueueTool(QueueTool queueTool) {
    this.queueTool = queueTool;
  }

  public String getBootstrapAddress() {
    return bootstrapAddress;
  }

  public void setBootstrapAddress(String bootstrapAddress) {
    this.bootstrapAddress = bootstrapAddress;
  }

  public String getAutoOffsetReset() {
    return autoOffsetReset;
  }

  public void setAutoOffsetReset(String autoOffsetReset) {
    this.autoOffsetReset = autoOffsetReset;
  }

  public String getMaxPollRecords() {
    return maxPollRecords;
  }

  public void setMaxPollRecords(String maxPollRecords) {
    this.maxPollRecords = maxPollRecords;
  }

  public String getMaxPollIntervalMs() {
    return maxPollIntervalMs;
  }

  public void setMaxPollIntervalMs(String maxPollIntervalMs) {
    this.maxPollIntervalMs = maxPollIntervalMs;
  }

  public String getClientId() {
    return clientId;
  }

  public void setClientId(String clientId) {
    this.clientId = clientId;
  }

  public String getGroupId() {
    return groupId;
  }

  public void setGroupId(String groupId) {
    this.groupId = groupId;
  }

  public String getAutoCommitTimeout() {
    return autoCommitTimeout;
  }

  public void setAutoCommitTimeout(String autoCommitTimeout) {
    this.autoCommitTimeout = autoCommitTimeout;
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

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getApiPort() {
    return apiPort;
  }

  public void setApiPort(String apiPort) {
    this.apiPort = apiPort;
  }

  public String getVirtualHost() {
    return virtualHost;
  }

  public void setVirtualHost(String virtualHost) {
    this.virtualHost = virtualHost;
  }

  public boolean isEnabledMetrics() {
    return enabledMetrics;
  }

  public void setEnabledMetrics(boolean enabledMetrics) {
    this.enabledMetrics = enabledMetrics;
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
}
