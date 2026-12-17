// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class S3DefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_S3 = """
        <s3 alias="%s" comment="">
        </s3>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_S3.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_S3.formatted(DEFAULT_ALIAS));
  }
}
