// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.TagStructureProducer;
import org.w3c.dom.Element;

import java.util.Optional;

public class ScrollDefaultTagStructureProducer implements TagStructureProducer {

  private static final String SCROLL_DEFAULT_XML = """
    <scroll comment="Using scroll tag to perform a scroll" type="inner"/>
   """;

  @Override
  public String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias) {
    return SCROLL_DEFAULT_XML;
  }
}
