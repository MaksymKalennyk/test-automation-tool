// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.var;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlFile;
import com.intellij.util.xml.customReferences.index.variation.VariationDeclarationElement;
import com.intellij.util.xml.customReferences.index.variation.VariationLookup;
import com.intellij.util.xml.customReferences.index.variation.model.VariationColumn;
import com.intellij.util.xml.customReferences.util.var.VarScopeResolver;
import com.intellij.util.xml.customReferences.util.variation.VariationScopeResolver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class VarDeclarationLookup {

  private VarDeclarationLookup() {}

  /**
   * Resolves an {{identifier}} usage to its <var name="identifier" /> declaration.
   *
   * @param project    the project
   * @param identifier the var name (without the braces)
   * @param usageFile  the file containing the usage
   * @return the declaration's attribute-value element, or null if not found
   */
  public static PsiElement resolve(final Project project, final String identifier,
                                   final PsiElement host, final int rangeStartInHost) {
    if (project == null || identifier == null || identifier.isBlank() || host == null) {
      return null;
    }
    PsiFile psiFile = host.getContainingFile();
    if (psiFile == null) {
      return null;
    }
    if (psiFile instanceof XmlFile) {
      return resolveDeclarationOfXmlFile(project, identifier, host, rangeStartInHost);
    }
    return resolveDeclarationOfResourceFile(project, identifier, host);
  }

  private static PsiElement resolveDeclarationOfXmlFile(final Project project, final String identifier,
                                                        final PsiElement host, final int rangeStartInHost) {
    if (!(host.getContainingFile() instanceof XmlFile xmlFile)) {
      return null;
    }
    int usageOffset = host.getTextRange().getStartOffset() + rangeStartInHost;
    XmlAttributeValue varDeclaration = VarScopeResolver.resolve(project, identifier, xmlFile, usageOffset);
    if (varDeclaration != null) {
      return varDeclaration;
    }
    return resolveVariation(project, identifier, host, List.of(xmlFile), usageOffset);
  }

  private static PsiElement resolveDeclarationOfResourceFile(final Project project, final String identifier,
                                                             final PsiElement host) {
    PsiFile psiFile = host.getContainingFile();
    List<XmlFile> scenarios = getScenariosInSameDir(project, psiFile);
    for (XmlFile scenario : scenarios) {
      XmlAttributeValue found = VarScopeResolver.resolve(project, identifier, scenario, -1);
      if (found != null) {
        return found;
      }
    }
    return resolveVariation(project, identifier, host, scenarios, -1);
  }

  private static PsiElement resolveVariation(final Project project, final String identifier,
                                             final PsiElement usage,
                                             final List<XmlFile> scenarios, final int usageOffset) {
    for (String dataset : VariationScopeResolver.getVisibleDatasets(project, usage, scenarios, usageOffset)) {
      VariationColumn variationColumn = VariationLookup.findColumn(dataset, identifier);
      if (variationColumn != null) {
        return VariationDeclarationElement.getDeclarationForColumn(project, variationColumn);
      }
    }
    return null;
  }

  public static List<String> findVisibleInjectValues(final Project project, final PsiElement host,
                                                     final int rangeStartInHost) {
    if (project == null || host == null) {
      return Collections.emptyList();
    }
    PsiFile psiFile = host.getContainingFile();
    if (psiFile == null) {
      return Collections.emptyList();
    }
    List<String> resultDeclarations = new ArrayList<>();
    if (psiFile instanceof XmlFile) {
      return findVisibleDeclarationsOfXmlFile(project, host, rangeStartInHost, resultDeclarations);
    }
    return findVisibleDeclarationsOfResourceFile(project, host, resultDeclarations);
  }

  private static List<String> findVisibleDeclarationsOfXmlFile(final Project project, final PsiElement host,
                                                               final int rangeStartInHost,
                                                               final List<String> resultDeclarations) {
    if (!(host.getContainingFile() instanceof XmlFile xmlFile)) {
      return Collections.emptyList();
    }
    int usageOffset = host.getTextRange().getStartOffset() + rangeStartInHost;
    resultDeclarations.addAll(VarScopeResolver.collectVisible(project, xmlFile, usageOffset));
    for (String dataset : VariationScopeResolver.getVisibleDatasets(project, host, List.of(xmlFile), usageOffset)) {
      resultDeclarations.addAll(VariationLookup.getAllColumnNames(dataset));
    }
    return resultDeclarations;
  }

  private static List<String> findVisibleDeclarationsOfResourceFile(final Project project, final PsiElement host,
                                                                    final List<String> resultDeclarations) {
    PsiFile psiFile = host.getContainingFile();
    List<XmlFile> scenarios = getScenariosInSameDir(project, psiFile);
    for (XmlFile scenario : scenarios) {
      resultDeclarations.addAll(VarScopeResolver.collectVisible(project, scenario, -1));
    }
    for (String dataset : VariationScopeResolver.getVisibleDatasets(project, host, scenarios, -1)) {
      resultDeclarations.addAll(VariationLookup.getAllColumnNames(dataset));
    }
    return resultDeclarations;
  }

  /**
   * Scenario XML files sitting in the same per-scenario directory as the given (JSON) resource.
   */
  private static List<XmlFile> getScenariosInSameDir(final Project project, final PsiFile resource) {
    VirtualFile vf = resource.getVirtualFile();
    if (vf == null || vf.getParent() == null) {
      return List.of();
    }
    PsiManager psiManager = PsiManager.getInstance(project);
    List<XmlFile> scenarios = new ArrayList<>();
    for (VirtualFile child : vf.getParent().getChildren()) {
      if (!child.isDirectory() && child.getName().endsWith(FileUtils.XML_FILE_EXTENSION)
          && psiManager.findFile(child) instanceof XmlFile xmlFile) {
        scenarios.add(xmlFile);
      }
    }
    return scenarios;
  }
}