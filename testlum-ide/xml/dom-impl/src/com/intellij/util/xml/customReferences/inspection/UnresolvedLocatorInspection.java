// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.inspection;

import com.intellij.codeInspection.*;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.XmlElementVisitor;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.util.xml.customReferences.index.locator.LocatorDeclarationIndexUtil;
import com.intellij.util.xml.customReferences.index.locator.LocatorIndexLookup;
import com.intellij.util.xml.customReferences.util.CustomIndexUtil;
import org.jetbrains.annotations.NotNull;

public class UnresolvedLocatorInspection extends LocalInspectionTool {


  private static final String SCENARIOS_DIR = "/scenarios/";

  @Override
  public @NotNull PsiElementVisitor buildVisitor(final ProblemsHolder holder, final boolean isOnTheFly) {
    return new CrossReferenceLocatorElementVisitor(holder);
  }

  static class CrossReferenceLocatorElementVisitor extends XmlElementVisitor {
    private final ProblemsHolder problemsHolder;

    CrossReferenceLocatorElementVisitor(ProblemsHolder holder) {
      this.problemsHolder = holder;
    }

    @Override
    public void visitXmlAttributeValue(@NotNull XmlAttributeValue value) {
      if (!(value.getParent() instanceof XmlAttribute attr) || DumbService.isDumb(value.getProject())) {
        return;
      }
      String attrName = attr.getLocalName();
      if (!LocatorDeclarationIndexUtil.LOCATOR_ACCEPTED_ATTRS.contains(attrName) || !LocatorDeclarationIndexUtil.isStrategyValidForLocator(attr)) {
        return;
      }

      VirtualFile virtualFile = value.getContainingFile().getVirtualFile();
      if (virtualFile == null || !virtualFile.getPath().contains(SCENARIOS_DIR)) {
        return;
      }

      String compoundLocator = value.getValue();
      if (!compoundLocator.contains(".") || compoundLocator.contains("{{")) {
        return;
      }

      XmlAttributeValue declaration = LocatorIndexLookup.resolveCompoundLocator(value.getProject(), compoundLocator);

      if (declaration == null) {
        String[] parts = CustomIndexUtil.splitCompoundLocator(compoundLocator);
        String message = parts != null
                         ? "Locator '" + parts[1] + "' not found in page '" + parts[0] + "'"
                         : "Locator '" + compoundLocator + "' not found";
        problemsHolder.registerProblem(value, message, ProblemHighlightType.ERROR);
      }
    }
  }
}