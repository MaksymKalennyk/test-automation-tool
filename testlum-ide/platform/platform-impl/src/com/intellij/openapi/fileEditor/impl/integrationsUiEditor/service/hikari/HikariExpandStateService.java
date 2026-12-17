// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.hikari;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import org.w3c.dom.Node;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service(Service.Level.PROJECT)
public final class HikariExpandStateService {

  private static final List<String> integrationsWithHikari = List.of("postgres", "mysql", "oracle", "sqldb");

  private final Map<String, Boolean> nodeKeyToExpandedState = new HashMap<>();

  public void setExpandedState(final Node nodeKey, final boolean expanded, final String envFolderName) {
    String keyToStore = computeHikariKey(nodeKey, envFolderName);
    nodeKeyToExpandedState.put(keyToStore, expanded);
  }

  public boolean getExpandedState(final Node nodeKey, final String envFolderName) {
    String keyToLookUp = computeHikariKey(nodeKey, envFolderName);
    return nodeKeyToExpandedState.getOrDefault(keyToLookUp, true);
  }

  /**
   *  The removal rule is that we filter integrations in Map that starts with our key (without custom slash and index of node)
   * <pre>
   * {@code
   * Keyset -> <K> = "postgres/0"; <K> = "postgres/1"
   * NodeKey = "postgres"
   * }
   * </pre
   */
  public void removeExpandedStateForParticularIntegrationGroup(final UiTagSelectable uiTag, final String envFolderName) {
    String xmlIntegrationName = uiTag.getConfigXmlName();
    if (!checkIfIntegrationHasHikari(xmlIntegrationName)) {
      return;
    }
    nodeKeyToExpandedState.entrySet().removeIf(entry ->
                                                 entry.getKey().startsWith(createKeyBeginning(envFolderName, xmlIntegrationName)));
  }

  public void removeExpandedStateForParticularIntegrationInGroup(final Node integrationNode, final String envFolderName) {
    String keyToLookup = computeHikariKey(integrationNode, envFolderName);
    if (!checkIfIntegrationHasHikari(keyToLookup)) {
      return;
    }
    nodeKeyToExpandedState.entrySet().removeIf(entry -> entry.getKey().equals(keyToLookup));
  }

  public void clearStateForParticularFolder(final String envFolderName) {
    nodeKeyToExpandedState.entrySet().removeIf(entry -> entry.getKey().split("/")[0].equals(envFolderName));
  }

  private boolean checkIfIntegrationHasHikari(final String nodeKey) {
    return integrationsWithHikari.stream().anyMatch(integration -> nodeKey.contains(integration));
  }

  private String computeHikariKey(final Node configNode, final String envFolderName) {
    String alias = "";
    if (configNode.getAttributes() != null) {
      Node aliasNode = configNode.getAttributes().getNamedItem(TestlumAttributeNamesBundle.message("attribute.alias"));
      if (aliasNode != null) {
        alias = aliasNode.getTextContent();
      }
    }
    return createKeyBeginning(envFolderName, configNode.getNodeName()) + "/" + alias;
  }

  private String createKeyBeginning(String envFolderName, String nodeName) {
    return envFolderName + "/" + nodeName;
  }
}