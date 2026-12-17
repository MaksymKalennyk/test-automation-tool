// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.util.Arrays;

public enum DatabaseTag implements UiTagSelectable {

  POSTGRES("Postgres", "postgresIntegration", "postgres", AllIcons.Testlum.BigTags.Postgres, "postgres", "migrate"),
  MYSQL("MySQL", "mysqlIntegration", "mysql", AllIcons.Testlum.BigTags.Mysql, "mysql", "migrate"),
  ORACLE("Oracle", "oracleIntegration", "oracle", AllIcons.Testlum.BigTags.Oracle, "oracle", "migrate"),
  DYNAMO_DB("Dynamo DB", "dynamoIntegration", "dynamo", AllIcons.Testlum.BigTags.Dynamo, "dynamo", "migrate"),
  MONGO("Mongo", "mongoIntegration", "mongo", AllIcons.Testlum.BigTags.Mongo, "mongo", "migrate"),
  REDIS("Redis", "redisIntegration", "redis", AllIcons.Testlum.BigTags.Redis, "redis", "migrate"),
  CLICKHOUSE("Clickhouse", "clickhouseIntegration", "clickhouse", AllIcons.Testlum.BigTags.Clickhouse, "clickhouse", "migrate"),
  SQL_DB("SQL DB", "sqlDatabaseIntegration", "sqlDatabase", AllIcons.Testlum.BigTags.Sql_database, "sqlDatabase", "migrate");

  private final String uiLabel;
  private final String integrationXmlTagName;
  private final String configXmlTagName;
  private final String[] scenarioTagNames;
  private final Icon icon;

  DatabaseTag(String uiLabel, String integrationXmlTagName, String configXmlTagName, Icon icon,  String ... scenarioTagNames) {
    this.uiLabel = uiLabel;
    this.integrationXmlTagName = integrationXmlTagName;
    this.configXmlTagName = configXmlTagName;
    this.scenarioTagNames = scenarioTagNames;
    this.icon = icon;
  }

  @Override
  public String getUiLabel() {
    return uiLabel;
  }

  @Override
  public String getIntegrationXmlName() {
    return integrationXmlTagName;
  }

  @Override
  public String getConfigXmlName() {
    return configXmlTagName;
  }

  @Override
  public String[] getScenarioTagNames() {
    return scenarioTagNames;
  }

  @Override
  public Icon getIcon() {
    return icon;
  }

  @Override
  public XmlTagOrderStrategy getStrategy() {
    return switch (this) {
      case POSTGRES, MYSQL, ORACLE, SQL_DB, CLICKHOUSE -> new XmlTagOrderStrategy(Arrays.asList(
        "jdbcDriver", "username", "password", "connectionUrl", "schema", "hikari"
      ));
      case DYNAMO_DB -> new XmlTagOrderStrategy(Arrays.asList(
        "region", "endpoint", "accessKeyId", "secretAccessKey", "sessionToken"
      ));
      case MONGO -> new XmlTagOrderStrategy(Arrays.asList(
        "database", "host", "port", "username", "password"
      ));
      case REDIS -> new XmlTagOrderStrategy(Arrays.asList(
        "host", "port"
      ));
    };
  }

  @Override
  public String getDefaultAliasPrefix() {
    return "DATABASE";
  }

  public static DatabaseTag getTagByConfigXmlName(String configXmlName) {
    return ContainerUtil.find(values(), tag -> tag.getConfigXmlName().equals(configXmlName));
  }

}
