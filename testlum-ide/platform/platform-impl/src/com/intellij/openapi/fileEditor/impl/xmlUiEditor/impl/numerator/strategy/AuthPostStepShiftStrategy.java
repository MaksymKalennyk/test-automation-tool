// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.strategy;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.integrations.IntegrationsMapHolder;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.List;

public class AuthPostStepShiftStrategy implements PostStepShiftStrategy {
  @Override
  public int getPostStepShift(Node node) {
    Node aliasAttribute = node.getAttributes().getNamedItem(TestlumAttributeNamesBundle.message("attribute.auth.alias"));
    if (aliasAttribute == null) {
      return 0;
    }
    String targetAliasName = aliasAttribute.getNodeValue();
    List<Element> apisElements = IntegrationsMapHolder.getAliasMap().get(TestlumNodeNamesBundle.message("node.integration.apis"));
    if(apisElements == null) return 1;
    for(Element apiElement : apisElements){
      if(apiElement.getAttribute(TestlumAttributeNamesBundle.message("attribute.alias")).equals(targetAliasName)){
        NodeList authIntegrationNode = apiElement.getElementsByTagName("auth");
        if(authIntegrationNode.getLength() != 0){
          Node autoLogoutAttribute = authIntegrationNode.item(0).getAttributes().getNamedItem("autoLogout");
          if(autoLogoutAttribute != null){
            if(autoLogoutAttribute.getNodeValue().equals("false")){
              return 0;
            }
          }
        }
      }
    }
    return 1;
  }
}
