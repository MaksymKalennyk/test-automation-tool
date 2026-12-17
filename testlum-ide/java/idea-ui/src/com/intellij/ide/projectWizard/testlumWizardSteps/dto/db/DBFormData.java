// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.db;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.DEFAULT_ALIAS_VALUE;

public class DBFormData extends FormData {

  // storage fields
  private String alias = DEFAULT_ALIAS_VALUE;
  private boolean enabled = true;
  private boolean truncate;

  // database config integrations
  private String jdbcDriver = DBType.POSTGRES.getJdbcDriver();
  private String connectionUrl;
  private String username = WizardUiBundle.message("generator.db.postgresql.username");
  private String password = WizardUiBundle.message("generator.db.postgresql.password");
  private String schema = "public";
  private DBType type = DBType.POSTGRES;

  // Dynamo fields
  private String region;
  private String endpoint;
  private String accessKeyId;
  private String secretAccessKey;
  private String sessionToken;

  private String database = WizardUiBundle.message("generator.db.postgresql.database");
  private String host = WizardUiBundle.message("generator.db.postgresql.host");
  private String port = WizardUiBundle.message("generator.db.postgresql.port");

  public String getAlias() {
    return alias;
  }

  public void setAlias(String alias) {
    this.alias = alias;
  }

  public boolean isTruncate() {
    return truncate;
  }

  public void setTruncate(boolean truncate) {
    this.truncate = truncate;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public String getJdbcDriver() {
    return jdbcDriver;
  }

  public void setJdbcDriver(String jdbcDriver) {
    this.jdbcDriver = jdbcDriver;
  }

  public String getConnectionUrl() {
    return connectionUrl;
  }

  public void setConnectionUrl(String connectionUrl) {
    this.connectionUrl = connectionUrl;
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

  public String getSchema() {
    return schema;
  }

  public void setSchema(String schema) {
    this.schema = schema;
  }

  public DBType getType() {
    return type;
  }

  public void setType(DBType type) {
    this.type = type;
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

  public String getSessionToken() {
    return sessionToken;
  }

  public void setSessionToken(String sessionToken) {
    this.sessionToken = sessionToken;
  }

  public String getDatabase() {
    return database;
  }

  public void setDatabase(String database) {
    this.database = database;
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

  @Override
  public String toString() {
    return "DBFormData{" +
           "alias='" + alias + '\'' +
           ", enabled=" + enabled +
           ", truncate=" + truncate +
           ", jdbcDriver='" + jdbcDriver + '\'' +
           ", connectionUrl='" + connectionUrl + '\'' +
           ", username='" + username + '\'' +
           ", password='" + password + '\'' +
           ", schema='" + schema + '\'' +
           ", type=" + type +
           ", region='" + region + '\'' +
           ", endpoint='" + endpoint + '\'' +
           ", accessKeyId='" + accessKeyId + '\'' +
           ", secretAccessKey='" + secretAccessKey + '\'' +
           ", sessionToken='" + sessionToken + '\'' +
           ", database='" + database + '\'' +
           ", host='" + host + '\'' +
           ", port='" + port + '\'' +
           '}';
  }
}
