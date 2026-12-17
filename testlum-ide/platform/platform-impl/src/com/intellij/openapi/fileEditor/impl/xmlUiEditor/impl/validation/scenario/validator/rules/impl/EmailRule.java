// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.XmlValidationRule;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public class EmailRule implements XmlValidationRule {

  private static final Pattern EMAIL_PATTERN = Pattern.compile(
    "^(?=.{2,250}@.{2,250}$)[a-zA-Z0-9]+[.]{0,1}+([a-zA-Z0-9-_+][.]{0,1})+(\\.[a-z0-9-+_]+)*+[a-zA-Z0-9]+@[a-zA-Z0-9]+[a-zA-Z0-9-]+(\\.[a-zA-Z0-9]+)*(\\.[A-Za-z]{2,})$"
  );

  @Override
  public void validate(Document doc,
                       Document normamizedDocument,
                       Map<Document, Set<Node>> invalidNodesMap,
                       Map<Node, String> errorMessageMap) {
    if (doc == null) return;
    validateSmtpRecipientEmail(doc, invalidNodesMap, errorMessageMap);
    validateSesEmails(doc, invalidNodesMap, errorMessageMap);
  }

  private void validateSmtpRecipientEmail(Document doc,
                                          Map<Document, Set<Node>> invalidNodesMap,
                                          Map<Node, String> errorMessageMap) {
    NodeList smtpNodes = doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.smtp"));
    for (int i = 0; i < smtpNodes.getLength(); i++) {
      Element smtpElement = (Element) smtpNodes.item(i);
      String recipient = smtpElement.getAttribute(TestlumAttributeNamesBundle.message("attribute.recipientEmail"));
      if (!recipient.isEmpty() && !EMAIL_PATTERN.matcher(recipient).matches()) {
        addValidationError(doc, smtpElement, invalidNodesMap, errorMessageMap,
                           "Recipient email should be a valid email");
      }
    }
  }

  private void validateSesEmails(Document doc,
                                 Map<Document, Set<Node>> invalidNodesMap,
                                 Map<Node, String> errorMessageMap) {
    NodeList sesNodes = doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.ses"));
    for (int i = 0; i < sesNodes.getLength(); i++) {
      Element sesElement = (Element) sesNodes.item(i);

      boolean hasError = false;
      String errorMessage = null;

      NodeList destinationNodes = sesElement.getElementsByTagName(TestlumNodeNamesBundle.message("node.destination"));
      for (int j = 0; j < destinationNodes.getLength(); j++) {
        Element dest = (Element) destinationNodes.item(j);
        String destEmail = dest.getTextContent().trim();
        if (!destEmail.isEmpty() && !EMAIL_PATTERN.matcher(destEmail).matches()) {
          hasError = true;
          errorMessage = "Destination email should be a valid email";
          break;
        }
      }

      NodeList sourceNodes = sesElement.getElementsByTagName(TestlumNodeNamesBundle.message("node.source"));
      for (int j = 0; j < sourceNodes.getLength(); j++) {
        Element src = (Element) sourceNodes.item(j);
        String srcEmail = src.getTextContent().trim();
        if (!srcEmail.isEmpty() && !EMAIL_PATTERN.matcher(srcEmail).matches()) {
          hasError = true;
          errorMessage = "Source email should be a valid email";
          break;
        }
      }

      if (hasError) {
        addValidationError(doc, sesElement, invalidNodesMap, errorMessageMap, errorMessage);
      }
    }
  }
}
