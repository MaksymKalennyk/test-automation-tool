// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.AuthType;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.ApiTag;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public class ApiIntegrationTagModifier extends AbstractIntegrationTagModifier<ApiTag> {

  public ApiIntegrationTagModifier(ApiTag integrationTagType, IntegrationsPreviewFileEditor editor) {
    super(integrationTagType, editor);
  }

  public static void processAuthCheckboxChangingForNode(boolean newCheckboxState, Node configNode) {
    Node authNode = XMLUtil.findNodeByName("auth", configNode, false);
    if (authNode != null && !newCheckboxState) {
      XMLUtil.removeNodeFromParent(authNode);
    } else if (authNode == null && newCheckboxState) {
      createAuthNode(configNode);
    }
  }

  public static Node createAuthNode(Node configNode) {
    Element authNode = configNode.getOwnerDocument().createElement("auth");
    authNode.setAttribute("authStrategy", AuthType.BASIC.getTagName());
    configNode.appendChild(authNode);
    return authNode;
  }
}
