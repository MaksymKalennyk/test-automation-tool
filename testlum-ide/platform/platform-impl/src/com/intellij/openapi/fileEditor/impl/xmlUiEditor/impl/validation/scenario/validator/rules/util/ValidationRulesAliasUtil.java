// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.RelationalDB;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.StorageName;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ValidationRulesAliasUtil {

  private static final Map<StorageName, String> MIGRATE_STORAGE_NAME_TO_XML_MAPPING = Map.of(
    StorageName.POSTGRES, TestlumNodeNamesBundle.message("node.postgres"),
    StorageName.MYSQL, TestlumNodeNamesBundle.message("node.mysql"),
    StorageName.ORACLE, TestlumNodeNamesBundle.message("node.oracle"),
    StorageName.REDIS, TestlumNodeNamesBundle.message("node.redis"),
    StorageName.MONGODB, TestlumNodeNamesBundle.message("node.mongo"),
    StorageName.DYNAMO, TestlumNodeNamesBundle.message("node.dynamo"),
    StorageName.CLICKHOUSE, TestlumNodeNamesBundle.message("node.clickhouse"),
    StorageName.SQLDATABASE, TestlumNodeNamesBundle.message("node.sqlDatabase")
    );

  private static final Map<RelationalDB, String> VAR_SQL_RELATIONAL_DB_TO_XML_MAPPING = Map.of(
    RelationalDB.POSTGRES, TestlumNodeNamesBundle.message("node.postgres"),
    RelationalDB.MYSQL, TestlumNodeNamesBundle.message("node.mysql"),
    RelationalDB.ORACLE, TestlumNodeNamesBundle.message("node.oracle"),
    RelationalDB.CLICKHOUSE, TestlumNodeNamesBundle.message("node.clickhouse")
  );

  public static String getCorrectIntegrationTagForMigrate(final Element migrateNode) {
    Attr nameAttr = migrateNode.getAttributeNode(TestlumAttributeNamesBundle.message("attribute.variable.name"));
    if (nameAttr == null || StringUtil.isEmpty(nameAttr.getTextContent())) {
      return TestlumNodeNamesBundle.message("node.postgres");
    }
    return extractIntegrationTypeFromMigrateNameAttr(nameAttr.getTextContent()).orElse(TestlumNodeNamesBundle.message("node.postgres"));
  }

  public static String getCorrectIntegrationTagForSqlVar(final Element sqlVarNode) {
    Attr dbTypeAttr = sqlVarNode.getAttributeNode(TestlumAttributeNamesBundle.message("attribute.migrate.dbType"));
    if (dbTypeAttr == null || StringUtil.isEmpty(dbTypeAttr.getTextContent())) {
      return TestlumNodeNamesBundle.message("node.postgres");
    }
    return extractIntegrationTypeFromSqlVarAttr(dbTypeAttr.getTextContent()).orElse(TestlumNodeNamesBundle.message("node.postgres"));
  }

  private static Optional<String> extractIntegrationTypeFromMigrateNameAttr(final String migrateNameAttr) {
    StorageName storageName = StorageName.fromValue(migrateNameAttr);
    if (storageName == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(MIGRATE_STORAGE_NAME_TO_XML_MAPPING.get(storageName));
  }

  private static Optional<String> extractIntegrationTypeFromSqlVarAttr(final String dbTypeAttr) {
    RelationalDB relationalDbType = RelationalDB.fromValue(dbTypeAttr);
    if (relationalDbType == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(VAR_SQL_RELATIONAL_DB_TO_XML_MAPPING.get(relationalDbType));
  }

}
