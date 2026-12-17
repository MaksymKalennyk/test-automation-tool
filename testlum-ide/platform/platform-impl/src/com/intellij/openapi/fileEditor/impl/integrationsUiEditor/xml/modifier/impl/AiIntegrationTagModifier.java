// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.AiTag;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;

public class AiIntegrationTagModifier extends AbstractIntegrationTagModifier<AiTag> {

  public AiIntegrationTagModifier(final AiTag integrationTagType, final IntegrationsPreviewFileEditor editor) {
    super(integrationTagType, editor);
  }
}
