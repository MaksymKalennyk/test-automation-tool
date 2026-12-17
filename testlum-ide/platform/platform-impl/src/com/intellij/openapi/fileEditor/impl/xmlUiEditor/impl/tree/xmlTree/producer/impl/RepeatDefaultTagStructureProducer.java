// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class RepeatDefaultTagStructureProducer implements TagStructureProducer {

  private static final String DEFAULT_REPEAT = """
    <repeat comment="Using repeat tag to perform a repetitive task" times="1">
    </repeat>
    """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return DEFAULT_REPEAT;
  }
}
