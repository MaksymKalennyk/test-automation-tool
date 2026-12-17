// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.producer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.DatabaseTag;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil.*;

public class DatabaseTagProducer {

  public static void produceDefaultsForNode(DatabaseTag tag, Node node) {
    Document document = node.getOwnerDocument();
    if (tag == null) {
      return;
    }
    switch (tag) {
      case POSTGRES, MYSQL, ORACLE, CLICKHOUSE, SQL_DB -> produceSqlStructure(node, tag, document);
      case DYNAMO_DB -> produceDynamoStructure(node, document);
      case MONGO -> produceMongoStructure(node, document);
      case REDIS -> produceRedisStructure(node, document);
    }
  }

  private static void produceSqlStructure(Node node, DatabaseTag tag, Document document) {
    if (tag != DatabaseTag.SQL_DB) {
      String jdbcDriverName = getDefaultJdbcDriverName(tag);
      addNewNode(document, JDBC_DRIVER_TAG, jdbcDriverName, node);
    }
    String username = tag == DatabaseTag.POSTGRES ? "neondb_owner" : (tag == DatabaseTag.MYSQL ? "wUHHD4F1vpPVDje.root" : "username");
    addNewNode(document, USERNAME_TAG, username, node);
    String password = tag == DatabaseTag.POSTGRES ? "npg_qPRi0hu1ZUgl" : (tag == DatabaseTag.MYSQL ? "ZjdZTQ0JxpJTh5t3" : "password");
    addNewNode(document, PASSWORD_TAG, password, node);
    if (tag != DatabaseTag.SQL_DB) {
      String jdbcUrl = getDefaultConnectionUrl(tag);
      addNewNode(document, CONNECTION_URL_TAG, jdbcUrl, node);
    }
    if (tag != DatabaseTag.CLICKHOUSE) {
      addNewNode(document, SCHEMA_TAG, "public", node);
      addHikariNode(document, node, tag);
    }
  }

  private static void produceDynamoStructure(Node node, Document document) {
    addNewNode(document, REGION_TAG, "us-east-1", node);
    addNewNode(document, ENDPOINT_TAG, "http://localhost:8000", node);
    addNewNode(document, ACCESS_KEY_TAG, "ACCESS_KEY", node);
    addNewNode(document, SECRET_ACCESS_KEY_TAG, "SECRET_KEY", node);
    addNewNode(document, SESSION_TOKEN_TAG, "SESSION_TOKEN", node);
  }

  private static void produceMongoStructure(Node node, Document document) {
    addNewNode(document, DATABASE_TAG, "testlum", node);
    addNewNode(document, HOST_TAG, "localhost", node);
    addNewNode(document, PORT_TAG, "27017", node);
    addNewNode(document, USERNAME_TAG, "username", node);
    addNewNode(document, PASSWORD_TAG, "password", node);
  }

  private static void produceRedisStructure(Node node, Document document) {
    addNewNode(document, HOST_TAG, "localhost", node);
    addNewNode(document, PORT_TAG, "6379", node);
  }

  private static void addHikariNode(Document document, Node node, DatabaseTag tag) {
    Element hikariNode = document.createElement(HIKARI_TAG);
    node.appendChild(hikariNode);
    addNewNode(document, CONNECTION_TIMEOUT_TAG, "45000", hikariNode);
    addNewNode(document, IDLE_TIMEOUT_TAG, "60000", hikariNode);
    addNewNode(document, MAX_LIFETIME_TAG, "180000", hikariNode);
    addNewNode(document, MAX_POOL_SIZE_TAG, "50", hikariNode);
    addNewNode(document, MIN_IDLE_TAG, "5", hikariNode);
    addNewNode(document, CONNECTION_INIT_SQL_TAG, "SELECT 1", hikariNode);
    addNewNode(document, CONNECTION_TEST_QUERY_TAG, "SELECT 1", hikariNode);
    addNewNode(document, POOL_NAME_TAG, "core-" + tag.getConfigXmlName() + "-db-pool", hikariNode);
    addNewNode(document, AUTO_COMMIT_TAG, "true", hikariNode);
  }

  private static String getDefaultJdbcDriverName(DatabaseTag tag) {
    return switch (tag) {
      case POSTGRES -> "org.postgresql.Driver";
      case MYSQL -> "com.mysql.cj.jdbc.Driver";
      case ORACLE -> "oracle.jdbc.OracleDriver";
      case CLICKHOUSE -> "com.clickhouse.jdbc.ClickHouseDriver";
      case SQL_DB -> "JDBC Driver";
      default -> null;
    };
  }

  private static String getDefaultConnectionUrl(DatabaseTag tag) {
    return switch (tag) {
      case POSTGRES -> "jdbc:postgresql://ep-solitary-sky-a8zj2f86-pooler.eastus2.azure.neon.tech:5432/testlum";
      case MYSQL -> "jdbc:mysql://gateway01.eu-central-1.prod.aws.tidbcloud.com:4000/public";
      case ORACLE -> "jdbc:oracle:thin:@localhost:1521/testlum";
      case CLICKHOUSE -> "jdbc:clickhouse://localhost:8123/testlum";
      case SQL_DB -> "jdbc:mysql://localhost:3306/testlum";
      default -> null;
    };
  }

}
