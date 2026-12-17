// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.expectedManager;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.PatternMatch;
import com.intellij.util.ReflectionUtil;
import org.w3c.dom.Node;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;

public class ExpectedFileUtil {
  private static final String EXPECTED_TAG_NAME = "file";
  private static final String EXPECTED_FILE_PATTERN = "expected_\\d+\\.json";
  private static final String EXPECTED_FILE_FORMAT = "expected_%d.json";

  public static List<Node> getNodesContainingExpectedFile(Node node) {
    Tag<?> tag = node.getParentNode() == null ? TagHolder.getTags().get(node.getNodeName()) : TagHolder.tryFindTagByContext(node);
    if (tag != null && isFieldContainingExpectedFile(tag)) {
      return List.of(node);
    }
    return XMLUtil.getChildElements(node).stream()
      .map(ExpectedFileUtil::getNodesContainingExpectedFile)
      .flatMap(List::stream)
      .toList();
  }

  public static String getFormattedExpectedFileName(int stepNumber) {
    return String.format(EXPECTED_FILE_FORMAT, stepNumber);
  }

  private static boolean isFieldContainingExpectedFile(Tag<?> tag) {
    try {
      Field f = tag.getClazz().getDeclaredField(EXPECTED_TAG_NAME);
      Field field = ReflectionUtil.findField(tag.getClazz(), String.class, EXPECTED_TAG_NAME);
      return field.isAnnotationPresent(PatternMatch.class)
             && field.getAnnotation(PatternMatch.class).value().equals(EXPECTED_FILE_PATTERN);
    }
    catch (NoSuchFieldException e) {
      return false;
    }
  }
}
