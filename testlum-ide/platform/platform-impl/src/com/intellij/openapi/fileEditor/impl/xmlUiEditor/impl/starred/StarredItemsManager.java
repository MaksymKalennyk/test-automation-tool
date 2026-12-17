// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.starred;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;

import java.util.Set;

public interface StarredItemsManager {

  void writeStarredItems(Set<Tag<?>> starredItems);

  Set<Tag<?>> readStarredItemsFromFile();

  Set<Tag<?>> readStarredItems();
}
