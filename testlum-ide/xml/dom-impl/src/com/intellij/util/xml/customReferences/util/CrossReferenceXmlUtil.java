// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.*;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;

import java.util.*;

public final class CrossReferenceXmlUtil {

  public static final Set<UiTagSelectable> ALL_TAGS = Set.of(
    ApiTag.HTTP, ApiTag.GRAPHQL, ApiTag.WEB_SOCKET,
    DatabaseTag.POSTGRES, DatabaseTag.MYSQL, DatabaseTag.CLICKHOUSE, DatabaseTag.ORACLE,
    DatabaseTag.SQL_DB, DatabaseTag.DYNAMO_DB, DatabaseTag.MONGO, DatabaseTag.REDIS,
    AiTag.AI, AwsTag.S3, AwsTag.LAMBDA, MessagingTag.SES, MessagingTag.SMTP, MessagingTag.TWILIO, MessagingTag.SENDGRID,
    QueueTag.SQS, QueueTag.KAFKA, QueueTag.RABBIT_MQ, SearchingTag.ELASTIC
  );

  private static final Map<String, String> SCENARIO_TO_CONFIG = new HashMap<>();

  /*
    Migrate is excluded intentionally because it can be a part of any integration
   */
  static {
    for (UiTagSelectable tag : ALL_TAGS) {
      for (String scenarioName : tag.getScenarioTagNames()) {
        if (!TestlumNodeNamesBundle.message("node.migrate").equals(scenarioName)) {
          SCENARIO_TO_CONFIG.put(scenarioName, tag.getConfigXmlName());
        }
      }
    }
  }

  public static String getConfigXmlName(String scenarioTagName) {
    return SCENARIO_TO_CONFIG.get(scenarioTagName);
  }
}