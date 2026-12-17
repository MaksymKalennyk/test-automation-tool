// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.variation;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.xml.customReferences.util.var.VarScopeResolver;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Collects the <variations/> dataset names visible from a usage
 */
public final class VariationScopeResolver {

  private static final String SETTINGS_TAG = TestlumNodeNamesBundle.message("node.settings");
  private static final String VARIATIONS_TAG = TestlumNodeNamesBundle.message("node.settings.variations");
  private static final String INCLUDE_TAG = TestlumNodeNamesBundle.message("node.include");
  private static final String VARIATIONS_ATTR = TestlumNodeNamesBundle.message("node.settings.variations");

  private VariationScopeResolver() {}

  /**
   * @param usageOffset offset to restrict visibility (before the settings tag)
   * @return dataset file names visible at the usage
   */
  public static List<String> getVisibleDatasets(final Project project,
                                                final PsiElement usage,
                                                final List<XmlFile> activeScenarios,
                                                final int usageOffset) {
    List<String> resultDatasets = new ArrayList<>();
    Set<String> seenFiles = new HashSet<>();
    collectFromEnclosingTags(usage, seenFiles, resultDatasets);
    PsiFile usageFile = usage != null ? usage.getContainingFile() : null;
    Set<String> visitedFiles = new HashSet<>();
    for (XmlFile scenario : activeScenarios) {
      int offsetForFile = scenario.equals(usageFile) ? usageOffset : -1;
      collect(project, scenario, offsetForFile, visitedFiles, seenFiles, resultDatasets);
    }
    return resultDatasets;
  }

  private static void collectFromEnclosingTags(final PsiElement usage,
                                               final Set<String> seenFiles,
                                               final List<String> resultDatasets) {
    if (usage == null) {
      return;
    }
    XmlTag tag = PsiTreeUtil.getParentOfType(usage, XmlTag.class, false);
    while (tag != null) {
      XmlAttribute attribute = tag.getAttribute(VARIATIONS_ATTR);
      if (attribute != null && !PsiTreeUtil.isAncestor(attribute, usage, false)) {
        addDatasets(attribute.getValue(), seenFiles, resultDatasets);
      }
      tag = tag.getParentTag();
    }
  }

  private static void addDatasets(final String rawValue,
                                  final Set<String> seenFiles,
                                  final List<String> resultDatasets) {
    if (rawValue == null || rawValue.isBlank()) {
      return;
    }
    for (String token : rawValue.split(",")) {
      String name = token.trim();
      if (!name.isEmpty() && seenFiles.add(name)) {
        resultDatasets.add(name);
      }
    }
  }

  private static void collect(final Project project, final XmlFile file, final int usageOffset,
                              final Set<String> visitedFiles, final Set<String> seenFiles,
                              final List<String> resultDatasets) {
    VirtualFile vf = file.getVirtualFile();
    if (vf != null && !visitedFiles.add(vf.getPath())) {
      return;
    }
    XmlTag root = file.getRootTag();
    if (root == null) {
      return;
    }
    collectVariationFilesFromSettingsTag(usageOffset, seenFiles, resultDatasets, root);
    collectVariationFilesFromIncludes(project, usageOffset, visitedFiles, seenFiles, resultDatasets, root);
  }

  private static void collectVariationFilesFromSettingsTag(final int usageOffset, final Set<String> seenFiles,
                                                           final List<String> resultDatasets, final XmlTag root) {
    for (XmlTag settingsTag : VarScopeResolver.findTagsByName(root, SETTINGS_TAG)) {
      XmlTag variationsTag = settingsTag.findFirstSubTag(VARIATIONS_TAG);
      if (variationsTag == null) {
        continue;
      }
      if (usageOffset >= 0 && variationsTag.getTextRange().getStartOffset() >= usageOffset) {
        continue;
      }
      String fileName = variationsTag.getValue().getTrimmedText();
      if (!fileName.isBlank() && seenFiles.add(fileName)) {
        resultDatasets.add(fileName);
      }
    }
  }

  private static void collectVariationFilesFromIncludes(final Project project, final int usageOffset, final Set<String> visitedFiles,
                                                        final Set<String> seenFiles, final List<String> resultDatasets,
                                                        final XmlTag root) {
    for (XmlTag includeTag : VarScopeResolver.findTagsByName(root, INCLUDE_TAG)) {
      if (usageOffset >= 0 && includeTag.getTextRange().getStartOffset() >= usageOffset) {
        continue;
      }
      XmlFile included = VarScopeResolver.resolveIncludedFile(project, includeTag);
      if (included != null) {
        collect(project, included, -1, visitedFiles, seenFiles, resultDatasets);
      }
    }
  }
}