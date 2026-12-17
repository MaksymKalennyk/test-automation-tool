// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;

import java.awt.datatransfer.DataFlavor;

/**
 * Represents support for DnD (Drag and Drop) operations
 * for any instance of Tag
 *
 * @see Tag
 * @see XmlTreeTransferHandler
 */
public class TagDataFlavor extends DataFlavor {
  private static final DataFlavor instance = new TagDataFlavor();

  private TagDataFlavor() {
    super(Tag.class, "Tag");
  }

  public static DataFlavor getInstance() {
    return instance;
  }
}