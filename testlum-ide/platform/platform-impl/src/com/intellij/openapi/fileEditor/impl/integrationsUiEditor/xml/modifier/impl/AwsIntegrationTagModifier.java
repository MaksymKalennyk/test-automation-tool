// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.AwsTag;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import org.w3c.dom.Document;

public class AwsIntegrationTagModifier extends AbstractIntegrationTagModifier<AwsTag> {

  public AwsIntegrationTagModifier(AwsTag integrationTagType, IntegrationsPreviewFileEditor editor) {
    super(integrationTagType, editor);
  }

}
