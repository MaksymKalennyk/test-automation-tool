// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class RabbitDefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_RABBIT = """
    <rabbit comment="" alias="%s">
    
    </rabbit>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_RABBIT.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_RABBIT.formatted(DEFAULT_ALIAS));
  }
}
