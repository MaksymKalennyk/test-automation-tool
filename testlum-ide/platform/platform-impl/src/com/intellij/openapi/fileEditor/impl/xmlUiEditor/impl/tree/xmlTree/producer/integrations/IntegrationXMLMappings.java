// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.integrations;

import java.util.Map;

public class IntegrationXMLMappings {

  public static final Map<String, String> INTEGRATION_MAPPING_CHILD_TO_WRAPPER;

  static {
    INTEGRATION_MAPPING_CHILD_TO_WRAPPER = Map.ofEntries(Map.entry("http", "apis"),
                                                         Map.entry("auth", "apis"),
                                                         Map.entry("websocket", "websockets"),
                                                         Map.entry("graphql", "graphqlIntegration"),
                                                         Map.entry("lambda", "lambdaIntegration"),
                                                         Map.entry("dynamo", "dynamoIntegration"),
                                                         Map.entry("mongo", "mongoIntegration"),
                                                         Map.entry("postgres", "postgresIntegration"),
                                                         Map.entry("mysql", "mysqlIntegration"),
                                                         Map.entry("clickhouse", "clickhouseIntegration"),
                                                         Map.entry("oracle", "oracleIntegration"),
                                                         Map.entry("redis", "redisIntegration"),
                                                         Map.entry("kafka", "kafkaIntegration"),
                                                         Map.entry("rabbit", "rabbitmqIntegration"),
                                                         Map.entry("sqs", "sqsIntegration"),
                                                         Map.entry("elasticsearch", "elasticsearchIntegration"),
                                                         Map.entry("sendgrid", "sendgridIntegration"),
                                                         Map.entry("twilio", "twilioIntegration"),
                                                         Map.entry("smtp", "smtpIntegration"),
                                                         Map.entry("ses", "sesIntegration"),
                                                         Map.entry("sqlDatabase", "sqlDatabaseIntegration"),
                                                         Map.entry("ai", "aiIntegration"),
                                                         Map.entry("s3", "s3Integration"));
  }
}
