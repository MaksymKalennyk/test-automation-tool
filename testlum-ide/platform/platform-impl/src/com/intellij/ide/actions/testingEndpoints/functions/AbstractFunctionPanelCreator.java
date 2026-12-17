// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.actions.testingEndpoints.functions;

import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;

import java.awt.BorderLayout;

public abstract class AbstractFunctionPanelCreator {

  public JBPanel<?> createMainPanel() {
    JBPanel<?> panel = new JBPanel<>(new BorderLayout());
    panel.setBorder(JBUI.Borders.empty(10));

    panel.add(new JBLabel(getFunctionLabel()), BorderLayout.NORTH);

    JBPanel<?> centerPanel = createContentPanel();
    centerPanel.setBorder(JBUI.Borders.emptyTop(15));
    panel.add(centerPanel, BorderLayout.CENTER);

    JBPanel<?> southPanel = createSouthPanel();
    panel.add(southPanel, BorderLayout.SOUTH);

    return panel;
  }

  public abstract JBPanel<?> createContentPanel();

  public abstract String getFunctionLabel();

  public abstract JBPanel<?> createSouthPanel();
}
