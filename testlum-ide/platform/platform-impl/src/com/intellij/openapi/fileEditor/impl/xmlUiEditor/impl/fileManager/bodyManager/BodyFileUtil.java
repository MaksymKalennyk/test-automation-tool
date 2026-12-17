// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.bodyManager;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.PatternMatch;
import com.intellij.util.ReflectionUtil;
import org.w3c.dom.Node;

import javax.xml.bind.annotation.XmlAttribute;
import java.lang.reflect.Field;
import java.util.List;

public class BodyFileUtil {
  private static final String BODY_TAG_NAME = "file";
  private static final String BODY_PATTERN = "body_\\d";
  private static final String BODY_FORMAT = "body_%d.json";

  public static List<Node> getNodesContainingBodyFile(Node node) {
    Tag<?> tag = node.getParentNode() == null ? TagHolder.getTags().get(node.getNodeName()) : TagHolder.tryFindTagByXmlNode(node);
    if (tag != null && isFieldContainingBodyFile(tag)) {
      return List.of(node);
    }
    return XMLUtil.getChildElements(node).stream()
      .map(BodyFileUtil::getNodesContainingBodyFile)
      .flatMap(List::stream)
      .toList();
  }

  public static String getFormattedBodyFileName(int stepNumber) {
    return String.format(BODY_FORMAT, stepNumber);
  }

  private static boolean isFieldContainingBodyFile(Tag<?> tag) {
    try {
      Field field = ReflectionUtil.findField(tag.getClazz(), String.class, BODY_TAG_NAME);
      return field.isAnnotationPresent(PatternMatch.class) &&
             field.getAnnotation(PatternMatch.class).value().startsWith(BODY_PATTERN);
    }
    catch (NoSuchFieldException e) {
      return false;
    }
  }

  public static boolean isFileAttribute(Node node) {
    Tag<?> tag = node.getParentNode() == null ? TagHolder.getTags().get(node.getNodeName()) : TagHolder.tryFindTagByXmlNode(node);
    if (tag != null) {
      try {
        Field field = ReflectionUtil.findField(tag.getClazz(), String.class, BODY_TAG_NAME);
        return field.isAnnotationPresent(XmlAttribute.class);
      }
      catch (NoSuchFieldException e) {
        return false;
      }
    }
    return false;
  }
}
