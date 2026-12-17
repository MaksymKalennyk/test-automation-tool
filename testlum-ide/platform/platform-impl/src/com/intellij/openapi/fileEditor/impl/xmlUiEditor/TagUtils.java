// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Attribute;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.XmlTreeConfig;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Native;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.NativeRepeat;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.SwipeNative;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;

import javax.swing.tree.DefaultMutableTreeNode;
import java.lang.annotation.Annotation;
import java.util.*;

public class TagUtils {

  private static final String SWIPE_FOR_REPEAT_TAG_NAME = TestlumComponentNamesBundle.message("tag.native.swipe.repeat");
  private static final String SWIPE_TAG_NAME = TestlumComponentNamesBundle.message("tag.native.swipe");

  /**
   * This method checks a condition for annotations presence and value of the isDeletable condition.
   * If annotation is not present than it will return true and second condition will not be processed.
   * If annotation is present (condition is false) then condition will be checked based on boolean rules
   * (false || true -> true)
   *
   * @param clazz is class that is used for rendering tag
   * @return true if class is deletable otherwise false
   */
  public static boolean isDeletableBaseClassForTag(Class<?> clazz) {
    return !clazz.isAnnotationPresent(XmlTreeConfig.class) || clazz.getAnnotation(XmlTreeConfig.class).isDeletable();
  }

  public static boolean areChildrenHidden(Class<?> clazz) {
    return clazz.isAnnotationPresent(XmlTreeConfig.class) && !clazz.getAnnotation(XmlTreeConfig.class).showChildren();
  }

  public static List<String> getSortedSubTags(Tag<?> tag) {
    return tag.getSubTagClasses().stream()
      .sorted(Comparator.comparing(Tag::getXmlTagName))
      .map(Tag::getXmlTagName)
      .toList();
  }

  public static List<Annotation> getAttributeAnnotations(Tag<?> tag, String attributeName){
    Optional<Attribute<?>> attribute = tag.getAttributes().stream()
      .filter(a -> a.getName().equalsIgnoreCase(attributeName))
      .findFirst();
    if(attribute.isPresent()){
      return attribute.get().getAnnotations();
    }
    return List.of();
  }

  public static String getParentHierarchy(DefaultMutableTreeNode uiTreeNode){
    StringBuilder hierarchy = new StringBuilder();
    while (uiTreeNode.getParent() != null) {
      uiTreeNode = (DefaultMutableTreeNode)uiTreeNode.getParent();
      Tag<?> tag = (Tag<?>)uiTreeNode.getUserObject();
      if (tag != null) {
        hierarchy.append(tag.getName()).append(" ");
      }
    }
    return hierarchy.toString();
  }

  public static String getParentHierarchyWithIndices(DefaultMutableTreeNode uiTreeNode){
    return getParentHierarchyWithIndices(uiTreeNode, null);
  }

  public static String getParentHierarchyWithIndices(DefaultMutableTreeNode uiTreeNode, DefaultMutableTreeNode untilNode){
    StringBuilder hierarchy = new StringBuilder();
    DefaultMutableTreeNode childNode;
    while (uiTreeNode.getParent() != null && uiTreeNode.getParent() != untilNode) {
      childNode = uiTreeNode;
      uiTreeNode = (DefaultMutableTreeNode)uiTreeNode.getParent();
      Tag<?> tag = (Tag<?>)uiTreeNode.getUserObject();
      if (tag != null) {
        hierarchy.append(tag.getName()).append("[").append(uiTreeNode.getIndex(childNode)).append("]");
      }
    }
    return hierarchy.toString();
  }

  public static boolean isSwipeNativeTag(Tag<?> nodeTag) {
    return nodeTag.getClazz() == SwipeNative.class;
  }

  public static Tag<?> getCorrectSwipeTag(Tag<?> parentTag) {
    Tag<?> nodeTag;
    if (parentTag.getClazz() == NativeRepeat.class) {
      nodeTag = TagHolder.getTags().get(TestlumNodeNamesBundle.message("node.swipeNative"));
    } else {
      nodeTag = TagHolder.getTags().get(TestlumNodeNamesBundle.message("node.swipe"));
    }
    return nodeTag;
  }

  public static String getCorrectSwipeTagName(Tag<?> tag) {
    String tagName;
    if ("swipe".equals(tag.getXmlTagName())) {
      tagName = SWIPE_TAG_NAME;
    } else {
      tagName = SWIPE_FOR_REPEAT_TAG_NAME;
    }
    return tagName;
  }

  public static String getCorrectSwipeTagName(final Class<?> fieldClass, final String tagName) {
    if (NativeRepeat.class == fieldClass) {
      return SWIPE_FOR_REPEAT_TAG_NAME;
    } else if (Native.class == fieldClass) {
      return SWIPE_TAG_NAME;
    }
    return tagName;
  }
}
