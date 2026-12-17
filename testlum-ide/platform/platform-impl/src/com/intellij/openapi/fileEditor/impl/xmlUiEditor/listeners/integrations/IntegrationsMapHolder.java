// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.integrations;

import org.w3c.dom.Element;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IntegrationsMapHolder {

  private static final Map<String, List<Element>> integrationsParentNodeNameToChildNodes = new HashMap<>();

  public static void put(String parentNodeName, List<Element> childNodes) {
    integrationsParentNodeNameToChildNodes.put(parentNodeName, childNodes);
  }

  public static Map<String, List<Element>> getAliasMap() {
    return Collections.unmodifiableMap(integrationsParentNodeNameToChildNodes);
  }

  public static void clearIntegrationsMap(){
    integrationsParentNodeNameToChildNodes.clear();
  }
}
