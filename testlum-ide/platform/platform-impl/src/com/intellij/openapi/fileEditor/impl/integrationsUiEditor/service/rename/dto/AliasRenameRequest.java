// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.rename.dto;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Node;

import javax.swing.text.JTextComponent;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.ALIAS_ATTR_NAME;

public record AliasRenameRequest(JTextComponent aliasField, Node configNode, UiTagSelectable uiTag, VirtualFile file, TextFieldValidator validator) {

  public String getAliasFieldText() {
    return aliasField.getText().trim();
  }

  public String getAliasAttributeFromNode() {
    Node aliasAttr = XMLUtil.getNodeAttribute(configNode, ALIAS_ATTR_NAME);
    if (aliasAttr == null || aliasAttr.getTextContent() == null) {
      return "";
    }
    return aliasAttr.getTextContent();
  }

}
