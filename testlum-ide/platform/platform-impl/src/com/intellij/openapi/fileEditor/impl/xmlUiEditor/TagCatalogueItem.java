// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor;

import java.awt.datatransfer.Transferable;
import java.io.Serializable;

public interface TagCatalogueItem extends Transferable, Serializable, Cloneable {

  TagCatalogueItem clone();

}
