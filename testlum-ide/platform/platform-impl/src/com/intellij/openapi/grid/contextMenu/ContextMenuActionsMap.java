// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.contextMenu;

import java.util.Map;

import static com.intellij.openapi.grid.contextMenu.ContextMenuAction.*;

public class ContextMenuActionsMap {

  private ContextMenuActionsMap() {}

  private static final Map<ContextMenuAction, AbstractTableEventHandler> contextMenuActions = Map.of(
    ADD_COLUMN, new AddColumnAfterHandler(),
    REMOVE_COLUMN, new RemoveSelectedColumnHandler(),
    ADD_ROW, new AddRowAfterHandler(),
    REMOVE_ROW, new RemoveSelectedRowHandler()
  );

  public static AbstractTableEventHandler getContextMenuAction(ContextMenuAction action) {
    return contextMenuActions.get(action);
  }

}
