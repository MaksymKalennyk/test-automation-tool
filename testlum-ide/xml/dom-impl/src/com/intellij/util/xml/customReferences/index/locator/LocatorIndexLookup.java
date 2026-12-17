// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.locator;

import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiManager;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.util.indexing.FileBasedIndex;
import com.intellij.util.xml.customReferences.util.CustomIndexUtil;

import java.util.*;

public final class LocatorIndexLookup {

  private static final String PAGES_DIR_TYPE = "pages";
  private static final String COMPONENT_DIR_TYPE = "component";

  private LocatorIndexLookup() {}

  public static XmlAttributeValue resolveCompoundLocator(final Project project, final String compoundLocator) {
    String[] parts = CustomIndexUtil.splitCompoundLocator(compoundLocator);
    if (parts == null) {
      return null;
    }
    String fileName = parts[0];
    String locatorId = parts[1];
    XmlAttributeValue direct = findLocatorDeclaration(project, PAGES_DIR_TYPE, fileName, locatorId);
    if (direct != null) {
      return direct;
    }
    XmlAttributeValue directComponent = findLocatorDeclaration(project, COMPONENT_DIR_TYPE, fileName, locatorId);
    if (directComponent != null) {
      return directComponent;
    }
    List<String> includedComponents = getIncludedComponents(project, fileName);
    for (String componentName : includedComponents) {
      XmlAttributeValue fromComponent = findLocatorDeclaration(project, COMPONENT_DIR_TYPE, componentName, locatorId);
      if (fromComponent != null) {
        return fromComponent;
      }
    }
    return null;
  }

  public static List<CompoundLocatorInfo> getAllCompoundLocators(final Project project) {
    Set<String> pageFileNames = extractPageFileNames(project);
    return collectAllLocators(project, pageFileNames);
  }

  private static Set<String> extractPageFileNames(Project project) {
    Set<String> pageFileNames = new HashSet<>();
    FileBasedIndex index = FileBasedIndex.getInstance();
    GlobalSearchScope scope = GlobalSearchScope.projectScope(project);
    index.processAllKeys(LocatorDeclarationIndex.NAME, key -> {
      if (isFileMissingInProjectScope(key, index, scope)) {
        return true;
      }
      if (key.startsWith(LocatorDeclarationIndexUtil.INCLUDE_KEY_PREFIX)) {
        LocatorDeclarationIndexUtil.extractIncludeFileName(key, pageFileNames);
      } else if (key.startsWith(LocatorDeclarationIndexUtil.DECL_KEY_PREFIX)) {
        LocatorDeclarationIndexUtil.extractLocatorDeclarationFileName(key, pageFileNames);
      }
      return true;
    }, scope, null);
    return pageFileNames;
  }

  private static List<CompoundLocatorInfo> collectAllLocators(Project project, Set<String> pageFileNames) {
    List<CompoundLocatorInfo> results = new ArrayList<>();
    for (String pageFileName : pageFileNames) {
      if (!LocatorDeclarationIndexUtil.isPageFile(project, pageFileName)) {
        continue;
      }
      collectLocatorsForFile(project, PAGES_DIR_TYPE, pageFileName, pageFileName, results);
      List<String> components = getIncludedComponents(project, pageFileName);
      for (String componentName : components) {
        collectLocatorsForFile(project, COMPONENT_DIR_TYPE, componentName, pageFileName, results);
      }
    }
    return results;
  }

  private static XmlAttributeValue findLocatorDeclaration(final Project project, final String dirType,
                                                          final String fileName, final String locatorId) {
    String key = LocatorDeclarationIndex.declKey(dirType, fileName, locatorId);
    FileBasedIndex index = FileBasedIndex.getInstance();
    GlobalSearchScope scope = GlobalSearchScope.projectScope(project);
    PsiManager psiManager = PsiManager.getInstance(project);
    XmlAttributeValue[] result = { null };
    index.processValues(LocatorDeclarationIndex.NAME, key, null, (file, entry) -> {
      if (entry.getType() != LocatorIndexEntry.Type.DECLARATION) {
        return true;
      }
      if (!(psiManager.findFile(file) instanceof XmlFile xmlFile)) {
        return true;
      }
      XmlAttributeValue foundLocator = findLocatorInXmlFile(xmlFile, locatorId);
      if (foundLocator != null) {
        result[0] = foundLocator;
        return false;
      }
      return true;
    }, scope);
    return result[0];
  }

