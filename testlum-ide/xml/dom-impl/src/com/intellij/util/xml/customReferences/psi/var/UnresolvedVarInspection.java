// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.var;

import com.intellij.codeInspection.LocalInspectionTool;
import com.intellij.codeInspection.ProblemHighlightType;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.openapi.project.DumbService;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.PsiReference;
import org.jetbrains.annotations.NotNull;

/**
 * Flags {{var}} usages that don't resolve to any <var/> declaration.
 * <p>
 * Works across XML attributes, tag content (e.g. <raw/>, and JSON files (body/expected)
 */
public final class UnresolvedVarInspection extends LocalInspectionTool {

  @Override
  public @NotNull String getDisplayName() {
    return "Unresolved variable reference";
  }

  @Override
  public @NotNull String getGroupDisplayName() {
    return "XML Cross-References";
  }

  @Override
  public boolean isEnabledByDefault() {
    // It's possible to enable this functionality only for users with trial/subscription
    return true;
  }

  @Override
  public @NotNull PsiElementVisitor buildVisitor(final @NotNull ProblemsHolder holder, final boolean isOnTheFly) {
    return new PsiElementVisitor() {
      @Override
      public void visitElement(final @NotNull PsiElement element) {
        if (DumbService.isDumb(element.getProject())) {
          return;
        }
        for (PsiReference ref : element.getReferences()) {
          if (ref instanceof VarReference varRef && varRef.resolve() == null) {
            holder.registerProblem(
              varRef,
              "Variable '" + varRef.getIdentifier() + "' not found",
              ProblemHighlightType.LIKE_UNKNOWN_SYMBOL);
          }
        }
      }
    };
  }
}