// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class SmtpTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_SMTP = """
      <smtp alias="%s" comment="" recipientEmail="">
          <subject></subject>
          <text></text>
      </smtp>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_SMTP.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_SMTP.formatted(DEFAULT_ALIAS));
  }
}
