// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util;

import com.intellij.openapi.fileEditor.impl.shared.dnd.ReorderListener;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigurationsListPanel;

import java.awt.*;
import java.util.function.Consumer;

public class ListenerUtil {

  public static void setMouseReorderListener(ConfigurationsListPanel allIntegrationsCentralPanel,
                                             ConfigRoundedPanel generalIntegrationWrapperPanel,
                                             Consumer<Component> switchNodesConsumer) {
    ReorderListener reorderListener = new ReorderListener(generalIntegrationWrapperPanel, allIntegrationsCentralPanel, switchNodesConsumer);
    generalIntegrationWrapperPanel.addMouseListener(reorderListener);
    generalIntegrationWrapperPanel.addMouseMotionListener(reorderListener);
  }

}
