// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class SendgridDefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_SENDGRID = """
    <sendgrid comment="Get template by id" alias="%s">
        <get endpoint="/templates/v1/1">
            <response code="200" file="expected_1.json"/>
        </get>
    </sendgrid>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_SENDGRID.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_SENDGRID.formatted(DEFAULT_ALIAS));
  }
}
