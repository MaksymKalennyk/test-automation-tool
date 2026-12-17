// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.util.xml.scenario;

import com.intellij.testlum.impl.TestlumNodeNamesBundle;

import java.util.List;

public final class AliasRelatedXmlUtil {

  private static final List<String> SCENARIO_TAGS_WITH_ALIAS = List.of(
    TestlumNodeNamesBundle.message("node.ai"),
    TestlumNodeNamesBundle.message("node.clickhouse"),
    TestlumNodeNamesBundle.message("node.dynamo"),
    TestlumNodeNamesBundle.message("node.elasticsearch"),
    TestlumNodeNamesBundle.message("node.graphql"),
    TestlumNodeNamesBundle.message("node.http"),
    TestlumNodeNamesBundle.message("node.kafka"),
    TestlumNodeNamesBundle.message("node.lambda"),
    TestlumNodeNamesBundle.message("node.postgres"),
    TestlumNodeNamesBundle.message("node.mongo"),
    TestlumNodeNamesBundle.message("node.mysql"),
    TestlumNodeNamesBundle.message("node.oracle"),
    TestlumNodeNamesBundle.message("node.postgres"),
    TestlumNodeNamesBundle.message("node.rabbit"),
    TestlumNodeNamesBundle.message("node.redis"),
    TestlumNodeNamesBundle.message("node.s3"),
    TestlumNodeNamesBundle.message("node.ses"),
    TestlumNodeNamesBundle.message("node.smtp"),
    TestlumNodeNamesBundle.message("node.sendgrid"),
    TestlumNodeNamesBundle.message("node.sqlDatabase"),
    TestlumNodeNamesBundle.message("node.sqs"),
    TestlumNodeNamesBundle.message("node.twilio"),
    TestlumNodeNamesBundle.message("node.websocket"),
    TestlumNodeNamesBundle.message("node.var.sql"),
    TestlumNodeNamesBundle.message("node.migrate")
  );

  public static List<String> getScenarioTagsWithAliasList() {
    return SCENARIO_TAGS_WITH_ALIAS;
  }

}
