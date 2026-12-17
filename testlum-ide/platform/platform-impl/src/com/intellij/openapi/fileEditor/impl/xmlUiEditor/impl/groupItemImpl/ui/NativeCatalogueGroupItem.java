// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.ui;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueGroup;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.parser.JAXBModelParser;

public class NativeCatalogueGroupItem implements TagCatalogueGroup {
  private TagCatalogueItem items;

  public NativeCatalogueGroupItem() {
    items = (TagCatalogueItem)((Tag)JAXBModelParser.buildTagsRootNode()).getSubTagClasses().stream()
      .filter(tag -> ((Tag)tag).getName().equals(getTabName()))
      .findFirst()
      .orElseThrow();
  }

  @Override
  public TagCatalogueItem getRootTreeNode() {
    return items;
  }

  @Override
  public String getTabName() {
    return "Native";
  }
}
