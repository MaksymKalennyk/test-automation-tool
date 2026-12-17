package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueGroup;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd.TagDataFlavor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;
import java.lang.annotation.Annotation;
import java.util.*;

public class Tag<T> implements TagCatalogueItem {
  private static final long serialVersionUID = 4618134670234L;

  private String name;
  private String xmlTagName;
  private Class<T> clazz;
  private Class<?> parentTagClass;
  private boolean isRequired;
  private List<Tag<?>> subTagClasses;
  private String tagHierarchyInPalette;
  private Set<Attribute<?>> attributes;
  private Map<Class<?>, Relation> subTagRelationMap;
  private Annotation[] fieldAnnotations;
  private Icon smallIcon;
  private String iconPath;
  private boolean isStarred;
  private Class<? extends TagCatalogueGroup> belongsToGroup;

  public Tag() {
  }

  public Tag(final Class<T> clazz) {
    this.clazz = clazz;
  }

  public Tag(final String name, final Class<T> clazz, Class<?> parentTagClass, final boolean isRequired, final List<Tag<?>> subTagClasses,
             final String tagHierarchyInPalette, final Set<Attribute<?>> attributes) {
    this.name = name;
    this.clazz = clazz;
    this.parentTagClass = parentTagClass;
    this.isRequired = isRequired;
    this.subTagClasses = subTagClasses;
    this.tagHierarchyInPalette = tagHierarchyInPalette;
    this.attributes = attributes;
  }

  @Override
  public TagCatalogueItem clone() {
    TagCatalogueItem item;
    try {
      item = (TagCatalogueItem)super.clone();
    }
    catch (CloneNotSupportedException e) {
      throw new RuntimeException(e.getMessage());
    }
    return item;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getXmlTagName() {
    return xmlTagName;
  }

  public void setXmlTagName(String xmlTagName) {
    this.xmlTagName = xmlTagName;
  }

  public Class<T> getClazz() {
    return clazz;
  }

  public void setClazz(Class<T> clazz) {
    this.clazz = clazz;
  }

  public boolean isRequired() {
    return isRequired;
  }

  public void setRequired(boolean required) {
    isRequired = required;
  }

  public List<Tag<?>> getSubTagClasses() {
    return subTagClasses;
  }

  public void setSubTagClasses(List<Tag<?>> subTagClasses) {
    this.subTagClasses = subTagClasses;
  }

  public Set<Attribute<?>> getAttributes() {
    return attributes;
  }

  public void setAttributes(Set<Attribute<?>> attributes) {
    this.attributes = attributes;
  }

  public String getIconPath() {
    return iconPath;
  }

  public void setIconPath(String iconPath) {
    this.iconPath = iconPath;
  }

  public Class<?> getParentTagClass() {
    return parentTagClass;
  }

  public void setParentTagClass(Class<?> parentTagClass) {
    this.parentTagClass = parentTagClass;
  }

  public void setBelongsToGroup(Class<? extends TagCatalogueGroup> belongsToGroup) {
    this.belongsToGroup = belongsToGroup;
  }

  public Class<? extends TagCatalogueGroup> getBelongsToGroup() {
    return belongsToGroup;
  }

  public boolean isStarred() {
    return isStarred;
  }

  public void setStarred(boolean starred) {
    isStarred = starred;
  }

  public Annotation[] getFieldAnnotations() {
    return fieldAnnotations;
  }

  public void setFieldAnnotations(Annotation[] fieldAnnotations) {
    this.fieldAnnotations = fieldAnnotations;
  }

  public Map<Class<?>, Relation> getSubTagRelationMap() {
    return subTagRelationMap;
  }

  public void setSubTagRelationMap(Map<Class<?>, Relation> subTagRelationMap) {
    this.subTagRelationMap = subTagRelationMap;
  }

  public String getTagHierarchyInPalette() {
    return tagHierarchyInPalette;
  }

  public void setTagHierarchyInPalette(String tagHierarchyInPalette) {
    this.tagHierarchyInPalette = tagHierarchyInPalette;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Tag<?> tag = (Tag<?>)o;
    return Objects.equals(name, tag.name) &&
           Objects.equals(xmlTagName, tag.xmlTagName) &&
           Objects.equals(clazz, tag.clazz) &&
           Objects.equals(parentTagClass, tag.parentTagClass) &&
           Objects.equals(subTagClasses, tag.subTagClasses) &&
           Objects.equals(attributes, tag.attributes) &&
           Objects.equals(belongsToGroup, tag.belongsToGroup);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(clazz);
  }

  private @Nullable String getTagText() {
    if (this.name != null) {
      String firstLetter = this.name.substring(0, 1);
      String upperCase = firstLetter.toUpperCase(Locale.ROOT);
      String startedWithUpperCase = upperCase + this.name.substring(1);
      return startedWithUpperCase.replaceAll("(?<!^)(?=[A-Z])", " ");
    }
    return null;
  }

  @Override
  public DataFlavor[] getTransferDataFlavors() {
    return new DataFlavor[] {TagDataFlavor.getInstance()};
  }

  @Override
  public boolean isDataFlavorSupported(DataFlavor flavor) {
    return flavor.getRepresentationClass().equals(this.getClass());
  }

  @NotNull
  @Override
  public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException, IOException {
    return this;
  }

  public boolean isTerminalTag() {
    return subTagClasses == null && attributes == null;
  }
}
