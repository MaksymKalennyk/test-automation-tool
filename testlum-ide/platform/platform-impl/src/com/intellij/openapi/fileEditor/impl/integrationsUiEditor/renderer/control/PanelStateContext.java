// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control;

import java.util.HashSet;
import java.util.Set;

public class PanelStateContext {

  private final Set<Integer> expandedConfigPanels = new HashSet<>();
  private boolean isExpanded;

  public PanelStateContext(boolean isExpanded) {
    this.isExpanded = isExpanded;
  }

  public boolean isExpanded() {
    return isExpanded;
  }

  public void setExpanded(boolean expanded) {
    isExpanded = expanded;
  }

  public Set<Integer> getExpandedConfigPanels() {
    return expandedConfigPanels;
  }

}
