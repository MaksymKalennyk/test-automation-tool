// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class DbDefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_DATABASE = """
    <%s comment="Get all user's from system" alias="%s" file="expected_1.json">
            <query>SELECT * FROM t_user</query>
    </%s>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    String tagName = xmlNode.getTagName();
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_DATABASE.formatted(tagName, newAlias, tagName))
      .orElseGet(() -> DEFAULT_DATABASE.formatted(tagName, DEFAULT_ALIAS, tagName));
  }
}
