// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.db.DBFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.db.DBType;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.AbstractConfigModifier;
import com.intellij.ide.projectWizard.testlumWizardSteps.xmlModifiers.XmlElementConsumer;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.List;
import java.util.Map;

import static com.intellij.ide.projectWizard.testlumWizardSteps.dto.db.DBType.*;

public class DbConfigModifier extends AbstractConfigModifier {

  private final List<XmlElementConsumer<DBFormData>> xmlCommonTagsConsumers = List.of(
    (config, node, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.enabled"), String.valueOf(config.isEnabled()), node),
    (config, node, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.alias"), config.getAlias(), node),
    (config, node, document) -> createAttribute(TestlumAttributeNamesBundle.message("attribute.truncate"), String.valueOf(config.isTruncate()), node)
  );

  private final List<XmlElementConsumer<DBFormData>> sqlTagsConsumers = List.of(
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.jdbcDriver"), config.getJdbcDriver(), node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.username"), config.getUsername(), node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.password"), config.getPassword(), node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.connectionUrl"), config.getConnectionUrl(), node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.schema"), config.getSchema(), node, document)
  );

  private final Map<DBType, List<XmlElementConsumer<DBFormData>>> xmlTypedTagsConsumers = Map.of(
    POSTGRES, sqlTagsConsumers,
    MYSQL, sqlTagsConsumers,
    ORACLE, sqlTagsConsumers,
    ABSTRACT_DB, sqlTagsConsumers,
    CLICKHOUSE, sqlTagsConsumers,
    DYNAMODB, List.of(
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.region"), config.getRegion(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.endpoint"), config.getEndpoint(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.accessKeyId"), config.getAccessKeyId(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.secretAccessKey"), config.getSecretAccessKey(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.sessionToken"), config.getSessionToken(), node, document)
    ),
    MONGODB, List.of(
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.database"), config.getDatabase(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.host"), config.getHost(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.port"), config.getPort(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.username"), config.getUsername(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.password"), config.getPassword(), node, document)
    ),
    REDIS, List.of(
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.host"), config.getHost(), node, document),
      (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.port"), config.getPort(), node, document)
      )
  );

  private final List<XmlElementConsumer<DBFormData>> hikariTagsConsumers = List.of(
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.connectionTimeout"),"45000", node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.idleTimeout"), "60000", node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.maxLifetime"),"180000", node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.maximumPoolSize"), "50", node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.minimumIdle"), "5", node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.connectionInitSql"), "SELECT 1" + (node.getNodeName().equals("oracle") ? " FROM dual" : ""), node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.connectionTestQuery"), "SELECT 1", node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.poolName"), "core-" + node.getNodeName() + "-db-pool", node, document),
    (config, node, document) -> createNode(TestlumNodeNamesBundle.message("node.autoCommit"), "true", node, document)
  );

  private static final List<DBType> sqlTypes = List.of(POSTGRES, MYSQL, ORACLE, ABSTRACT_DB);

  @Override
  public void apply(Document document, ConfigCollector configCollector) {
    configCollector.getDbConfigs().forEach(dbConfig -> {
      Node dbNode = getExistingParentNode(document, dbConfig.getType().getTagName());
      Node newNode = document.createElement(dbConfig.getType().getConfigTagName());
      dbNode.appendChild(newNode);
      xmlCommonTagsConsumers.forEach(c -> c.consume(dbConfig, newNode, document));
      xmlTypedTagsConsumers.get(dbConfig.getType()).forEach(c -> c.consume(dbConfig, newNode, document));
      if (sqlTypes.contains(dbConfig.getType())) {
        addHikariConfiguration(document, newNode, dbConfig);
      }
    });
  }

  private void addHikariConfiguration(Document document, Node databaseNode, DBFormData config) {
    Node hikariNode = createEmptyNode(TestlumNodeNamesBundle.message("node.hikari"), databaseNode, document);
    hikariTagsConsumers.forEach(c -> c.consume(config, hikariNode, document));
  }
}
