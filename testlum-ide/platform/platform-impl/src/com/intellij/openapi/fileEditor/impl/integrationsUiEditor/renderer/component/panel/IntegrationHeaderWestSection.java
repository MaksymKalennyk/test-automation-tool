// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.panel;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.alias.AliasFieldBuilder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.alias.AliasFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiPanelCreator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.shared.util.UiUtil.checkSystemFont;
import static com.intellij.openapi.fileEditor.impl.shared.util.UiUtil.createFixedSizeWrapperForField;

public final class IntegrationHeaderWestSection extends JBPanel<IntegrationHeaderWestSection> {

  public IntegrationHeaderWestSection(Node configNode, IntegrationHeaderDependencies dependencies) {
    AliasFieldBuilder aliasFieldBuilder = new AliasFieldBuilder(ActiveProjectHolder.getActiveProject());
    JBPanel<?> enableBox = UiPanelCreator.createEnabledCellPanel(configNode, dependencies.fileEditor());
    JTextComponent aliasField = aliasFieldBuilder.build(
      new AliasFieldContext(configNode, dependencies));
    setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
    setOpaque(false);
    add(createSwitchWrapper(enableBox));
    add(Box.createRigidArea(new Dimension(10, 0)));
    int height = 50;
    if (checkSystemFont()) {
      height += 10;
    }
    add(createFixedSizeWrapperForField(aliasField, 350, height, UiPanelCreator.CONFIG_SUBPANEL_COLOR));
    add(Box.createHorizontalGlue());
  }

  private JBPanel<?> createSwitchWrapper(final JBPanel<?> enableBox) {
    JBPanel<?> switchWrapper = new JBPanel<>(new BorderLayout()) {
      @Override
      public Dimension getMaximumSize() {
        return new Dimension(getPreferredSize().width, 50);
      }
    };
    switchWrapper.setOpaque(false);
    switchWrapper.add(enableBox, BorderLayout.CENTER);
    switchWrapper.setAlignmentY(CENTER_ALIGNMENT);
    return switchWrapper;
  }

}
