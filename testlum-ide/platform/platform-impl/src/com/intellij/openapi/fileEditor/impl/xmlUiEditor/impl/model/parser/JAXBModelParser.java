// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.parser;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueGroup;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.GroupItemHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Attribute;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Relation;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.relation.Choice;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.rendering.MinimalRequiredAmountOfFields;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.Number;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.starred.StarredItemsManagerImpl;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;

import javax.xml.bind.annotation.*;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.stream.Collectors;

import static com.intellij.openapi.util.text.StringUtil.decapitalize;

/**
 * @author Bohdan Shakhov
 */
public class JAXBModelParser {

  private static final List<Class<?>> CLASSES_TO_IGNORE_LIST = Arrays.asList(String.class, List.class, Integer.class, Long.class);
  private static final List<Class<?>> PARENT_CLASSES_TO_IGNORE_LIST =
    Arrays.asList(Auth.class, Repeat.class, WebRepeat.class, NativeRepeat.class);
  private static final List<Class<? extends Annotation>>
    ANNOTATIONS_TO_IGNORE_LIST = Arrays.asList(Decimal.class, Number.class, Locator.class, MaxLength.class,
                                               MinLength.class, NonEmpty.class, PatternMatch.class, MinimalRequiredAmountOfFields.class,
                                               Choice.class, ScenarioTag.class, FillWithDefaultValue.class, Dataset.class);
  private static final List<Class<?>> CLASSES_TO_IGNORE_SEE_ALSO_LIST = Arrays.asList(FullScreen.class);

  /**
   * FYI: We need this counter because of <repeat> tag.
   * Which leads to infinite recursion because it can contain itself within itself.
   * {@code MAX_RECURSION_DEPTH} is used as conditions of exit from recursion.
   * The value of this variable should be as small as possible, but at the same time be large enough for the algorithm to reach all nested
   * tags that have never been encountered before
   */
  private static final int MAX_RECURSION_DEPTH = 6;

  private static TagCatalogueItem rootNode;
  private static Set<Tag<?>> starredTags;

  public static TagCatalogueItem buildTagsRootNode() {
    if (rootNode == null) {
      Class<Scenario> scenarioClass = Scenario.class;
      Tag<Scenario> scenarioTag = new Tag<>(scenarioClass);
      starredTags = StarredItemsManagerImpl.getInstance().readStarredItemsFromFile();

      extractMetaInformationFromTag(scenarioClass, scenarioTag, null, 0);
      rootNode = scenarioTag;
    }

    starredTags = StarredItemsManagerImpl.getInstance().readStarredItemsFromFile();
    return rootNode;
  }

  private static void extractMetaInformationFromTag(final Class<?> tagClass, final Tag<?> tag, final Class<?> parentClass,
                                                    final int currentDepth) {
    tag.setParentTagClass(parentClass);
    if (currentDepth > MAX_RECURSION_DEPTH || tagClass.equals(String.class)) {
      return;
    }

    updateTagName(tagClass, tag, null);
    Set<Attribute<?>> attributes = collectAttributesFromClassHierarchy(tagClass);

    List<Tag<?>> subTags = new ArrayList<>();
    Map<Class<?>, Relation> subTagRelationMap = new HashMap<>();

    for (Field field : collectFieldsRecursively(tagClass)) {
      Annotation[] fieldAnnotations = field.getAnnotations();
      XmlElement xmlElementAnnotation = field.getAnnotation(XmlElement.class);
      XmlElements xmlElementsAnnotation = field.getAnnotation(XmlElements.class);

      if (Arrays.stream(fieldAnnotations)
        .allMatch(annotation -> ANNOTATIONS_TO_IGNORE_LIST.contains(annotation.annotationType()))) {
        processNonRequiredField(field, subTags, tagClass, currentDepth, subTagRelationMap);
      }

      if (xmlElementAnnotation != null) {
        processRequiredField(field, subTags, tagClass, currentDepth, subTagRelationMap);
      }

      if (xmlElementsAnnotation != null) {
        processXmlElements(field, subTags, tagClass, currentDepth, xmlElementsAnnotation, subTagRelationMap);
      }
    }

    tag.setAttributes(attributes);
    tag.setSubTagClasses(subTags.stream()
                           .sorted((o1, o2) -> o1.getXmlTagName() == null || o2.getXmlTagName() == null
                                               ? -1
                                               : o1.getXmlTagName().compareTo(o2.getXmlTagName()))
                           .collect(Collectors.toList()));
    tag.setSubTagRelationMap(subTagRelationMap);

    assignGroupToTag(tag);

    if (starredTags.contains(tag)) {
      tag.setStarred(true);
    }

    String tagKey = generateTagKey(tag, parentClass);
    if (TagUtils.isSwipeNativeTag(tag)) {
      tagKey = getCorrectKeyForSwipeTag(parentClass);
    }
    TagHolder.getTags().put(tagKey, tag);
  }

