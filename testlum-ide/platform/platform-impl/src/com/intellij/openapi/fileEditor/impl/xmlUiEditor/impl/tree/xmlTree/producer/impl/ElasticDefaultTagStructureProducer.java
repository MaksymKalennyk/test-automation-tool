// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class ElasticDefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_ELASTIC = """
    <elasticsearch comment="Execute elasticsearch command post" alias="%s">
         <post endpoint="/news/_doc/1">
             <header name="content-type" data="application/json"/>
             <response code="200" file="expected_2.json">
                 <header name="content-length" data="152"/>
             </response>
         </post>
    </elasticsearch>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_ELASTIC.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_ELASTIC.formatted(DEFAULT_ALIAS));
  }
}
