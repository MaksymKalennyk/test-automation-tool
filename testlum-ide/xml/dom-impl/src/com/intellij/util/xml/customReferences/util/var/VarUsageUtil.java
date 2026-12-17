// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.var;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.xml.*;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.PathUtil;
import com.intellij.util.xml.customReferences.index.variation.VariationLookup;
import com.intellij.util.xml.customReferences.psi.var.VarDeclaringTags;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Computes the reverse <include/> flow: given a target scenario file, finds every scenario
 * that can "see" it - the target itself plus all scenarios that transitively include it.
 */
public final class VarUsageUtil {

  private VarUsageUtil() {}

  /**
   * Returns the target file and all scenarios that transitively include it.
   */
  public static Set<XmlFile> getScenariosWhereTargetIsSeeing(final Project project, final XmlFile targetFile) {
    Set<XmlFile> resultScenarios = new LinkedHashSet<>();
    if (targetFile == null) {
      return resultScenarios;
    }
    resultScenarios.add(targetFile);
    VirtualFile targetVf = targetFile.getVirtualFile();
    if (targetVf == null) {
      return resultScenarios;
    }
    for (XmlFile candidateScenarioFile : ScenarioFilesUtil.getAllScenarioFilesOfProject(project)) {
      if (candidateScenarioFile.equals(targetFile)) {
        continue;
      }
      if (isFileIncludedInCandidateScenario(project, candidateScenarioFile, targetVf, new HashSet<>())) {
        resultScenarios.add(candidateScenarioFile);
      }
    }
    return resultScenarios;
  }

  private static boolean isFileIncludedInCandidateScenario(final Project project, final XmlFile file,
                                                           final VirtualFile target, final Set<String> visitedFiles) {
    VirtualFile candidateVf = file.getVirtualFile();
    if (candidateVf != null && !visitedFiles.add(candidateVf.getPath())) {
      return false;
    }
    XmlTag root = file.getRootTag();
    if (root == null) {
      return false;
    }
    for (XmlTag includeTag : VarScopeResolver.findTagsByName(root, TestlumNodeNamesBundle.message("node.include"))) {
      XmlFile scenarioFromIncludedTag = VarScopeResolver.resolveIncludedFile(project, includeTag);
      if (scenarioFromIncludedTag == null) {
        continue;
      }
      VirtualFile includedVf = scenarioFromIncludedTag.getVirtualFile();
      if (includedVf != null && includedVf.equals(target)) {
        return true;
      }
      if (isFileIncludedInCandidateScenario(project, scenarioFromIncludedTag, target, visitedFiles)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Returns the {@code <var>} name attribute value if {@code element} (or its token parent) is one.
   */
  public static XmlAttributeValue getNameOfVariable(final PsiElement element) {
    XmlAttributeValue attrValue = null;
    if (element instanceof XmlToken token && token.getParent() instanceof XmlAttributeValue val) {
      attrValue = val;
    } else if (element instanceof XmlAttributeValue val) {
      attrValue = val;
    }
    if (attrValue == null || !(attrValue.getParent() instanceof XmlAttribute attr)) {
      return null;
    }
    XmlTag tag = attr.getParent();
    if (tag != null && VarDeclaringTags.TAG_NAMES.contains(tag.getLocalName())
        && TestlumAttributeNamesBundle.message("attribute.name").equals(attr.getLocalName())) {
      return attrValue;
    }
    return null;
  }

  /**
   * Returns every scenario from which the given variation dataset is visible
   */
  public static Set<XmlFile> scenariosUsingDataset(final Project project, final String datasetName) {
    Set<XmlFile> resultDeclarations = new LinkedHashSet<>();
    if (datasetName == null || datasetName.isBlank()) {
      return resultDeclarations;
    }
    for (XmlFile scenario : ScenarioFilesUtil.getAllScenarioFilesOfProject(project)) {
      if (declaresDataset(scenario, datasetName)) {
        resultDeclarations.add(scenario);
      }
    }
    Set<XmlFile> declarations = new LinkedHashSet<>(resultDeclarations);
    for (XmlFile declaration : declarations) {
      resultDeclarations.addAll(getScenariosWhereTargetIsSeeing(project, declaration));
    }
    return resultDeclarations;
  }

  private static boolean declaresDataset(final XmlFile scenario, final String datasetName) {
    for (String declared : VariationLookup.getAllDeclaredDatasetNames(scenario)) {
      if (datasetName.equals(declared) || datasetName.equals(PathUtil.getFileName(declared))) {
        return true;
      }
    }
    return false;
  }
}
