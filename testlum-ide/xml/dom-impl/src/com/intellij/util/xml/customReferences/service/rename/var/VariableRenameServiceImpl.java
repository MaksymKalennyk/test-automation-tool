// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.service.rename.var;

import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.shared.references.VariableRenameService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.util.xml.customReferences.util.var.VarUsageScanner;
import com.intellij.util.xml.customReferences.util.var.VarUsageUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class VariableRenameServiceImpl implements VariableRenameService {

  private static final Pattern USAGE_PATTERN = VarUsageScanner.VAR_USAGE_PATTERN;
  private static final Pattern FROM_VAR_ATTR_PATTERN =
    Pattern.compile("<path\\b[^>]*?\\bfromVar\\s*=\\s*\"([^\"]*)\"");

  private final Project project;

  private VariableRenameServiceImpl(final Project project) {
    this.project = project;
  }

  public static VariableRenameServiceImpl getInstance(final Project project) {
    return new VariableRenameServiceImpl(project);
  }

  @Override
  public int renameVariableUsages(final String oldName, final String newName, final VirtualFile scenarioFile) {
    if (!areIdentifiersValid(oldName, newName) || scenarioFile == null) {
      return 0;
    }
    Set<VirtualFile> targets = ReadAction.compute(() -> {
      if (!(PsiManager.getInstance(project).findFile(scenarioFile) instanceof XmlFile declaringScenario)) {
        return Set.of();
      }
      return collectTargetFiles(VarUsageUtil.getScenariosWhereTargetIsSeeing(project, declaringScenario));
    });
    return applyRename(oldName, newName, targets);
  }

  @Override
  public int renameVariationUsages(String oldName, String newName, VirtualFile csvFile) {
    if (!areIdentifiersValid(oldName, newName) || csvFile == null) {
      return 0;
    }
    String datasetName = csvFile.getName();
    Set<VirtualFile> targets = ReadAction.compute(
      () -> collectTargetFiles(VarUsageUtil.scenariosUsingDataset(project, datasetName)));
    return applyRename(oldName, newName, targets);
  }

  private int applyRename(final String oldName, final String newName, final Set<VirtualFile> targetFiles) {
    if (targetFiles.isEmpty()) {
      return 0;
    }
    int[] count = {0};
    WriteCommandAction.runWriteCommandAction(
      project, "Rename Variable Usages", null,
      () -> count[0] = rewriteAll(targetFiles, oldName, newName));
    return count[0];
  }

  /**
   * Collects the files that may contain usages: every scenario that sees the declaration plus the
   * JSON resources attached to those scenarios.
   */
  private Set<VirtualFile> collectTargetFiles(final Set<XmlFile> scenarios) {
    Set<VirtualFile> files = new LinkedHashSet<>();
    for (XmlFile scenario : scenarios) {
      VirtualFile vf = scenario.getVirtualFile();
      if (vf != null) {
        files.add(vf);
      }
      files.addAll(collectAttachedJsonResources(scenario));
    }
    return files;
  }

  /**
   * JSON resources referenced from a scenario
   */
  private List<VirtualFile> collectAttachedJsonResources(final XmlFile scenario) {
    VirtualFile scenarioVf = scenario.getVirtualFile();
    XmlTag root = scenario.getRootTag();
    if (scenarioVf == null || scenarioVf.getParent() == null || root == null) {
      return List.of();
    }
    List<VirtualFile> jsonResources = new ArrayList<>();
    collectFileAttributes(root, scenarioVf.getParent(), jsonResources);
    return jsonResources;
  }

  private void collectFileAttributes(final XmlTag tag, final VirtualFile scenarioDir,
                                     final List<VirtualFile> out) {
    String fileAttrValue = tag.getAttributeValue(TestlumAttributeNamesBundle.message("attribute.file"));
    if (fileAttrValue != null && !fileAttrValue.isBlank()) {
      VirtualFile resource = scenarioDir.findFileByRelativePath(fileAttrValue);
      if (resource != null && !resource.isDirectory()) {
        out.add(resource);
      }
    }
    for (XmlTag child : tag.getSubTags()) {
      collectFileAttributes(child, scenarioDir, out);
    }
  }

  /**
   * Rewrites all {{oldName}} occurrences to {{newName}} in each target file's
   * document. Scans text directly (not via PSI references) to handle usages in <raw/>
   */
  private int rewriteAll(final Set<VirtualFile> files, final String oldName, final String newName) {
    int total = 0;
    FileDocumentManager documentManager = FileDocumentManager.getInstance();
    for (VirtualFile file : files) {
      Document document = documentManager.getDocument(file);
      if (document == null) {
        continue;
      }
      total += rewriteDocument(document, oldName, newName);
    }
    return total;
  }

  /**
   * Rewrites a single document
   */
  private int rewriteDocument(final Document document, final String oldName, final String newName) {
    String text = document.getText();
    List<int[]> spans = new ArrayList<>();
    collectSpans(USAGE_PATTERN.matcher(text), oldName, spans);
    collectSpans(FROM_VAR_ATTR_PATTERN.matcher(text), oldName, spans);
    spans.sort(Comparator.comparingInt(a -> a[0]));
    for (int i = spans.size() - 1; i >= 0; i--) {
      int[] span = spans.get(i);
      document.replaceString(span[0], span[1], newName);
    }
    return spans.size();
  }

  private static void collectSpans(final Matcher matcher, final String oldName, final List<int[]> spans) {
    while (matcher.find()) {
      if (oldName.equals(matcher.group(1))) {
        spans.add(new int[]{matcher.start(1), matcher.end(1)});
      }
    }
  }

  private static boolean areIdentifiersValid(final String oldName, final String newName) {
    return oldName != null && !oldName.isBlank()
           && newName != null && !newName.isBlank()
           && !oldName.equals(newName);
  }
}