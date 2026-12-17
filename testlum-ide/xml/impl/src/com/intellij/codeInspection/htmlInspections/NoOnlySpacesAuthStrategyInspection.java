// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.codeInspection.htmlInspections;

import com.intellij.codeInspection.LocalInspectionTool;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.psi.xml.XmlAttribute;
import org.jetbrains.annotations.NotNull;
import com.intellij.xml.XmlBundle;

import java.util.Set;

public class NoOnlySpacesAuthStrategyInspection extends LocalInspectionTool {
  @Override
  public @NotNull PsiElementVisitor buildVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly) {
    return new PsiElementVisitor() {
      @Override
      public void visitElement(@NotNull com.intellij.psi.PsiElement element) {
        if (!(element instanceof XmlAttribute attr)) {
          return;
        }
        if (!"authStrategy".equals(attr.getName())) {
          return;
        }

        String value = attr.getValue();
        String trimmedValue = value != null ? value.trim() : "";

        Set<String> VALID_STRATEGIES = Set.of("basic", "jwt", "custom", "default");

        if (trimmedValue.isEmpty() || !VALID_STRATEGIES.contains(trimmedValue)) {
          String tagName = attr.getParent().getLocalName();
          String message = XmlBundle.message(
            "auth.strategy.spaces",
            value, attr.getName(), tagName, "authStrategies"
          );
          holder.registerProblem(attr.getValueElement(), message);
        }
      }
    };
  }

  @Override
  public String getGroupDisplayName() {
    return "XML";
  }
}
