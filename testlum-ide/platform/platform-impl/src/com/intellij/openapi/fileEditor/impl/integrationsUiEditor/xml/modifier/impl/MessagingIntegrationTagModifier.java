// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.DatabaseTag;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.MessagingTag;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import org.w3c.dom.Document;

public class MessagingIntegrationTagModifier extends AbstractIntegrationTagModifier<MessagingTag> {

  public MessagingIntegrationTagModifier(MessagingTag integrationTagType, IntegrationsPreviewFileEditor editor) {
    super(integrationTagType, editor);
  }
}
