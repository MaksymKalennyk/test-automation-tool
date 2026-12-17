// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.producer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.QueueTag;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil.addNewNode;

public class QueueTagProducer {

  public static void produceDefaultsForNode(QueueTag tag, Node node) {
    Document document = node.getOwnerDocument();
    if (tag == null) {
      return;
    }
    switch (tag) {
      case KAFKA -> produceKafkaStructure(node, document);
      case RABBIT_MQ -> produceRabbitStructure(node, document);
      case SQS -> produceSqsStructure(node, document);
    }
  }

  private static void produceKafkaStructure(Node node, Document document) {
    addNewNode(document, BOOTSTRAP_ADDRESS_TAG, "localhost:9092", node);
    addNewNode(document, AUTO_OFFSET_RESET_TAG, "earliest", node);
    addNewNode(document, MAX_POLL_RECORDS_TAG, "2", node);
    addNewNode(document, MAX_POLL_INTERVAL_TAG, "1000", node);
    addNewNode(document, CLIENT_ID_TAG, "group", node);
    addNewNode(document, GROUP_ID_TAG, "group", node);
  }

  private static void produceRabbitStructure(Node node, Document document) {
    addNewNode(document, HOST_TAG, "localhost", node);
    addNewNode(document, PORT_TAG, "5672", node);
    addNewNode(document, USERNAME_TAG, "username", node);
    addNewNode(document, PASSWORD_TAG, "password", node);
    addNewNode(document, API_PORT_TAG, "15672", node);
    addNewNode(document, VIRTUAL_HOST_TAG, "/", node);
    addNewNode(document, ENABLED_METRICS_TAG, "false", node);
  }

  private static void produceSqsStructure(Node node, Document document) {
    addNewNode(document, REGION_TAG, "us-east-1", node);
    addNewNode(document, ENDPOINT_TAG, "http://localhost:4566", node);
    addNewNode(document, ACCESS_KEY_TAG, "ACCESS_KEY", node);
    addNewNode(document, SECRET_ACCESS_KEY_TAG, "SECRET_KEY", node);
  }
}
