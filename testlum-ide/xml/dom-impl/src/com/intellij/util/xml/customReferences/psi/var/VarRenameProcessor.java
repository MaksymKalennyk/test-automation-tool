// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.psi.var;

import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.psi.search.SearchScope;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlFile;
import com.intellij.refactoring.rename.RenamePsiElementProcessor;
import com.intellij.util.xml.customReferences.util.var.VarUsageFinder;
import com.intellij.util.xml.customReferences.util.var.VarUsageUtil;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;

/**
 * Renames a <var name="..."/> declaration together with every {{...}} usage that
 * resolves to it across the declaring scenario, the scenarios that transitively include it, and
 * their attached JSON resources (expected/body)
 */
public final class VarRenameProcessor extends RenamePsiElementProcessor {

  @Override
  public boolean canProcessElement(final @NotNull PsiElement element) {
    return VarUsageUtil.getNameOfVariable(element) != null;
  }

  @Override
  public PsiElement substituteElementToRename(final @NotNull PsiElement element, final Editor editor) {
    XmlAttributeValue declaration = VarUsageUtil.getNameOfVariable(element);
    return declaration != null ? declaration : element;
  }

  @Override
  public @NotNull Collection<PsiReference> findReferences(final @NotNull PsiElement element,
                                                          final @NotNull SearchScope searchScope,
                                                          final boolean searchInCommentsAndStrings) {
    XmlAttributeValue declaration = VarUsageUtil.getNameOfVariable(element);
    if (declaration == null) {
      return Collections.emptyList();
    }
    Project project = element.getProject();
    String identifier = declaration.getValue();
    if (!(declaration.getContainingFile() instanceof XmlFile declaringScenario)) {
      return Collections.emptyList();
    }
    Set<XmlFile> scenarios = VarUsageUtil.getScenariosWhereTargetIsSeeing(project, declaringScenario);
    return new ArrayList<>(VarUsageFinder.findVarReferences(project, scenarios, identifier, declaration));
  }
}