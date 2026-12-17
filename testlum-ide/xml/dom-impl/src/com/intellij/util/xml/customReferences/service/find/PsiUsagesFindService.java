// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.service.find;

import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.util.xml.customReferences.index.locator.LocatorDeclarationIndexUtil;
import com.intellij.util.xml.customReferences.util.CrossReferenceFileUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.intellij.util.xml.customReferences.util.CrossReferencePsiUtil.getUsageScope;

/**
 * Searches for alias and locator usages directly within the PSI tree of the
 * project's scenario XML files, without relying on a resolved declaration.
 * <p>
 * All methods must be invoked under PSI read access.
 */
public final class PsiUsagesFindService {

  /**
   * Finds all XML attributes that use the given value across the scenario files
   * of the active project.
   *
   * @param type  the cross-reference type (e.g. {@code INTEGRATION} or {@code LOCATOR})
   * @param value the value to search for
   * @return the list of usage attributes; empty if {@code value} is blank or no
   *         scenario files are present
   */
  public List<XmlAttribute> findUsagesWithoutDeclaration(CrossReferenceType type, String value) {
    Project project = ActiveProjectHolder.getActiveProject();
    if (value == null || value.isBlank()) {
      return List.of();
    }
    GlobalSearchScope scope = getUsageScope(type, project);
    PsiManager psiManager = PsiManager.getInstance(project);
    List<PsiFile> scenarioFiles = CrossReferenceFileUtil.collectScenarioFiles(scope, psiManager, project);
    if (scenarioFiles.isEmpty()) {
      return List.of();
    }
    return findUsagesWithoutDeclaration(type, scenarioFiles, value);
  }

  private List<XmlAttribute> findUsagesWithoutDeclaration(CrossReferenceType type, List<PsiFile> scenarioFiles, String value) {
    List<XmlAttribute> usages = new ArrayList<>();
    for (PsiFile psiFile : scenarioFiles) {
      if (!(psiFile instanceof XmlFile xmlFile)) {
        continue;
      }
      XmlTag rootTag = xmlFile.getRootTag();
      if (rootTag == null) {
        continue;
      }
      usages.addAll(findUsages(type, rootTag, value));
    }
    return usages;
  }

  /**
   * Recursively finds usages of the value within the subtree of an XML tag.
   *
   * @param type    the cross-reference type that determines the search strategy
   * @param rootTag the root tag of the subtree
   * @param value   the value to search for
   * @return the list of matching attributes
   */
  public List<XmlAttribute> findUsages(final CrossReferenceType type, final XmlTag rootTag, final String value) {
    List<XmlAttribute> usages = new ArrayList<>();
    if (CrossReferenceType.INTEGRATION == type) {
      collectAliasUsages(rootTag, value, usages);
    } else if (CrossReferenceType.LOCATOR == type) {
      collectLocatorUsages(rootTag, value, usages);
    }
    return usages;
  }

  private void collectAliasUsages(final XmlTag rootTag, final String aliasValue, final List<XmlAttribute> aliasUsages) {
    findAliasInTag(rootTag, aliasValue).ifPresent(aliasUsages::add);
    for (XmlTag child : rootTag.getSubTags()) {
      collectAliasUsages(child, aliasValue, aliasUsages);
    }
  }

  /**
   * Returns the tag's alias attribute if its value matches the given one.
   *
   * @param tag        the tag to inspect
   * @param aliasValue the expected alias value
   * @return the alias attribute, or {@link Optional#empty()} if there is no match
   */
  private Optional<XmlAttribute> findAliasInTag(final XmlTag tag, final String aliasValue) {
    XmlAttribute attr = tag.getAttribute(TestlumAttributeNamesBundle.message("attribute.alias"));
    if (attr != null && aliasValue.equals(attr.getValue())) {
      return Optional.of(attr);
    }
    return Optional.empty();
  }

  private void collectLocatorUsages(final XmlTag rootTag, final String locatorName, final List<XmlAttribute> locatorUsages) {
    locatorUsages.addAll(findLocatorsInTag(rootTag, locatorName));
    for (XmlTag child : rootTag.getSubTags()) {
      collectLocatorUsages(child, locatorName, locatorUsages);
    }
  }

  /**
   * Returns the tag's locator attributes that match the given name and have a
   * valid locator strategy.
   *
   * @param tag         the tag to inspect
   * @param locatorName the locator name to match
   * @return the list of matching attributes
   */
  private List<XmlAttribute> findLocatorsInTag(final XmlTag tag, final String locatorName) {
    List<XmlAttribute> usages = new ArrayList<>();
    for (String locatorAttrName : LocatorDeclarationIndexUtil.LOCATOR_ACCEPTED_ATTRS) {
      XmlAttribute locatorAttr = tag.getAttribute(locatorAttrName);
      if (locatorAttr == null || locatorAttr.getValue() == null) {
        continue;
      }
      if (!locatorAttr.getValue().equals(locatorName)) {
        continue;
      }
      if (!LocatorDeclarationIndexUtil.isStrategyValidForLocator(locatorAttr)) {
        continue;
      }
      usages.add(locatorAttr);
    }
    return usages;
  }

}
