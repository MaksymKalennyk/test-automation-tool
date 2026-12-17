// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util;

import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;

public class IntegrationsXmlConstants {

  // GENERAL CONSTANTS
  public static final String INTEGRATIONS_ROOT_NAME = TestlumConfigurationTagNamesBundle.message("integrations.root");
  public static final String ENABLED_ATTR_NAME = TestlumConfigurationTagNamesBundle.message("integrations.config.enabled");
  public static final String ENABLED_DEFAULT_VALUE = TestlumConfigurationTagNamesBundle.message("integrations.config.enabled.default");
  public static final String ALIAS_ATTR_NAME = TestlumConfigurationTagNamesBundle.message("integrations.config.alias");

  // API CONSTANTS
  public static final String PROTOCOL_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.api.websocket.protocol");
  public static final String PROTOCOL_STOMP_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.api.websocket.protocol.stomp");
  public static final String PROTOCOL_STANDARD_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.api.websocket.protocol.standard");
  public static final String URL_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.api.url");

  // AUTHENTICATION CONSTANTS
  public static final String AUTH_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.api.auth");
  public static final String AUTH_STRATEGY_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.api.auth.authStrategy");
  public static final String AUTH_LOGOUT_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.api.auth.autoLogout");
  public static final String AUTH_TOKEN_NAME_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.api.auth.tokenName");
  public static final String AUTH_CLASS_NAME_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.api.auth.authCustomClassName");

  // DATABASE
  public static final String JDBC_DRIVER_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.jdbcDriver");
  public static final String CONNECTION_URL_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.connectionUrl");
  public static final String SCHEMA_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.schema");
  public static final String SESSION_TOKEN_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.sessionToken");
  public static final String DATABASE_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.databaseName");
  public static final String TRUNCATE_ATTR_NAME = TestlumConfigurationTagNamesBundle.message("integrations.config.truncate");

  // AWS
  public static final String REGION_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.aws.region");
  public static final String ENDPOINT_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.aws.endpoint");
  public static final String ACCESS_KEY_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.aws.accessKeyId");
  public static final String SECRET_ACCESS_KEY_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.aws.secretAccessKey");

  // CONNECTION
  public static final String USERNAME_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.connection.username");
  public static final String PASSWORD_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.connection.password");
  public static final String HOST_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.host");
  public static final String PORT_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.port");
  public static final String SCHEME_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.scheme");

  // QUEUE
  public static final String API_PORT_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.queue.apiPort");
  public static final String VIRTUAL_HOST_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.queue.virtualHost");
  public static final String ENABLED_METRICS_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.rabbit.enabledMetrics");
  public static final String BOOTSTRAP_ADDRESS_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.kafka.bootstrapAddress");
  public static final String AUTO_OFFSET_RESET_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.kafka.autoOffsetReset");
  public static final String MAX_POLL_RECORDS_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.kafka.maxPollRecords");
  public static final String MAX_POLL_INTERVAL_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.kafka.maxPollIntervalMs");
  public static final String CLIENT_ID_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.kafka.clientId");
  public static final String GROUP_ID_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.kafka.groupId");

  // MESSAGING
  public static final String SMTP_AUTH_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.smtp.auth");
  public static final String SMTP_STARTTLS_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.smtp.starttls");
  public static final String ACCOUNT_SID_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.twilio.accountSid");
  public static final String AUTH_TOKEN_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.twilio.authToken");
  public static final String TWILIO_NUMBER_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.twilio.twilioNumber");
  public static final String API_KEY_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.sendgrid.apiKey");

  // ELASTIC
  public static final String CONNECTION_TIMEOUT_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.elastic.connectionTimeout");
  public static final String SIGNER_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.elastic.signer");
  public static final String SOCKET_TIMEOUT_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.elastic.socketTimeout");
  public static final String SERVICE_NAME_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.elastic.serviceName");

  // HIKARI
  public static final String IDLE_TIMEOUT_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari.idleTimeout");
  public static final String MAX_LIFETIME_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari.maxLifetime");
  public static final String MAX_POOL_SIZE_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari.maximumPoolSize");
  public static final String MIN_IDLE_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari.minimumIdle");
  public static final String CONNECTION_INIT_SQL_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari.connectionInitSql");
  public static final String CONNECTION_TEST_QUERY_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari.connectionTestQuery");
  public static final String POOL_NAME_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari.poolName");
  public static final String HIKARI_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari");
  public static final String AUTO_COMMIT_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari.autocommit");
  public static final String AUTO_COMMIT_TIMEOUT_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari.autocommit.timeout");
  public static final String AUTO_COMMIT_DEFAULT = TestlumConfigurationTagNamesBundle.message("integrations.config.database.hikari.autocommit.default");

  // AI
  public static final String AI_API_KEY_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.ai.apiKey");
  public static final String AI_MODEL_NAME_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.ai.modelName");
  public static final String AI_BASE_URL_TAG = TestlumConfigurationTagNamesBundle.message("integrations.config.ai.baseUrl");
}
