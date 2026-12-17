// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.collector;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsFileUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.TagUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.ALIAS_ATTR_NAME;

public class IntegrationFileNodesCollector {

  public static List<String> collectExactConfigAliasesFromIntegrations(UiTagSelectable tag, Document currentFileDocument, VirtualFile virtualFile) {
    List<String> result = new ArrayList<>();
    IntegrationsFileUtil.getIntegrationFiles().stream()
      .filter(path -> !path.toString().equals(virtualFile.getPath()))
      .map(IntegrationsFileUtil::getDomDocumentFromPath)
      .forEach(doc -> result.addAll(collectExactConfigAliasesFromSpecificDocument(tag, doc)));
    result.addAll(collectExactConfigAliasesFromSpecificDocument(tag, currentFileDocument));
    return result.stream().distinct().toList();
  }

  public static List<String> collectConfigAliasesFromSpecificDocument(UiTagSelectable tag, Document document) {
    return collectAllAliasesByIntegrationNode(document).entrySet().stream()
      .filter(entry -> isSameAliasGroup(tag, entry.getKey()))
      .flatMap(entry -> entry.getValue().stream())
      .collect(Collectors.toList());
  }

  private static List<String> collectExactConfigAliasesFromSpecificDocument(UiTagSelectable tag, Document document) {
    return collectAllAliasesByIntegrationNode(document).entrySet().stream()
      .filter(entry -> tag != null && Objects.equals(tag.getIntegrationXmlName(), entry.getKey().getNodeName()))
      .flatMap(entry -> entry.getValue().stream())
      .collect(Collectors.toList());
  }

  private static Map<Node, List<String>> collectAllAliasesByIntegrationNode(Document document) {
    Map<Node, List<String>> resultMap = new HashMap<>();
    List<Node> integrationNodes = Optional.ofNullable(document)
      .map(Document::getDocumentElement)
      .map(XMLUtil::getElementNodes)
      .orElse(Collections.emptyList());

    for (Node integrationNode : integrationNodes) {
      List<String> aliases = XMLUtil.getElementNodes(integrationNode).stream()
        .filter(Element.class::isInstance)
        .map(Element.class::cast)
        .filter(node -> node.hasAttribute(ALIAS_ATTR_NAME))
        .map(node -> node.getAttribute(ALIAS_ATTR_NAME))
        .collect(Collectors.toList());

      if (!aliases.isEmpty()) {
        resultMap.put(integrationNode, aliases);
      }
    }
    return resultMap;
  }

  private static boolean isSameAliasGroup(UiTagSelectable tag, Node integrationNode) {
    if (tag == null || tag.getDefaultAliasPrefix() == null || tag.getDefaultAliasPrefix().isEmpty()) {
      return false;
    }
    UiTagSelectable integrationTag = TagUtil.getTagByIntegrationNodeName(integrationNode);
    return integrationTag != null && Objects.equals(tag.getDefaultAliasPrefix(), integrationTag.getDefaultAliasPrefix());
  }
}
