// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.var;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.*;
import com.intellij.psi.impl.cache.CacheManager;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.search.UsageSearchContext;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.util.xml.customReferences.psi.var.VarReference;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Finds {{identifier}} usages of a given var across a set of scenario files and the JSON
 * resources (expected/body) attached to them.
 */
public final class VarUsageFinder {

  private VarUsageFinder() {}

  /**
   * Collects all references to identifier within the given scenarios and their JSON
   * resources (expected/body) that resolve to declaration.
   */
  public static List<VarReference> findVarReferences(final Project project, final Collection<XmlFile> scenarios,
                                                     final String identifier, final PsiElement declaration) {
    List<VarReference> references = new ArrayList<>();
    Set<VirtualFile> visitedFiles = new HashSet<>();
    for (XmlFile scenario : scenarios) {
      collectFromFile(scenario, identifier, declaration, references);
      for (PsiFile resource : isAttachedJsonResources(project, scenario, visitedFiles)) {
        collectFromFile(resource, identifier, declaration, references);
      }
    }
    return references;
  }

  /**
   * Finds and collects all usages of a specific variation within the project's scope
   * that resolve to the provided declaration.
   */
  public static List<VarReference> findVariationUsages(final Project project,
                                                       final String columnName,
                                                       final PsiElement declaration) {
    if (columnName == null || columnName.isBlank() || declaration == null) {
      return List.of();
    }
    PsiFile[] candidates = CacheManager.getInstance(project).getFilesWithWord(
      columnName, UsageSearchContext.ANY, GlobalSearchScope.projectScope(project), true);

    PsiManager psiManager = PsiManager.getInstance(project);
    List<VarReference> foundVarReferences = new ArrayList<>();
    for (PsiFile candidate : candidates) {
      PsiTreeUtil.processElements(candidate, psi -> {
        for (PsiReference ref : psi.getReferences()) {
          if (ref instanceof VarReference varRef && columnName.equals(varRef.getIdentifier())
              && psiManager.areElementsEquivalent(varRef.resolve(), declaration)) {
            foundVarReferences.add(varRef);
          }
        }
        return true;
      });
    }
    return foundVarReferences;
  }

  private static void collectFromFile(final PsiFile file, final String identifier,
                                      final PsiElement declaration, final List<VarReference> resultReferences) {
    file.accept(new PsiRecursiveElementWalkingVisitor() {
      @Override
      public void visitElement(@NotNull PsiElement element) {
        if (declaration == null) {
          return;
        }
        for (PsiReference ref : element.getReferences()) {
          if (ref instanceof VarReference varRef
                && identifier.equals(varRef.getIdentifier())
                && declaration.equals(varRef.resolve())) {
              resultReferences.add(varRef);
            }
        }
        super.visitElement(element);
      }
    });
  }

  /**
   * JSON resources referenced from a scenario via file="..."
   */
  private static List<PsiFile> isAttachedJsonResources(final Project project, final XmlFile scenario,
                                                       final Set<VirtualFile> visitedFiles) {
    VirtualFile scenarioVf = scenario.getVirtualFile();
    XmlTag rootTag = scenario.getRootTag();
    if (scenarioVf == null || scenarioVf.getParent() == null || rootTag == null) {
      return List.of();
    }
    VirtualFile scenarioDir = scenarioVf.getParent();
    PsiManager psiManager = PsiManager.getInstance(project);
    List<PsiFile> resourceFiles = new ArrayList<>();
    collectFileAttributes(rootTag, scenarioDir, psiManager, visitedFiles, resourceFiles);
    return resourceFiles;
  }

  private static void collectFileAttributes(final XmlTag tag, final VirtualFile scenarioDir,
                                            final PsiManager psiManager, final Set<VirtualFile> visitedFiles,
                                            final List<PsiFile> resourceFiles) {
    String fileAttrValue = tag.getAttributeValue(TestlumAttributeNamesBundle.message("attribute.file"));
    if (fileAttrValue != null && !fileAttrValue.isBlank()) {
      VirtualFile resourceFile = scenarioDir.findFileByRelativePath(fileAttrValue);
      if (resourceFile != null && !resourceFile.isDirectory() && !visitedFiles.contains(resourceFile)) {
        visitedFiles.add(resourceFile);
        PsiFile psiFile = psiManager.findFile(resourceFile);
        if (psiFile != null) {
          resourceFiles.add(psiFile);
        }
      }
    }
    for (XmlTag child : tag.getSubTags()) {
      collectFileAttributes(child, scenarioDir, psiManager, visitedFiles, resourceFiles);
    }
  }
}
