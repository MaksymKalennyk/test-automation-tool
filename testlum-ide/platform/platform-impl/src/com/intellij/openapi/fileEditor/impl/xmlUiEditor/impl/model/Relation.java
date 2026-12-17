// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model;

/**
 * Represents relation between parent tag and its child tag.
 * It's used during DnD validation by {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd.XmlTreeTransferHandler}
 * <br>
 * OPTIONAL - parent tag can contain from 0 to 1 tag of a certain type as a child
 * <br>
 * REQUIRED - parent tag must contain 1 tag of a certain type as a child
 * <br>
 * UNBOUNDED - parent tag can contain from 0 to many tags of a certain type as a child
 */
public enum Relation {
  OPTIONAL,
  REQUIRED,
  UNBOUNDED
}
