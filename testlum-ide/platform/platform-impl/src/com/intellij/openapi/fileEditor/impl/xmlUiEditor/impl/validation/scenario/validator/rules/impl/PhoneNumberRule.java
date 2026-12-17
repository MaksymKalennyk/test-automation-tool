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

public class PhoneNumberRule implements XmlValidationRule {

  private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+[1-9]\\d{7,14}$");

  @Override
  public void validate(Document doc,
                       Document normamizedDocument,
                       Map<Document, Set<Node>> invalidNodesMap,
                       Map<Node, String> errorMessageMap) {
    if (doc == null) return;

    NodeList twilioNodes = doc.getElementsByTagName(TestlumNodeNamesBundle.message("node.twilio"));
    for (int i = 0; i < twilioNodes.getLength(); i++) {
      Element twilioElement = (Element) twilioNodes.item(i);
      String phone = twilioElement.getAttribute(TestlumAttributeNamesBundle.message("attribute.destinationPhoneNumber"));
      if (!phone.isEmpty() && !PHONE_PATTERN.matcher(phone).matches()) {
        addValidationError(doc, twilioElement, invalidNodesMap, errorMessageMap,
                           "Phone number should be in international format");
      }
    }
  }
}
