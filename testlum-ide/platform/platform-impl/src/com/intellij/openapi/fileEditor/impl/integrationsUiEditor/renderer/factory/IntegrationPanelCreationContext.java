// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

public record IntegrationPanelCreationContext(AbstractIntegrationRenderer<?> renderer, JBPanel<?> integrationsListPanel,
                                              UiTagSelectable integrationTag, Node integrationNode) {
}