  private static String generateTagKey(Tag<?> tag, Class<?> parentClass) {
    String baseKey = decapitalize(tag.getClazz().getSimpleName());

    return Optional.ofNullable(TagHolder.getTags().get(baseKey))
      .filter(existingTag -> existingTag.getParentTagClass() != null)
      .filter(existingTag -> shouldUseCompositeKeyDueToTagPresence(parentClass))
      .filter(existingTag -> !existingTag.getParentTagClass().equals(parentClass))
      .map(existingTag -> baseKey + "_" + parentClass.getSimpleName())
      .orElse(baseKey);
  }

  private static String getCorrectKeyForSwipeTag(Class<?> parentClass) {
    return parentClass == Native.class ? TestlumNodeNamesBundle.message("node.swipe") :
           TestlumNodeNamesBundle.message("node.swipeNative");
  }

  private static boolean shouldUseCompositeKeyDueToTagPresence(Class<?> parentClass) {
    return !PARENT_CLASSES_TO_IGNORE_LIST.contains(parentClass);
  }

  private static List<Field> collectFieldsRecursively(Class<?> clazz) {
    if (clazz == null || clazz.equals(Object.class)) {
      return Collections.emptyList();
    }
    List<Field> fieldList = new ArrayList<>();
    Collections.addAll(fieldList, clazz.getDeclaredFields());
    fieldList.addAll(collectFieldsRecursively(clazz.getSuperclass()));
    return fieldList;
  }

  private static Set<Attribute<?>> collectAttributesFromClassHierarchy(Class<?> tagClass) {
    Set<Attribute<?>> attributes = new LinkedHashSet<>();
    Deque<Class<?>> classStack = new ArrayDeque<>();

    while (tagClass != null && !tagClass.equals(Object.class)) {
      classStack.push(tagClass);
      tagClass = tagClass.getSuperclass();
    }

    while (!classStack.isEmpty()) {
      Class<?> currentClass = classStack.pop();
      for (Field field : currentClass.getDeclaredFields()) {
        processField(field, attributes);
      }
    }

    return attributes;
  }

  private static void processField(Field field, Set<Attribute<?>> attributes) {
    XmlAttribute xmlAttributeAnnotation = field.getAnnotation(XmlAttribute.class);
    if (xmlAttributeAnnotation != null) {
      String attributeName = xmlAttributeAnnotation.name();
      boolean isAttributeRequired = xmlAttributeAnnotation.required();
      Class<?> attributeType = field.getType();

      attributes.add(new Attribute<>(attributeName, isAttributeRequired, attributeType, Arrays.stream(field.getAnnotations()).toList()));
    }
  }

  private static void processNonRequiredField(Field field, List<Tag<?>> subTags, Class<?> parentClass, int currentDepth,
                                              Map<Class<?>, Relation> subTagRelationMap) {
    Class<?> nonRequiredElementType = getTypeOrGenericType(field);
    Tag<?> nonRequiredTag = new Tag<>(nonRequiredElementType);
    nonRequiredTag.setRequired(false);
    if (field.getAnnotations().length > 0) {
      nonRequiredTag.setFieldAnnotations(field.getAnnotations());
    }
    updateXmlTagName(field, nonRequiredTag);
    updateTagName(nonRequiredElementType, nonRequiredTag, field);
    extractMetaInformationFromTag(nonRequiredElementType, nonRequiredTag, parentClass, currentDepth + 1);
    subTags.add(nonRequiredTag);
    subTagRelationMap.put(nonRequiredElementType, field.getType().isAssignableFrom(List.class)
                                                  ? Relation.UNBOUNDED : Relation.OPTIONAL);
  }

