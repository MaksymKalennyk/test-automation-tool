// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Attribute;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Relation;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.rendering.MinimalRequiredAmountOfFields;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import java.lang.annotation.Annotation;
import java.util.*;

public class DefaultTagStructurePopulator {

  public void populateTag(Tag<?> tag, Element xmlNode, Document document) {
    populateTagAttributes(tag, xmlNode);
    List<Tag<?>> subTags = tag.getSubTagClasses();
    Map<Class<?>, Relation> subTagRelationMap = tag.getSubTagRelationMap();

    if (subTags == null || subTags.isEmpty()) {
      return;
    }

    List<Tag<?>> requiredTags = subTags.stream()
      .filter(Tag::isRequired)
      .filter(subTag -> !subTagRelationMap.get(subTag.getClazz()).equals(Relation.UNBOUNDED))
      .toList();

    if (requiredTags.isEmpty()) {
      createChildNode(subTags.get(0), xmlNode, document);
    }
    else {
      requiredTags.forEach(subTag -> createChildNode(subTag, xmlNode, document));
    }
  }

  private void populateTagAttributes(Tag<?> tag, Element xmlNode) {
    Set<Attribute<?>> attributes = tag.getAttributes();
    if (attributes != null) {
      attributes.stream()
        .filter(Attribute::isRequired)
        .sorted(Comparator.comparing(Attribute::getName))
        .forEach(attribute -> xmlNode.setAttribute(attribute.getName(), ""));
    }
  }

  private void createChildNode(Tag<?> subTag, Element parentXmlNode, Document doc) {
    int minAmount = 1;

    if (subTag.getFieldAnnotations() != null) {
      for (Annotation annotation : subTag.getFieldAnnotations()) {
        if (annotation instanceof MinimalRequiredAmountOfFields requiredFields) {
          minAmount = requiredFields.value();
          break;
        }
      }
    }

    for (int i = 0; i < minAmount; i++) {
      Element childXmlNode = doc.createElement(subTag.getXmlTagName());
      parentXmlNode.appendChild(childXmlNode);
      populateTag(subTag, childXmlNode, doc);
    }
  }
}
