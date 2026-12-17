// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.alias;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.panel.IntegrationHeaderDependencies;
import org.w3c.dom.Node;

public record AliasFieldContext(Node configNode, IntegrationHeaderDependencies dependencies) {
}
