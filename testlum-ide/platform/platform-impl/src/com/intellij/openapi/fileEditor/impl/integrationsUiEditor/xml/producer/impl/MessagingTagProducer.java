// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.producer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.MessagingTag;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil.addNewNode;

public class MessagingTagProducer {

  public static void produceDefaultsForNode(MessagingTag tag, Node node) {
    Document document = node.getOwnerDocument();
    if (tag == null) {
      return;
    }
    switch (tag) {
      case SENDGRID -> produceSendGridStructure(node, document);
      case SES -> produceSesStructure(node, document);
      case SMTP -> produceSmtpStructure(node, document);
      case TWILIO -> produceTwilioStructure(node, document);
    }
  }

  private static void produceSendGridStructure(Node node, Document document) {
    addNewNode(document, API_KEY_TAG, "API_KEY", node);
  }

  private static void produceSesStructure(Node node, Document document) {
    addNewNode(document, REGION_TAG, "us-east-1", node);
    addNewNode(document, ENDPOINT_TAG, "http://localhost:4566", node);
    addNewNode(document, ACCESS_KEY_TAG, "ACCESS_KEY", node);
    addNewNode(document, SECRET_ACCESS_KEY_TAG, "SECRET_KEY", node);
  }

  private static void produceSmtpStructure(Node node, Document document) {
    addNewNode(document, HOST_TAG, "smtp.gmail.com", node);
    addNewNode(document, PORT_TAG, "587", node);
    addNewNode(document, USERNAME_TAG, "username", node);
    addNewNode(document, PASSWORD_TAG, "password", node);
    addNewNode(document, SMTP_AUTH_TAG, "false", node);
    addNewNode(document, SMTP_STARTTLS_TAG, "false", node);
  }

  private static void produceTwilioStructure(Node node, Document document) {
    addNewNode(document, ACCOUNT_SID_TAG, "ACCOUNT", node);
    addNewNode(document, AUTH_TOKEN_TAG, "TOKEN", node);
    addNewNode(document, TWILIO_NUMBER_TAG, "NUMBER", node);
  }

}