  private static List<String> getIncludedComponents(final Project project, final String pageFileName) {
    FileBasedIndex index = FileBasedIndex.getInstance();
    GlobalSearchScope scope = GlobalSearchScope.projectScope(project);
    List<String> components = new ArrayList<>();
    index.processAllKeys(LocatorDeclarationIndex.NAME, key -> {
      String typePrefix = LocatorDeclarationIndexUtil.INCLUDE_KEY_PREFIX + pageFileName + ":";
      if (key.startsWith(typePrefix)) {
        index.processValues(LocatorDeclarationIndex.NAME, key, null, (file, entry) -> {
          if (entry.getType() == LocatorIndexEntry.Type.INCLUDE && entry.getComponentName() != null) {
            components.add(entry.getComponentName());
          }
          return true;
        }, scope);
      }
      return true;
    }, scope, null);
    return components;
  }

  private static XmlAttributeValue findLocatorInXmlFile(final XmlFile xmlFile, final String locatorId) {
    XmlTag rootTag = xmlFile.getRootTag();
    if (rootTag == null) {
      return null;
    }
    return findLocatorInTag(rootTag, locatorId);
  }

  private static XmlAttributeValue findLocatorInTag(final XmlTag tag, final String locatorId) {
    if (LocatorDeclarationIndexUtil.LOCATOR_ACCEPTED_ATTRS.contains(tag.getLocalName())) {
      XmlAttribute attr = tag.getAttribute(TestlumAttributeNamesBundle.message("locatorId.attribute"));
      if (attr != null && locatorId.equals(attr.getValue())) {
        return attr.getValueElement();
      }
    }
    for (XmlTag child : tag.getSubTags()) {
      XmlAttributeValue foundLocator = findLocatorInTag(child, locatorId);
      if (foundLocator != null) {
        return foundLocator;
      }
    }
    return null;
  }

  private static void collectLocatorsForFile(final Project project, final String dirType, final String sourceFileName,
                                             final String pageFileName, final List<CompoundLocatorInfo> results) {
    FileBasedIndex index = FileBasedIndex.getInstance();
    GlobalSearchScope scope = GlobalSearchScope.projectScope(project);
    String prefix = LocatorDeclarationIndexUtil.DECL_KEY_PREFIX + dirType + ":" + sourceFileName + ":";
    index.processAllKeys(LocatorDeclarationIndex.NAME, key -> {
      if (key.startsWith(prefix)) {
        if (isFileMissingInProjectScope(key, index, scope)) {
          return true;
        }
        String locatorId = key.substring(prefix.length());
        String compound = pageFileName + "." + locatorId;
        results.add(new CompoundLocatorInfo(compound, locatorId, pageFileName, sourceFileName));
      }
      return true;
    }, scope, null);
  }

  private static boolean isFileMissingInProjectScope(String key, FileBasedIndex index, GlobalSearchScope scope) {
    boolean[] existsInProject = {false};
    index.processValues(LocatorDeclarationIndex.NAME, key, null, (file, value) -> {
      existsInProject[0] = true;
      return false;
    }, scope);
    return !existsInProject[0];
  }

  public record CompoundLocatorInfo(String compoundId, String locatorId, String pageFileName, String sourceFileName) {
    /*
      * Example:
      * compoundId = "pageFileName.submitButton"
      * locatorId = "submitButton"
      * pageFileName = "pageFileName"
      * sourceFileName = "pageFileName" for page and  "includedFileName" for component
     */
  }
}