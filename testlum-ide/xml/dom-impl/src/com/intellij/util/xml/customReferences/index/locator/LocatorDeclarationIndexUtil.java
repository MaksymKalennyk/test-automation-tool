// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.locator;

import com.intellij.openapi.project.Project;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.util.indexing.FileBasedIndex;

import java.util.Set;

public final class LocatorDeclarationIndexUtil {

  public static final String INCLUDE_KEY_PREFIX = "include:";
  public static final String DECL_KEY_PREFIX = "decl:";
  public static final Set<String> LOCATOR_ACCEPTED_ATTRS = Set.of(
    TestlumAttributeNamesBundle.message("locator.attribute"),
    TestlumAttributeNamesBundle.message("fromLocator.attribute"),
    TestlumAttributeNamesBundle.message("toLocator.attribute")
  );

  public static void extractLocatorDeclarationFileName(String key, Set<String> pageFileNames) {
    String rest = key.substring(DECL_KEY_PREFIX.length());
    int firstColon = rest.indexOf(':');
    if (firstColon > 0) {
      String afterDirType = rest.substring(firstColon + 1);
      int secondColon = afterDirType.indexOf(':');
      if (secondColon > 0) {
        String fileName = afterDirType.substring(0, secondColon);
        pageFileNames.add(fileName);
      }
    }
  }

  public static void extractIncludeFileName(String key, Set<String> pageFileNames) {
    String rest = key.substring(INCLUDE_KEY_PREFIX.length());
    int colon = rest.indexOf(':');
    if (colon > 0) {
      pageFileNames.add(rest.substring(0, colon));
    }
  }

  public static boolean isPageFile(final Project project, final String fileName) {
    FileBasedIndex index = FileBasedIndex.getInstance();
    GlobalSearchScope scope = GlobalSearchScope.projectScope(project);
    boolean[] hasIncludes = checkForIncludeInsideFile(fileName, index, scope);
    if (hasIncludes[0]) {
      return true;
    }
    boolean[] foundInPages = checkPageFileViaPath(fileName, index, scope);
    return foundInPages[0];
  }

  public static boolean isStrategyValidForLocator(final XmlAttribute attr) {
    XmlTag tag = attr.getParent();
    if (tag == null) {
      return false;
    }
    String strategyAttrName = attr.getLocalName() + "Strategy";
    XmlAttribute strategyAttr = tag.getAttribute(strategyAttrName);
    return strategyAttr == null || TestlumAttributeNamesBundle.message("locatorId.attribute").equals(strategyAttr.getValue());
  }

  private static boolean[] checkPageFileViaPath(String fileName, FileBasedIndex index, GlobalSearchScope scope) {
    boolean[] foundInPages = { false };
    String declPrefix = "decl:pages:" + fileName + ":";
    index.processAllKeys(LocatorDeclarationIndex.NAME, key -> {
      if (key.startsWith(declPrefix)) {
        boolean[] exists = { false };
        index.processValues(LocatorDeclarationIndex.NAME, key, null, (file, entry) -> {
          if (file.getPath().contains("locators/pages")) {
            exists[0] = true;
            return false;
          }
          return true;
        }, scope);
        if (exists[0]) {
          foundInPages[0] = true;
          return false;
        }
      }
      return true;
    }, scope, null);
    return foundInPages;
  }

  private static boolean[] checkForIncludeInsideFile(String fileName, FileBasedIndex index, GlobalSearchScope scope) {
    boolean[] hasIncludes = { false };
    index.processAllKeys(LocatorDeclarationIndex.NAME, key -> {
      if (key.startsWith(INCLUDE_KEY_PREFIX + fileName + ":")) {
        hasIncludes[0] = true;
        return false;
      }
      return true;
    }, scope, null);
    return hasIncludes;
  }

}
