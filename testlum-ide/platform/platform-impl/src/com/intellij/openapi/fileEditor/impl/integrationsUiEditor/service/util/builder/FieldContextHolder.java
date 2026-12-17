// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder;

import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;

import java.util.List;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;

public class FieldContextHolder {

  public static final List<CreateFieldContext> URL_FIELD_CONTEXT = List.of(
    new CreateFieldContext("URL", URL_TAG, true, ValidationRule.NOT_EMPTY, ValidationRule.STRICT_URL)
  );

  public static final List<CreateFieldContext> GRAPHQL_URL_FIELD_CONTEXT = List.of(
    new CreateFieldContext("URL", URL_TAG, true, ValidationRule.NOT_EMPTY, ValidationRule.GRAPHQL_STRICT_URL)
  );

  public static final List<CreateFieldContext> WEBSOCKET_URL_FIELD_CONTEXT = List.of(
    new CreateFieldContext("URL", URL_TAG, true, ValidationRule.NOT_EMPTY, ValidationRule.WEBSOCKET_STRICT_URL)
  );

  public static final List<CreateFieldContext> AI_FIELDS_CONTEXT = List.of(
    new CreateFieldContext("Api Key", AI_API_KEY_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Model Name", AI_MODEL_NAME_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Base Url", AI_BASE_URL_TAG, false, ValidationRule.NOT_EMPTY)
  );

  public static final List<CreateFieldContext> AWS_FIELDS_CONTEXT = List.of(
    new CreateFieldContext("Region", REGION_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Endpoint", ENDPOINT_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Access Key Id", ACCESS_KEY_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Secret Access Key", SECRET_ACCESS_KEY_TAG, false, ValidationRule.NOT_EMPTY)
  );

  public static final List<CreateFieldContext> HOST_FIELDS_CONTEXT = List.of(
    new CreateFieldContext("Host", HOST_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Port", PORT_TAG, false, ValidationRule.NOT_EMPTY, ValidationRule.PORT)
  );

  public static final List<CreateFieldContext> USERNAME_FIELDS_CONTEXT = List.of(
    new CreateFieldContext("Username", USERNAME_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Password", PASSWORD_TAG, false, ValidationRule.NOT_EMPTY)
  );

  public static final List<CreateFieldContext> ELASTIC_FIELDS_CONTEXT = List.of(
    new CreateFieldContext("Scheme", SCHEME_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Connection Timeout", CONNECTION_TIMEOUT_TAG, false, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER),
    new CreateFieldContext("Socket Timeout", SOCKET_TIMEOUT_TAG, false, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER),
    new CreateFieldContext("Service Name", SERVICE_NAME_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Region", REGION_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Username", USERNAME_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Password", PASSWORD_TAG, false, ValidationRule.NOT_EMPTY)
  );

  public static final List<CreateFieldContext> RABBIT_FIELDS_CONTEXT = List.of(
    new CreateFieldContext("API Port", API_PORT_TAG, false, ValidationRule.NOT_EMPTY, ValidationRule.PORT),
    new CreateFieldContext("Virtual Host", VIRTUAL_HOST_TAG, false, ValidationRule.NOT_EMPTY)
  );

  public static final List<CreateFieldContext> KAFKA_FIELDS_CONTEXT = List.of(
    new CreateFieldContext("Bootstrap Address", BOOTSTRAP_ADDRESS_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Auto Offset Reset", AUTO_OFFSET_RESET_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Max Poll Records", MAX_POLL_RECORDS_TAG, false, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER),
    new CreateFieldContext("Max Poll Interval (ms)", MAX_POLL_INTERVAL_TAG, false, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER),
    new CreateFieldContext("Client ID", CLIENT_ID_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Group ID", GROUP_ID_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Auto Commit Timeout", AUTO_COMMIT_TIMEOUT_TAG, false, ValidationRule.GREATER_THAN_ZERO_NUMBER)
  );

  public static final List<CreateFieldContext> API_KEY_FIELD_CONTEXT = List.of(
    new CreateFieldContext("API Key", API_KEY_TAG, false, ValidationRule.NOT_EMPTY)
  );

  public static final List<CreateFieldContext> TWILIO_FIELDS_CONTEXT = List.of(
    new CreateFieldContext("Account SID", ACCOUNT_SID_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Auth Token", AUTH_TOKEN_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Twilio Number", TWILIO_NUMBER_TAG, false, ValidationRule.NOT_EMPTY)
  );

  public static final List<CreateFieldContext> DATABASE_FIELD_CONTEXT = List.of(
    new CreateFieldContext("Database", DATABASE_TAG, false, ValidationRule.NOT_EMPTY)
  );

  public static final List<CreateFieldContext> GENERAL_DATABASE_FIELDS_CONTEXT = List.of(
    new CreateFieldContext("JDBC Driver", JDBC_DRIVER_TAG, false, ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Connection URL", CONNECTION_URL_TAG, false, ValidationRule.NOT_EMPTY)
  );

  public static final List<CreateFieldContext> DYNAMO_FIELD_CONTEXT = List.of(
    new CreateFieldContext("Session Token", SESSION_TOKEN_TAG, false, ValidationRule.NOT_EMPTY)
  );

}
