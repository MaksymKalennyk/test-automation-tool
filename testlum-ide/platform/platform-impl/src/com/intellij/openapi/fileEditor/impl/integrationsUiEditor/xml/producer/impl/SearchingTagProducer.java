// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.producer.impl;

import org.w3c.dom.Document;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil.addNewNode;

public class SearchingTagProducer {

  public static void produceDefaultsForNode(Node node) {
    Document document = node.getOwnerDocument();
    addNewNode(document, HOST_TAG, "localhost", node);
    addNewNode(document, PORT_TAG, "9200", node);
    addNewNode(document, SCHEME_TAG, "http", node);
    addNewNode(document, CONNECTION_TIMEOUT_TAG, "30000", node);
    addNewNode(document, SOCKET_TIMEOUT_TAG, "30000", node);
    addNewNode(document, SIGNER_TAG, "false", node);
    addNewNode(document, SERVICE_NAME_TAG, "DISABLED", node);
    addNewNode(document, REGION_TAG, "DISABLED", node);
    addNewNode(document, USERNAME_TAG, "username", node);
    addNewNode(document, PASSWORD_TAG, "password", node);
  }

}