  private static void processRequiredField(Field field, List<Tag<?>> subTags, Class<?> parentClass, int currentDepth,
                                           Map<Class<?>, Relation> subTagRelationMap) {
    Class<?> requiredElementType = getTypeOrGenericType(field);
    Tag<?> requiredTag = new Tag<>(requiredElementType);
    requiredTag.setRequired(true);
    if (field.getAnnotations().length > 0) {
      requiredTag.setFieldAnnotations(field.getAnnotations());
    }
    updateXmlTagName(field, requiredTag);
    updateTagName(requiredElementType, requiredTag, field);
    extractMetaInformationFromTag(requiredElementType, requiredTag, parentClass, currentDepth + 1);
    subTags.add(requiredTag);
    subTagRelationMap.put(requiredElementType, field.getType().isAssignableFrom(List.class)
                                               ? Relation.UNBOUNDED : Relation.REQUIRED);
  }

  private static void processXmlElements(Field field,
                                         List<Tag<?>> subTags,
                                         Class<?> parentClass,
                                         int currentDepth,
                                         XmlElements xmlElementsAnnotation,
                                         Map<Class<?>, Relation> subTagRelationMap) {
    XmlElement[] xmlElementsArray = xmlElementsAnnotation.value();
    for (XmlElement xmlElement : xmlElementsArray) {
      Class<?> elementType = xmlElement.type();
      Tag<?> tagFromList = new Tag<>(elementType);
      tagFromList.setRequired(true);
      tagFromList.setXmlTagName(xmlElement.name());
      if (TagUtils.isSwipeNativeTag(tagFromList)) {
        setCorrectSwipeNodeName(parentClass, tagFromList);
      }
      updateTagName(elementType, tagFromList, field);
      extractMetaInformationFromTag(elementType, tagFromList, parentClass, currentDepth + 1);
      subTags.add(tagFromList);
      subTagRelationMap.put(elementType, Relation.UNBOUNDED);
    }
  }

  private static Class<?> getTypeOrGenericType(Field field) {
    Class<?> type = field.getType();
    if (type.isAssignableFrom(List.class)) {
      return (Class<?>)((ParameterizedType)field.getGenericType()).getActualTypeArguments()[0];
    }
    return type;
  }

  private static void updateXmlTagName(Field field, Tag<?> requiredTag) {
    if (TagUtils.isSwipeNativeTag(requiredTag)) {
      setCorrectSwipeNodeName(field.getDeclaringClass(), requiredTag);
    } else {
      String xmlName = field.isAnnotationPresent(XmlElement.class) ? field.getAnnotation(XmlElement.class).name() : field.getName();
      requiredTag.setXmlTagName(!UIFieldUtil.DEFAULT.equals(xmlName) ? xmlName : field.getName());
    }
  }

  private static void updateTagName(final Class<?> modelClass, final Tag<?> tag, final Field field) {
    XmlSeeAlso xmlSeeAlsoAnnotation = modelClass.getAnnotation(XmlSeeAlso.class);
    if (xmlSeeAlsoAnnotation != null && !CLASSES_TO_IGNORE_SEE_ALSO_LIST.contains(modelClass)) {
      return;
    }

    XmlRootElement xmlRootElement = modelClass.getAnnotation(XmlRootElement.class);
    if (xmlRootElement != null) {
      tag.setName(extractTagName(modelClass, field, tag));
      return;
    }

    XmlType xmlTypeAnnotation = modelClass.getAnnotation(XmlType.class);
    if (xmlTypeAnnotation != null) {
      tag.setName(extractTagName(modelClass, field, tag));
      return;
    }

    if (field != null) {
      tag.setName(field.getName());
    }
  }

  private static String extractTagName(final Class<?> modelClass, final Field field, final Tag<?> tag) {
    if (CLASSES_TO_IGNORE_LIST.contains(modelClass)) {
      if (field != null) {
        return field.getName();
      }
    }
    String tagName = modelClass.getSimpleName();
    if (TagUtils.isSwipeNativeTag(tag) && field != null) {
      tagName = TagUtils.getCorrectSwipeTagName(field.getDeclaringClass(), tagName);
    }
    return tagName;
  }

  private static void assignGroupToTag(final Tag<?> tag) {
    Class<? extends TagCatalogueGroup> tagCatalogueGroup = GroupItemHolder.findGroupForTag(tag);
    tag.setBelongsToGroup(tagCatalogueGroup);
  }

  private static void setCorrectSwipeNodeName(Class<?> parentClass, Tag<?> tagFromList) {
    if (parentClass == Native.class) {
      tagFromList.setXmlTagName(TestlumNodeNamesBundle.message("node.swipe"));
    } else {
      tagFromList.setXmlTagName(TestlumNodeNamesBundle.message("node.swipeNative"));
    }
  }
}
