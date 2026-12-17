// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class LambdaDefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_LAMBDA = """
    <lambda comment="Invoke python function" alias="%s" functionName="hello-world-python">
       <body>
           <from file="body_1.json"/>
       </body>
       <response file="expected_1.json">
           <header name="X-Amz-Executed-Version" data="$LATEST"/>
       </response>
    </lambda>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_LAMBDA.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_LAMBDA.formatted(DEFAULT_ALIAS));
  }
}
