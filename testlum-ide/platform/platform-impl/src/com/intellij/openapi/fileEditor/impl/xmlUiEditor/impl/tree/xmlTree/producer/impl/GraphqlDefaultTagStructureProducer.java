// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class GraphqlDefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_GRAPH_QL = """
    <graphql comment="Check ability to get list of all books with GET method" alias="%s">
        <get endpoint="/graphql">
            <response code="200" file="expected_2.json"/>
            <param name="query" data="{ getAllBooks { id author title number } }"/>
        </get>
    </graphql>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_GRAPH_QL.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_GRAPH_QL.formatted(DEFAULT_ALIAS));
  }
}
