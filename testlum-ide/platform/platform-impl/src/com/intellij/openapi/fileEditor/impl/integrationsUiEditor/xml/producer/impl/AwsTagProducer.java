// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.producer.impl;

import org.w3c.dom.Document;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil.*;

public class AwsTagProducer {

  public static void produceDefaultsForNode(Node node) {
    Document document = node.getOwnerDocument();
    addNewNode(document, REGION_TAG, "us-east-1", node);
    addNewNode(document, ENDPOINT_TAG, "http://localhost:4566", node);
    addNewNode(document, ACCESS_KEY_TAG, "ACCESS_KEY", node);
    addNewNode(document, SECRET_ACCESS_KEY_TAG, "SECRET_KEY", node);
  }

}
