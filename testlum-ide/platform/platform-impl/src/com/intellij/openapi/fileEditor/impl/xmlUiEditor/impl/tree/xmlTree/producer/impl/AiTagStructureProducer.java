// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class AiTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_AI = """
        <ai alias="%s" comment="" name="" prompt=""/>
    """;

  @Override
  public String produceDefaultTagStructure(final Element xmlNode, final Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_AI.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_AI.formatted(DEFAULT_ALIAS));
  }
}
