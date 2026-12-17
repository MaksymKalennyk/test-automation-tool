// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index;

import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiManager;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.util.indexing.FileBasedIndex;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;

import java.util.ArrayList;
import java.util.List;

public final class XmlDeclarationIndexUtil {

  private XmlDeclarationIndexUtil() {}

  public static XmlAttributeValue findDeclaration(final Project project, final XmlCrossReferenceType type,
                                                  final String tagName, final String identifier) {
    String key = XmlDeclarationIndex.compositeKeyWithTag(type.getTypeId(), tagName, identifier);
    FileBasedIndex index = FileBasedIndex.getInstance();
    GlobalSearchScope scope = GlobalSearchScope.projectScope(project);
    PsiManager psiManager = PsiManager.getInstance(project);
    XmlAttributeValue[] result = { null };
    index.processValues(XmlDeclarationIndex.NAME, key, null, (file, info) -> {
      if (!(psiManager.findFile(file) instanceof XmlFile xmlFile)) {
        return true;
      }
      XmlAttributeValue found = findAttributeValueInFile(xmlFile, info);
      if (found != null) {
        result[0] = found;
        return false;
      }
      return true;
    }, scope);
    return result[0];
  }

  public static XmlAttributeValue findDeclaration(final Project project, final XmlCrossReferenceType type, final String identifier) {
    for (String tagName : type.getDeclarationDescriptor().getTagNames()) {
      XmlAttributeValue found = findDeclaration(project, type, tagName, identifier);
      if (found != null) {
        return found;
      }
    }
    return null;
  }

  public static List<IdentifiedDeclaration> findAllDeclarations(final Project project, final XmlCrossReferenceType type) {
    return findAllDeclarationsForTag(project, type, null);
  }

  public static List<IdentifiedDeclaration> findAllDeclarationsForTag(final Project project, final XmlCrossReferenceType type,
                                                                      final String tagName) {
    FileBasedIndex index = FileBasedIndex.getInstance();
    GlobalSearchScope scope = GlobalSearchScope.projectScope(project);
    String typeId = type.getTypeId() + ":";
    if (tagName != null) {
      typeId += (tagName + ":");
    }
    List<IdentifiedDeclaration> results = new ArrayList<>();
    PsiManager psiManager = PsiManager.getInstance(project);
    collectDeclarationsFromIndex(index, typeId, psiManager, results, scope);
    return results;
  }

  private static void collectDeclarationsFromIndex(final FileBasedIndex index, final String typeId, final PsiManager psiManager,
                                                   final List<IdentifiedDeclaration> results, final GlobalSearchScope scope) {
    index.processAllKeys(XmlDeclarationIndex.NAME, key -> {
      if (key.startsWith(typeId)) {
        index.processValues(XmlDeclarationIndex.NAME, key, null, (file, info) -> {
          if (psiManager.findFile(file) instanceof XmlFile xmlFile) {
            XmlAttributeValue attrValue = findAttributeValueInFile(xmlFile, info);
            if (attrValue != null) {
              results.add(new IdentifiedDeclaration(info.getIdentifier(), attrValue));
            }
          }
          return true;
        }, scope);
      }
      return true;
    }, scope, null);
  }

  public static XmlCrossReferenceType detectDeclarationType(final XmlAttributeValue attributeValue) {
    for (XmlCrossReferenceType type : XmlCrossReferenceType.allTypes()) {
      if (type.isDeclarationAttribute(attributeValue)) {
        return type;
      }
    }
    return null;
  }

  public static XmlCrossReferenceType detectUsageType(final XmlAttributeValue attributeValue) {
    for (XmlCrossReferenceType type : XmlCrossReferenceType.allTypes()) {
      if (type.isUsageAttribute(attributeValue)) {
        return type;
      }
    }
    return null;
  }

  private static XmlAttributeValue findAttributeValueInFile(final XmlFile xmlFile, final DeclarationInfo info) {
    XmlTag rootTag = xmlFile.getRootTag();
    if (rootTag == null) {
      return null;
    }
    return findInTag(rootTag, info);
  }

  private static XmlAttributeValue findInTag(final XmlTag tag, final DeclarationInfo info) {
    if (tag.getLocalName().equals(info.getTagName())) {
      XmlAttribute attr = tag.getAttribute(info.getAttributeName());
      if (attr != null && info.getIdentifier().equals(attr.getValue())) {
        return attr.getValueElement();
      }
    }
    for (XmlTag child : tag.getSubTags()) {
      XmlAttributeValue found = findInTag(child, info);
      if (found != null) {
        return found;
      }
    }
    return null;
  }

  public record IdentifiedDeclaration(String identifier, XmlAttributeValue element) {}
}