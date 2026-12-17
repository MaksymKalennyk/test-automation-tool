// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class OrderedXmlInserter {

  private final XmlTagOrderStrategy strategy;

  public OrderedXmlInserter(UiTagSelectable tag) {
    this.strategy = tag.getStrategy();
  }

  public OrderedXmlInserter(XmlTagOrderStrategy strategy) {
    this.strategy = strategy;
  }

  public void insert(Node parent, Element newChild) {
    String newTagName = getLocalName(newChild);
    int newWeight = strategy.getWeight(newTagName);

    NodeList children = parent.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node current = children.item(i);
      if (current.getNodeType() == Node.ELEMENT_NODE) {
        String currentTagName = getLocalName((Element) current);
        int currentWeight = strategy.getWeight(currentTagName);
        if (currentWeight > newWeight) {
          parent.insertBefore(newChild, current);
          return;
        }
      }
    }
    parent.appendChild(newChild);
  }

  private String getLocalName(Element element) {
    String localName = element.getLocalName();
    if (localName != null) {
      return localName;
    }

    String tagName = element.getTagName();
    int colon = tagName.indexOf(':');
    return colon > 0 ? tagName.substring(colon + 1) : tagName;
  }

}
