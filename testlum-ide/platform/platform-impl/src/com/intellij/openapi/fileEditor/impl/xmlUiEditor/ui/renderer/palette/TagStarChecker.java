// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.palette;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.starred.StarredItemsManagerImpl;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.tree.DefaultMutableTreeNode;
import java.util.Set;

public class TagStarChecker {

  private TagStarChecker() {
  }

  public static boolean isTagStarred(final DefaultMutableTreeNode uiTreeNode, final Tag<?> tag) {
    Set<Tag<?>> starredTags = StarredItemsManagerImpl.getInstance().readStarredItems();
    if (starredTags.isEmpty()) {
      return tag.isStarred();
    }
    String tagName = tag.getName();
    String tagHierarchy = TagUtils.getParentHierarchy(uiTreeNode);
    return ContainerUtil.exists(starredTags, starredTag -> isMatchingTag(starredTag, tagName, tagHierarchy));
  }

  private static boolean isMatchingTag(final Tag<?> starredTag, final String tagName, final String tagHierarchy) {
    return starredTag.getName().equals(tagName) &&
           starredTag.getTagHierarchyInPalette().equals(tagHierarchy);
  }
}