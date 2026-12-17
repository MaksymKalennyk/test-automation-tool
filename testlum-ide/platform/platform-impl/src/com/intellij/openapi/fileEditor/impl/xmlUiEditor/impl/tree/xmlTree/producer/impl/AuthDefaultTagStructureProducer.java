// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class AuthDefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_AUTH = """
    <auth apiAlias="%s" comment="Perform user authorization" credentials="secret.json" loginEndpoint="/api/v1/login">
    </auth>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_AUTH.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_AUTH.formatted(DEFAULT_ALIAS));
  }
}
