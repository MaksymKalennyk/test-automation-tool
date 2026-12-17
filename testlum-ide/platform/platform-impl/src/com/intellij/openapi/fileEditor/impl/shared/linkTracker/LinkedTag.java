// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.linkTracker;

import com.intellij.psi.SmartPsiElementPointer;
import com.intellij.psi.xml.XmlTag;

import java.util.List;

/**
 * Saved the link for the tag by LinkTracker. It uses 2 main parts:
 * - {@link #pointer} - SmartPsiElementPointer of XmlTag, that tracks PSI-elements via document changes.
 * - {@link #path} - positional path from root to the node that is used when SmartPointer gets invalidated.
 */
public final class LinkedTag {

  /**
   * SmartPointer is the IntelliJ IDEA thing, so volatile for double-checking
   */
  private volatile SmartPsiElementPointer<XmlTag> pointer;
  final String lastKnownAlias;
  final String filePath;
  final List<PathSegment> path;

  public LinkedTag(SmartPsiElementPointer<XmlTag> pointer, String alias, String filePath, List<PathSegment> path) {
    this.pointer = pointer;
    this.lastKnownAlias = alias;
    this.filePath = filePath;
    this.path = path;
  }

  public XmlTag getPointerElement() {
    SmartPsiElementPointer<XmlTag> p = pointer;
    return p != null ? p.getElement() : null;
  }

  public void setPointer(SmartPsiElementPointer<XmlTag> newPointer) {
    this.pointer = newPointer;
  }

  public LinkedTag withPath(List<PathSegment> newPath) {
    return new LinkedTag(pointer, lastKnownAlias, filePath, newPath);
  }

}
