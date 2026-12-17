// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.alias;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import org.w3c.dom.Node;

import javax.swing.text.JTextComponent;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;

public final class AliasFieldFactory {

  public JTextComponent create(Node configNode, UiTagSelectable tag) {
    Node attrNode = IntegrationsXmlUtil.getExistingAliasAttr(configNode, tag);
    JTextComponent field = new ConfigFieldBuilder()
      .createField(ALIAS_LABEL, attrNode.getTextContent())
      .requiredField()
      .build();
    field.putClientProperty(INTEGRATION_FIELD_TYPE_KEY, ALIAS_FIELD_TYPE_VALUE);
    return field;
  }

}
