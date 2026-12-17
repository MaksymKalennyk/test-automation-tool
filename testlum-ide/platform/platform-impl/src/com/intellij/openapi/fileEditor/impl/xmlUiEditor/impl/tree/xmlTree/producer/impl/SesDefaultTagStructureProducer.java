// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class SesDefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_SES = """
    <ses comment="" alias="%s">
                 <destination></destination>
                 <source></source>
                 <message>
                     <body>
                         <html></html>
                         <text></text>
                     </body>
                     <subject></subject>
                 </message>
             </ses>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return defaultIntegrationAlias.map(newAlias -> DEFAULT_SES.formatted(defaultIntegrationAlias.get()))
      .orElse(DEFAULT_SES.formatted(DEFAULT_ALIAS));
  }
}
