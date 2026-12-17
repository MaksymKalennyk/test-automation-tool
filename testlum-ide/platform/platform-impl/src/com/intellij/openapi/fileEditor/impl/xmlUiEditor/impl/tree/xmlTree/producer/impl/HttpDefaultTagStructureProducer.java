// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class HttpDefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_HTTP = """
    <http comment="Get product by id" alias="%s">
        <get endpoint="/api/v1/cart/13">
            <response code="200" file="expected_1.json"/>
        </get>
    </http>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_HTTP.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_HTTP.formatted(DEFAULT_ALIAS));
  }
}
