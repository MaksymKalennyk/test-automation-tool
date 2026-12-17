// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.producer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.ApiTag;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;

public class ApiTagProducer {

  public static void produceDefaultsForNode(ApiTag tag, Node node) {
    if (tag == null || !(node instanceof Element element)) {
      return;
    }
    switch (tag) {
      case HTTP -> element.setAttribute(URL_TAG, "https://restcountries.com/v3.1");
      case GRAPHQL -> element.setAttribute(URL_TAG, "https://countries.trevorblades.com");
      case WEB_SOCKET -> element.setAttribute(URL_TAG, "wss://ws.kraken.com");
    }
  }
}
