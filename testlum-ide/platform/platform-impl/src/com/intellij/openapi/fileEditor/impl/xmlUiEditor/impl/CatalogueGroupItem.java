// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.parser.JAXBModelParser;

public abstract class CatalogueGroupItem {

  private final TagCatalogueItem rootNode;

  protected CatalogueGroupItem() {
    this.rootNode = buildTagsRootNode();
  }

  private static TagCatalogueItem buildTagsRootNode() {
    JAXBModelParser jaxbModelParser = new JAXBModelParser();
    return jaxbModelParser.buildTagsRootNode();
  }

  protected TagCatalogueItem getTagsRootNodeClone() {
    return rootNode.clone();
  }

  protected abstract TagCatalogueItem constructTagsRootNode();
}
