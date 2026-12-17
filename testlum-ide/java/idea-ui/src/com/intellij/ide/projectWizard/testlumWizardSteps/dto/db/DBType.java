// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.db;

import com.intellij.icons.AllIcons;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.UiSelectable;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;

import javax.swing.*;
import java.util.Arrays;

public enum DBType implements UiSelectable {
  POSTGRES(
    "postgresIntegration",
    "postgres",
    "Postgres",
    AllIcons.Testlum.BigTags.Postgres,
    "org.postgresql.Driver",
    "jdbc:postgresql://%s:%s/%s",
    WizardUiBundle.message("generator.db.postgresql.host"),
    WizardUiBundle.message("generator.db.postgresql.port"),
    WizardUiBundle.message("generator.db.postgresql.database"),
    WizardUiBundle.message("generator.db.postgresql.username"),
    WizardUiBundle.message("generator.db.postgresql.password")
  ),
  MYSQL(
    "mysqlIntegration",
    "mysql",
    "MySQL",
    AllIcons.Testlum.BigTags.Mysql,
    "com.mysql.cj.jdbc.Driver",
    "jdbc:mysql://%s:%s/%s",
    WizardUiBundle.message("generator.db.mysql.host"),
    WizardUiBundle.message("generator.db.mysql.port"),
    WizardUiBundle.message("generator.db.mysql.database"),
    WizardUiBundle.message("generator.db.mysql.username"),
    WizardUiBundle.message("generator.db.mysql.password")
  ),
  ORACLE(
    "oracleIntegration",
    "oracle",
    "Oracle",
    AllIcons.Testlum.BigTags.Oracle,
    "oracle.jdbc.OracleDriver",
    "jdbc:oracle:thin:@%s:%s/%s",
    WizardUiBundle.message("generator.db.localhost"),
    WizardUiBundle.message("generator.db.oracle.port"),
    WizardUiBundle.message("generator.db.database"),
    WizardUiBundle.message("generator.db.username"),
    WizardUiBundle.message("generator.db.password")
  ),
  DYNAMODB(
    "dynamoIntegration",
    "dynamo",
    "Dynamo DB",
    AllIcons.Testlum.BigTags.Dynamo,
    null, null,
    WizardUiBundle.message("generator.db.dynamo.region"),
    WizardUiBundle.message("generator.db.dynamo.endpoint"), null, null, null
  ),
  MONGODB(
    "mongoIntegration",
    "mongo",
    "Mongo",
    AllIcons.Testlum.BigTags.Mongo,
    null, null,
    WizardUiBundle.message("generator.db.localhost"),
    WizardUiBundle.message("generator.db.mongo.port"),
    WizardUiBundle.message("generator.db.database"),
    WizardUiBundle.message("generator.db.username"),
    WizardUiBundle.message("generator.db.password")
  ),
  REDIS(
    "redisIntegration",
    "redis",
    "Redis",
    AllIcons.Testlum.BigTags.Redis,
    null, null,
    WizardUiBundle.message("generator.db.localhost"),
    WizardUiBundle.message("generator.db.redis.port"), null, null, null
  ),
  CLICKHOUSE(
    "clickhouseIntegration",
    "clickhouse",
    "Clickhouse",
    AllIcons.Testlum.BigTags.Clickhouse,
    "com.clickhouse.jdbc.ClickHouseDriver",
    "jdbc:clickhouse://%s:%s/%s",
    WizardUiBundle.message("generator.db.localhost"),
    WizardUiBundle.message("generator.db.clickhouse.port"),
    WizardUiBundle.message("generator.db.database"),
    WizardUiBundle.message("generator.db.username"),
    WizardUiBundle.message("generator.db.password")
  ),
  ABSTRACT_DB(
    "sqlDatabaseIntegration",
    "sqlDatabase",
    "SQL DB",
    AllIcons.Testlum.BigTags.Sql_database,
    null, null,
    WizardUiBundle.message("generator.db.localhost"),
    WizardUiBundle.message("generator.db.port"),
    WizardUiBundle.message("generator.db.database"),
    WizardUiBundle.message("generator.db.username"),
    WizardUiBundle.message("generator.db.password")
  );

  private final String tagName;
  private final String configTagName;
  private final String uiLabel;
  private final Icon icon;
  private final String jdbcDriver;
  private final String connectionUrl;

  private final String defaultHost;
  private final String defaultPort;
  private final String defaultDatabase;
  private final String defaultUsername;
  private final String defaultPassword;

  DBType(String tagName, String configTagName, String uiLabel, Icon icon, String jdbcDriver, String connectionUrl,
         String defaultHost, String defaultPort, String defaultDatabase, String defaultUsername, String defaultPassword) {
    this.tagName = tagName;
    this.configTagName = configTagName;
    this.uiLabel = uiLabel;
    this.icon = icon;
    this.jdbcDriver = jdbcDriver;
    this.connectionUrl = connectionUrl;
    this.defaultHost = defaultHost;
    this.defaultPort = defaultPort;
    this.defaultDatabase = defaultDatabase;
    this.defaultUsername = defaultUsername;
    this.defaultPassword = defaultPassword;
  }

  public String getTagName() {
    return tagName;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public Icon getIcon() {
    return icon;
  }

  public String getConfigTagName() {
    return configTagName;
  }

  public String getJdbcDriver() {
    return jdbcDriver;
  }

  public String getConnectionUrl() {
    return connectionUrl;
  }

  public String getDefaultHost() {
    return defaultHost;
  }

  public String getDefaultPort() {
    return defaultPort;
  }

  public String getDefaultDatabase() {
    return defaultDatabase;
  }

  public String getDefaultUsername() {
    return defaultUsername;
  }

  public String getDefaultPassword() {
    return defaultPassword;
  }

  public static DBType getEnumByUiLabel(String text) {
    return Arrays.stream(values()).filter(t -> t.getUiLabel().equals(text)).findFirst().orElse(POSTGRES);
  }
}
