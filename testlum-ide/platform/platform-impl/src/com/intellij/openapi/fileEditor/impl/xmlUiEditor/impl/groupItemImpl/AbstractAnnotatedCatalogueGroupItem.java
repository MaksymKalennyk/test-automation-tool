// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueGroup;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.PaletteTab;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.TabConfig;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.parser.JAXBModelParser;
import com.intellij.util.containers.ContainerUtil;

import java.util.List;

public abstract class AbstractAnnotatedCatalogueGroupItem implements TagCatalogueGroup {
  private final TagCatalogueItem items;

  protected AbstractAnnotatedCatalogueGroupItem() { this.items = buildItems(); }

  protected abstract PaletteTab tab();

  @Override public final TagCatalogueItem getRootTreeNode() {
    return items;
  }

  @Override public String getTabName() {
    return humanize(tab());
  }

  protected TagCatalogueItem buildItems() {
    Tag root = (Tag) JAXBModelParser.buildTagsRootNode();
    Tag container = new Tag();

    @SuppressWarnings("rawtypes")
    List matched = ContainerUtil.filter(root.getSubTagClasses(), o -> {
      Tag t = (Tag) o;
      TabConfig ann = (TabConfig) t.getClazz().getAnnotation(TabConfig.class);
      return ann != null && ann.value() == tab();
    });

    if (matched.size() == 1) {
      Tag single = (Tag) matched.get(0);
      if (single.getSubTagClasses() != null && !single.getSubTagClasses().isEmpty()) {
        container.setSubTagClasses(single.getSubTagClasses());
        return container;
      }
    }

    container.setSubTagClasses(matched);
    return container;
  }

  protected String humanize(PaletteTab t) {
    String s = t.name().toLowerCase().replace('_', ' ');
    return Character.toUpperCase(s.charAt(0)) + s.substring(1);
  }
}